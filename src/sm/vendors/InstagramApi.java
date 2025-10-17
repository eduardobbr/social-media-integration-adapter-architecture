package sm.vendors;

import java.time.Instant;
import java.util.UUID;

public final class InstagramApi {
    private final String appId;
    private final String appSecret;
    public InstagramApi(String appId, String appSecret){ this.appId = appId; this.appSecret = appSecret; }
    public String createPost(String caption, String[] media){ return "ig_" + UUID.randomUUID(); }
    public String schedulePost(String caption, String[] media, Instant when){ return "ig_sched_" + UUID.randomUUID(); }
    public boolean deletePost(String id){ return id.startsWith("ig_"); }
    public long likes(String id){ return 40; }
    public long comments(String id){ return 5; }
    public long shares(String id){ return 4; }
    public long impressions(String id){ return 500; }
    public boolean health(){ return appId != null && appSecret != null; }
    public String link(String id){ return "https://instagram.com/p/" + id; }
}
