package sm.core;

import java.time.Instant;

public class AgendarParaData implements AgendamentoStrategy {
    public Instant resolver(Instant pedido) {
        return pedido == null ? Instant.now() : pedido;
    }
}
