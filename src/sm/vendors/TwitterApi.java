package sm.vendors;

import java.time.Instant;
import java.util.UUID;

public final class TwitterApi {
    private final String token;
    public TwitterApi(String token) { this.token = token; }
    public String postTweet(String text) { return "tw_" + UUID.randomUUID(); }
    public String scheduleTweet(String text, Instant when) { return "tw_sched_" + UUID.randomUUID(); }
    public boolean deleteTweet(String id) { return id.startsWith("tw_"); }
    public long likes(String id){ return 10; }
    public long replies(String id){ return 2; }
    public long retweets(String id){ return 3; }
    public long views(String id){ return 120; }
    public boolean ping(){ return token != null && !token.isEmpty(); }
    public String urlFor(String id){ return "https://twitter.com/x/status/" + id; }
}
