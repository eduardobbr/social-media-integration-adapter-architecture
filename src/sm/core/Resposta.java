package sm.core;

import java.util.Map;

public class Resposta<T> {
    public enum Status { OK, ERRO }
    private final Status status;
    private final T dados;
    private final ErroDetalhe erro;
    private final Map<String,Object> meta;

    private Resposta(Status status, T dados, ErroDetalhe erro, Map<String,Object> meta) {
        this.status = status; this.dados = dados; this.erro = erro; this.meta = meta;
    }

    public static <T> Resposta<T> ok(T dados, Map<String,Object> meta){ return new Resposta<>(Status.OK, dados, null, meta); }
    public static <T> Resposta<T> erro(String cod, String msg, String causa){ return new Resposta<>(Status.ERRO, null, new ErroDetalhe(cod,msg,causa), null); }

    public Status getStatus() { return status; }
    public T getDados() { return dados; }
    public ErroDetalhe getErro() { return erro; }
    public Map<String,Object> getMeta() { return meta; }
}
