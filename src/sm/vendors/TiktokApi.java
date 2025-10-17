package sm.vendors;

import java.time.Instant;
import java.util.UUID;

public final class TiktokApi {
    private final String key;
    public TiktokApi(String key){ this.key = key; }
    public String uploadVideo(String desc, String videoPath){ return "tt_" + UUID.randomUUID(); }
    public String scheduleVideo(String desc, String videoPath, Instant when){ return "tt_sched_" + UUID.randomUUID(); }
    public boolean deleteVideo(String id){ return id.startsWith("tt_"); }
    public long likes(String id){ return 60; }
    public long comments(String id){ return 7; }
    public long shares(String id){ return 8; }
    public long views(String id){ return 2000; }
    public boolean ok(){ return key != null; }
    public String watchUrl(String id){ return "https://tiktok.com/v/" + id; }
}
