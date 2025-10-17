package sm.core;

import java.time.Instant;

public interface AgendamentoStrategy {
    Instant resolver(Instant pedido);
}
