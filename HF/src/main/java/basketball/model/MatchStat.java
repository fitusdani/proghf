package basketball.model;

public class MatchStat {
    private String opponent;
    private String date;
    private int points;
    private int rebounds;
    private int assists;

    public MatchStat() {}

    public MatchStat(String opponent, String date, int points, int rebounds, int assists) {
        if (points < 0 || rebounds < 0 || assists < 0) {
            throw new IllegalArgumentException("A statisztikák nem lehetnek negatívak!");
        }
        this.opponent = opponent;
        this.date = date;
        this.points = points;
        this.rebounds = rebounds;
        this.assists = assists;
    }

    public String getOpponent() { return opponent; }
    public void setOpponent(String opponent) { this.opponent = opponent; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public int getPoints() { return points; }
    public void setPoints(int points) { this.points = points; }

    public int getRebounds() { return rebounds; }
    public void setRebounds(int rebounds) { this.rebounds = rebounds; }

    public int getAssists() { return assists; }
    public void setAssists(int assists) { this.assists = assists; }
}