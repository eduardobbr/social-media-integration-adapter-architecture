package sm.adapters;

import sm.core.*;
import sm.vendors.InstagramApi;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.*;

public class InstagramAdapter implements GerenciadorMidiaSocial {
    private final InstagramApi api;
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor(r -> { Thread t = new Thread(r); t.setDaemon(true); return t; });
    private final Map<String,Conteudo> agenda = new ConcurrentHashMap<>();

    public InstagramAdapter(InstagramApi api){ this.api = api; }

    public Resposta<Publicacao<?>> publicar(Conteudo conteudo) {
        try {
            String id = api.createPost(conteudo.getTexto(), conteudo.getMidias()==null? new String[0] : conteudo.getMidias().toArray(new String[0]));
            Publicacao<String> pub = new Publicacao<>("INSTAGRAM", id, api.link(id), Instant.now());
            return Resposta.ok(pub, Map.of("acao","publicar"));
        } catch (Exception e) {
            return Resposta.erro("IG_ERR_PUB","falha ao publicar",e.getMessage());
        }
    }

    public Resposta<Publicacao<?>> agendar(Conteudo conteudo, Instant quando) {
        try {
            Instant alvo = quando == null ? Instant.now() : quando;
            long delay = Math.max(0, alvo.toEpochMilli() - Instant.now().toEpochMilli());
            String schedId = api.schedulePost(conteudo.getTexto(), conteudo.getMidias()==null? new String[0] : conteudo.getMidias().toArray(new String[0]), alvo);
            agenda.put(schedId, conteudo);
            scheduler.schedule(() -> {
                try { api.createPost(conteudo.getTexto(), conteudo.getMidias()==null? new String[0] : conteudo.getMidias().toArray(new String[0])); } catch (Exception ignored) {}
            }, delay, TimeUnit.MILLISECONDS);
            Publicacao<String> pub = new Publicacao<>("INSTAGRAM", schedId, api.link(schedId), Instant.now());
            return Resposta.ok(pub, Map.of("acao","agendar","quando",alvo.toString()));
        } catch (Exception e) {
            return Resposta.erro("IG_ERR_AGD","falha ao agendar",e.getMessage());
        }
    }

    public Resposta<Boolean> deletar(String idPlataforma) {
        try {
            boolean ok = api.deletePost(idPlataforma);
            agenda.remove(idPlataforma);
            return ok ? Resposta.ok(Boolean.TRUE, Map.of()) : Resposta.erro("IG_ERR_DEL","nao encontrado",null);
        } catch (Exception e) {
            return Resposta.erro("IG_ERR_DEL","falha ao deletar",e.getMessage());
        }
    }

    public Resposta<Estatisticas> estatisticas(String idPlataforma) {
        try {
            Estatisticas es = new Estatisticas(api.likes(idPlataforma), api.comments(idPlataforma), api.shares(idPlataforma), api.impressions(idPlataforma));
            return Resposta.ok(es, Map.of());
        } catch (Exception e) {
            return Resposta.erro("IG_ERR_EST","falha estatisticas",e.getMessage());
        }
    }

    public Resposta<Boolean> health() {
        try {
            return api.health() ? Resposta.ok(Boolean.TRUE, Map.of()) : Resposta.erro("IG_HEALTH","down",null);
        } catch (Exception e) {
            return Resposta.erro("IG_HEALTH","erro",e.getMessage());
        }
    }
}
