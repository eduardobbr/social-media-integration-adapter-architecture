package sm.core;

import java.time.Instant;
import java.util.List;

public class Conteudo {
    private final String texto;
    private final List<String> midias;
    private final Instant agendarPara;

    public Conteudo(String texto, List<String> midias, Instant agendarPara) {
        this.texto = texto;
        this.midias = midias;
        this.agendarPara = agendarPara;
    }

    public String getTexto() { return texto; }
    public List<String> getMidias() { return midias; }
    public Instant getAgendarPara() { return agendarPara; }
}
