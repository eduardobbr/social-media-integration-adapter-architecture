package sm.vendors;

import java.time.Instant;
import java.util.UUID;

public final class LinkedinApi {
    private final String clientId;
    public LinkedinApi(String clientId){ this.clientId = clientId; }
    public String share(String text){ return "ln_" + UUID.randomUUID(); }
    public String scheduleShare(String text, Instant when){ return "ln_sched_" + UUID.randomUUID(); }
    public boolean deleteShare(String id){ return id.startsWith("ln_"); }
    public long reactions(String id){ return 15; }
    public long comments(String id){ return 3; }
    public long reposts(String id){ return 2; }
    public long views(String id){ return 220; }
    public boolean alive(){ return clientId != null; }
    public String permalink(String id){ return "https://linkedin.com/feed/update/" + id; }
}
