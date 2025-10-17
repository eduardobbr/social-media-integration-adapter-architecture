package sm.factory;

import sm.core.Plataforma;

import java.util.Map;

public class Configuracao {
    private final Plataforma plataforma;
    private final Map<String,String> credenciais;

    public Configuracao(Plataforma plataforma, Map<String,String> credenciais) {
        this.plataforma = plataforma;
        this.credenciais = credenciais;
    }

    public Plataforma getPlataforma() { return plataforma; }
    public Map<String, String> getCredenciais() { return credenciais; }
}
