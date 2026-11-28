package basketball.model;

public class Player {
    private String id;
    private String name;
    private Position position;
    private int jerseyNumber;
    private int heightCm;
    private String teamId;

    public Player() {}

    public Player(String id, String name, Position position, int jerseyNumber, int heightCm, String teamId) {
        if (jerseyNumber < 0 || jerseyNumber > 99) {
            throw new IllegalArgumentException("A mezszámnak 0 és 99 között kell lennie!");
        }
        if (heightCm <= 0) {
            throw new IllegalArgumentException("A magasságnak pozitívnak kell lennie!");
        }
        this.id = id;
        this.name = name;
        this.position = position;
        this.jerseyNumber = jerseyNumber;
        this.heightCm = heightCm;
        this.teamId = teamId;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Position getPosition() { return position; }
    public void setPosition(Position position) { this.position = position; }

    public int getJerseyNumber() { return jerseyNumber; }
    public void setJerseyNumber(int jerseyNumber) {
        if (jerseyNumber < 0 || jerseyNumber > 99) {
            throw new IllegalArgumentException("A mezszámnak 0 és 99 között kell lennie!");
        }
        this.jerseyNumber = jerseyNumber;
    }

    public int getHeightCm() { return heightCm; }
    public void setHeightCm(int heightCm) {
        if (heightCm <= 0) {
            throw new IllegalArgumentException("A magasságnak pozitívnak kell lennie!");
        }
        this.heightCm = heightCm;
    }

    public String getTeamId() { return teamId; }
    public void setTeamId(String teamId) { this.teamId = teamId; }

    // Új mező a Player osztályban:
private java.util.List<MatchStat> stats = new java.util.ArrayList<>();

// Új metódusok a Player osztályban:
public void addMatchStat(MatchStat stat) {
    if (stat == null) throw new IllegalArgumentException("A statisztika nem lehet null!");
    stats.add(stat);
}

public java.util.List<MatchStat> getStats() { return stats; }
public void setStats(java.util.List<MatchStat> stats) { this.stats = stats; }

public double getAveragePoints() {
    return stats.stream().mapToInt(MatchStat::getPoints).average().orElse(0.0);
}

public double getAverageRebounds() {
    return stats.stream().mapToInt(MatchStat::getRebounds).average().orElse(0.0);
}

public double getAverageAssists() {
    return stats.stream().mapToInt(MatchStat::getAssists).average().orElse(0.0);
}
}