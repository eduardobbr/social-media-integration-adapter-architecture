package sm.adapters;

import sm.core.*;
import sm.vendors.TiktokApi;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.*;

public class TiktokAdapter implements GerenciadorMidiaSocial {
    private final TiktokApi api;
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor(r -> { Thread t = new Thread(r); t.setDaemon(true); return t; });
    private final Map<String,Conteudo> agenda = new ConcurrentHashMap<>();

    public TiktokAdapter(TiktokApi api){ this.api = api; }

    public Resposta<Publicacao<?>> publicar(Conteudo conteudo) {
        try {
            String id = api.uploadVideo(conteudo.getTexto(), conteudo.getMidias()==null? null : (conteudo.getMidias().isEmpty()? null : conteudo.getMidias().get(0)));
            Publicacao<String> pub = new Publicacao<>("TIKTOK", id, api.watchUrl(id), Instant.now());
            return Resposta.ok(pub, Map.of("acao","publicar"));
        } catch (Exception e) {
            return Resposta.erro("TT_ERR_PUB","falha ao publicar",e.getMessage());
        }
    }

    public Resposta<Publicacao<?>> agendar(Conteudo conteudo, Instant quando) {
        try {
            Instant alvo = quando == null ? Instant.now() : quando;
            long delay = Math.max(0, alvo.toEpochMilli() - Instant.now().toEpochMilli());
            String path = conteudo.getMidias()==null? null : (conteudo.getMidias().isEmpty()? null : conteudo.getMidias().get(0));
            String schedId = api.scheduleVideo(conteudo.getTexto(), path, alvo);
            agenda.put(schedId, conteudo);
            scheduler.schedule(() -> {
                try { api.uploadVideo(conteudo.getTexto(), path); } catch (Exception ignored) {}
            }, delay, TimeUnit.MILLISECONDS);
            Publicacao<String> pub = new Publicacao<>("TIKTOK", schedId, api.watchUrl(schedId), Instant.now());
            return Resposta.ok(pub, Map.of("acao","agendar","quando",alvo.toString()));
        } catch (Exception e) {
            return Resposta.erro("TT_ERR_AGD","falha ao agendar",e.getMessage());
        }
    }

    public Resposta<Boolean> deletar(String idPlataforma) {
        try {
            boolean ok = api.deleteVideo(idPlataforma);
            agenda.remove(idPlataforma);
            return ok ? Resposta.ok(Boolean.TRUE, Map.of()) : Resposta.erro("TT_ERR_DEL","nao encontrado",null);
        } catch (Exception e) {
            return Resposta.erro("TT_ERR_DEL","falha ao deletar",e.getMessage());
        }
    }

    public Resposta<Estatisticas> estatisticas(String idPlataforma) {
        try {
            Estatisticas es = new Estatisticas(api.likes(idPlataforma), api.comments(idPlataforma), api.shares(idPlataforma), api.views(idPlataforma));
            return Resposta.ok(es, Map.of());
        } catch (Exception e) {
            return Resposta.erro("TT_ERR_EST","falha estatisticas",e.getMessage());
        }
    }

    public Resposta<Boolean> health() {
        try {
            return api.ok() ? Resposta.ok(Boolean.TRUE, Map.of()) : Resposta.erro("TT_HEALTH","down",null);
        } catch (Exception e) {
            return Resposta.erro("TT_HEALTH","erro",e.getMessage());
        }
    }
}
