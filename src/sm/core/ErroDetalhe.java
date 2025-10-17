package sm.core;

public class ErroDetalhe {
    private final String codigo;
    private final String mensagem;
    private final String causa;

    public ErroDetalhe(String codigo, String mensagem, String causa) {
        this.codigo = codigo;
        this.mensagem = mensagem;
        this.causa = causa;
    }

    public String getCodigo() { return codigo; }
    public String getMensagem() { return mensagem; }
    public String getCausa() { return causa; }
}
