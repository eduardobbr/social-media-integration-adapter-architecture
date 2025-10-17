package sm.factory;

import sm.core.Plataforma;

import java.util.*;

public class ConfigLoader {
    public static List<Configuracao> carregarDoAmbiente() {
        List<Configuracao> lista = new ArrayList<>();

        String tw = System.getenv("TWITTER_TOKEN");
        if(tw != null && !tw.isEmpty()){
            lista.add(new Configuracao(Plataforma.TWITTER, Map.of("token", tw)));
        }
        String igApp = System.getenv("IG_APP_ID");
        String igSecret = System.getenv("IG_APP_SECRET");
        if(igApp != null && igSecret != null){
            lista.add(new Configuracao(Plataforma.INSTAGRAM, Map.of("appId", igApp, "appSecret", igSecret)));
        }
        String lnId = System.getenv("LINKEDIN_CLIENT_ID");
        if(lnId != null){
            lista.add(new Configuracao(Plataforma.LINKEDIN, Map.of("clientId", lnId)));
        }
        String ttKey = System.getenv("TIKTOK_KEY");
        if(ttKey != null){
            lista.add(new Configuracao(Plataforma.TIKTOK, Map.of("key", ttKey)));
        }
        return lista;
    }
}
