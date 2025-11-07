import java.sql.Timestamp;

public class Match {
    private int user1Id;
    private int user2Id;
    private double score;
    private Timestamp matchedOn;
    private boolean isNotified;
    private boolean user1Accepts;
    private boolean user2Accepts;

    public Match(int user1Id, int user2Id, double score, Timestamp matchedOn,
                 boolean isNotified, boolean user1Accepts, boolean user2Accepts) {
        this.user1Id = user1Id;
        this.user2Id = user2Id;
        this.score = score;
        this.matchedOn = matchedOn;
        this.isNotified = isNotified;
        this.user1Accepts = user1Accepts;
        this.user2Accepts = user2Accepts;
    }

    public int getUser1Id() { return user1Id; }
    public int getUser2Id() { return user2Id; }
    public double getScore() { return score; }
    public Timestamp getMatchedOn() { return matchedOn; }
    public boolean isNotified() { return isNotified; }
    public boolean isUser1Accepts() { return user1Accepts; }
    public boolean isUser2Accepts() { return user2Accepts; }
}
