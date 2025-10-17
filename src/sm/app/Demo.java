package sm.app;

import sm.core.*;
import sm.factory.*;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

public class Demo {
    public static void main(String[] args) {
        Map<Plataforma,GerenciadorMidiaSocial> ativos = new HashMap<>();
        for(Configuracao cfg: ConfigLoader.carregarDoAmbiente()){
            GerenciadorMidiaSocial g = SocialMediaFactory.criar(cfg);
            Resposta<Boolean> h = g.health();
            if(h.getStatus() == Resposta.Status.OK && Boolean.TRUE.equals(h.getDados())){
                ativos.put(cfg.getPlataforma(), g);
            }
        }
        if(ativos.isEmpty()){
            ativos.put(Plataforma.TWITTER, SocialMediaFactory.criar(new Configuracao(Plataforma.TWITTER, Map.of("token","demo"))));
            ativos.put(Plataforma.INSTAGRAM, SocialMediaFactory.criar(new Configuracao(Plataforma.INSTAGRAM, Map.of("appId","demo","appSecret","demo"))));
            ativos.put(Plataforma.LINKEDIN, SocialMediaFactory.criar(new Configuracao(Plataforma.LINKEDIN, Map.of("clientId","demo"))));
            ativos.put(Plataforma.TIKTOK, SocialMediaFactory.criar(new Configuracao(Plataforma.TIKTOK, Map.of("key","demo"))));
        }

        Conteudo c1 = new Conteudo("Post unificado demo", List.of("midia1.jpg"), null);
        Conteudo c2 = new Conteudo("Post agendado demo", List.of("video.mp4"), Instant.now().plus(3, ChronoUnit.SECONDS));

        for(var e : ativos.entrySet()){
            GerenciadorMidiaSocial g = e.getValue();
            Resposta<Publicacao<?>> r1 = g.publicar(c1);
            System.out.println(e.getKey()+" publicar: "+r1.getStatus()+(r1.getDados()!=null? " id="+r1.getDados().getIdPlataforma():""));

            Resposta<Publicacao<?>> r2 = g.agendar(c2, c2.getAgendarPara());
            System.out.println(e.getKey()+" agendar: "+r2.getStatus()+(r2.getDados()!=null? " id="+r2.getDados().getIdPlataforma():""));

            if(r1.getDados()!=null){
                String id = String.valueOf(r1.getDados().getIdPlataforma());
                Resposta<Estatisticas> es = g.estatisticas(id);
                System.out.println(e.getKey()+" estatisticas: "+es.getStatus()+(es.getDados()!=null? " views="+es.getDados().getVisualizacoes():""));
            }
        }
    }
}
