package sm.factory;

import sm.core.GerenciadorMidiaSocial;
import sm.core.Plataforma;
import sm.adapters.*;
import sm.vendors.*;

import java.util.*;

public class SocialMediaFactory {
    public static GerenciadorMidiaSocial criar(Configuracao cfg){
        Plataforma p = cfg.getPlataforma();
        Map<String,String> c = cfg.getCredenciais();
        switch (p){
            case TWITTER -> { return new TwitterAdapter(new TwitterApi(c.get("token"))); }
            case INSTAGRAM -> { return new InstagramAdapter(new InstagramApi(c.get("appId"), c.get("appSecret"))); }
            case LINKEDIN -> { return new LinkedinAdapter(new LinkedinApi(c.get("clientId"))); }
            case TIKTOK -> { return new TiktokAdapter(new TiktokApi(c.get("key"))); }
            default -> throw new IllegalArgumentException("plataforma nao suportada");
        }
    }
}
