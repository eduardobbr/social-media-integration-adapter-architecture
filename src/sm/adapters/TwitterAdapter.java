package sm.adapters;

import sm.core.*;
import sm.vendors.TwitterApi;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.*;

public class TwitterAdapter implements GerenciadorMidiaSocial {
    private final TwitterApi api;
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r);
        t.setDaemon(true);
        return t;
    });
    private final Map<String,Conteudo> agenda = new ConcurrentHashMap<>();

    public TwitterAdapter(TwitterApi api) { this.api = api; }

    public Resposta<Publicacao<?>> publicar(Conteudo conteudo) {
        try {
            String id = api.postTweet(conteudo.getTexto());
            Publicacao<String> pub = new Publicacao<>("TWITTER", id, api.urlFor(id), Instant.now());
            return Resposta.ok(pub, Map.of("acao","publicar"));
        } catch (Exception e) {
            return Resposta.erro("TW_ERR_PUB", "falha ao publicar", e.getMessage());
        }
    }

    public Resposta<Publicacao<?>> agendar(Conteudo conteudo, Instant quando) {
        try {
            Instant alvo = quando == null ? Instant.now() : quando;
            long delay = Math.max(0, alvo.toEpochMilli() - Instant.now().toEpochMilli());
            String schedId = api.scheduleTweet(conteudo.getTexto(), alvo);
            agenda.put(schedId, conteudo);
            scheduler.schedule(() -> {
                try { api.postTweet(conteudo.getTexto()); } catch (Exception ignored) {}
            }, delay, TimeUnit.MILLISECONDS);
            Publicacao<String> pub = new Publicacao<>("TWITTER", schedId, api.urlFor(schedId), Instant.now());
            return Resposta.ok(pub, Map.of("acao","agendar","quando",alvo.toString()));
        } catch (Exception e) {
            return Resposta.erro("TW_ERR_AGD", "falha ao agendar", e.getMessage());
        }
    }

    public Resposta<Boolean> deletar(String idPlataforma) {
        try {
            boolean ok = api.deleteTweet(idPlataforma);
            agenda.remove(idPlataforma);
            return ok ? Resposta.ok(Boolean.TRUE, Map.of()) : Resposta.erro("TW_ERR_DEL","nao encontrado",null);
        } catch (Exception e) {
            return Resposta.erro("TW_ERR_DEL","falha ao deletar",e.getMessage());
        }
    }

    public Resposta<Estatisticas> estatisticas(String idPlataforma) {
        try {
            Estatisticas es = new Estatisticas(api.likes(idPlataforma), api.replies(idPlataforma), api.retweets(idPlataforma), api.views(idPlataforma));
            return Resposta.ok(es, Map.of());
        } catch (Exception e) {
            return Resposta.erro("TW_ERR_EST","falha estatisticas",e.getMessage());
        }
    }

    public Resposta<Boolean> health() {
        try {
            return api.ping() ? Resposta.ok(Boolean.TRUE, Map.of()) : Resposta.erro("TW_HEALTH","down",null);
        } catch (Exception e) {
            return Resposta.erro("TW_HEALTH","erro",e.getMessage());
        }
    }
}
