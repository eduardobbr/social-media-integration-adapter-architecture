package sm.core;

import java.time.Instant;

public class AgendarAgora implements AgendamentoStrategy {
    public Instant resolver(Instant pedido) { return Instant.now(); }
}
