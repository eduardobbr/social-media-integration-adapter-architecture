package sm.core;

import java.time.Instant;

public class Publicacao<T> {
    private final String plataforma;
    private final T idPlataforma;
    private final String url;
    private final Instant criadoEm;

    public Publicacao(String plataforma, T idPlataforma, String url, Instant criadoEm) {
        this.plataforma = plataforma;
        this.idPlataforma = idPlataforma;
        this.url = url;
        this.criadoEm = criadoEm;
    }

    public String getPlataforma() { return plataforma; }
    public T getIdPlataforma() { return idPlataforma; }
    public String getUrl() { return url; }
    public Instant getCriadoEm() { return criadoEm; }
}
