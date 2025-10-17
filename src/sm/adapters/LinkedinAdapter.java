package sm.adapters;

import sm.core.*;
import sm.vendors.LinkedinApi;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.*;

public class LinkedinAdapter implements GerenciadorMidiaSocial {
    private final LinkedinApi api;
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor(r -> { Thread t = new Thread(r); t.setDaemon(true); return t; });
    private final Map<String,Conteudo> agenda = new ConcurrentHashMap<>();

    public LinkedinAdapter(LinkedinApi api){ this.api = api; }

    public Resposta<Publicacao<?>> publicar(Conteudo conteudo) {
        try {
            String id = api.share(conteudo.getTexto());
            Publicacao<String> pub = new Publicacao<>("LINKEDIN", id, api.permalink(id), Instant.now());
            return Resposta.ok(pub, Map.of("acao","publicar"));
        } catch (Exception e) {
            return Resposta.erro("LN_ERR_PUB","falha ao publicar",e.getMessage());
        }
    }

    public Resposta<Publicacao<?>> agendar(Conteudo conteudo, Instant quando) {
        try {
            Instant alvo = quando == null ? Instant.now() : quando;
            long delay = Math.max(0, alvo.toEpochMilli() - Instant.now().toEpochMilli());
            String schedId = api.scheduleShare(conteudo.getTexto(), alvo);
            agenda.put(schedId, conteudo);
            scheduler.schedule(() -> {
                try { api.share(conteudo.getTexto()); } catch (Exception ignored) {}
            }, delay, TimeUnit.MILLISECONDS);
            Publicacao<String> pub = new Publicacao<>("LINKEDIN", schedId, api.permalink(schedId), Instant.now());
            return Resposta.ok(pub, Map.of("acao","agendar","quando",alvo.toString()));
        } catch (Exception e) {
            return Resposta.erro("LN_ERR_AGD","falha ao agendar",e.getMessage());
        }
    }

    public Resposta<Boolean> deletar(String idPlataforma) {
        try {
            boolean ok = api.deleteShare(idPlataforma);
            agenda.remove(idPlataforma);
            return ok ? Resposta.ok(Boolean.TRUE, Map.of()) : Resposta.erro("LN_ERR_DEL","nao encontrado",null);
        } catch (Exception e) {
            return Resposta.erro("LN_ERR_DEL","falha ao deletar",e.getMessage());
        }
    }

    public Resposta<Estatisticas> estatisticas(String idPlataforma) {
        try {
            Estatisticas es = new Estatisticas(api.reactions(idPlataforma), api.comments(idPlataforma), api.reposts(idPlataforma), api.views(idPlataforma));
            return Resposta.ok(es, Map.of());
        } catch (Exception e) {
            return Resposta.erro("LN_ERR_EST","falha estatisticas",e.getMessage());
        }
    }

    public Resposta<Boolean> health() {
        try {
            return api.alive() ? Resposta.ok(Boolean.TRUE, Map.of()) : Resposta.erro("LN_HEALTH","down",null);
        } catch (Exception e) {
            return Resposta.erro("LN_HEALTH","erro",e.getMessage());
        }
    }
}
