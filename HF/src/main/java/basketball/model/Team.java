package basketball.model;

import java.util.ArrayList;
import java.util.List;

public class Team {
    private String id;
    private String name;
    private String city;
    private int foundedYear;
    private List<Player> players = new ArrayList<>();

    public Team() {}

    public Team(String id, String name, String city, int foundedYear) {
        this.id = id;
        this.name = name;
        this.city = city;
        this.foundedYear = foundedYear;
    }

    public void addPlayer(Player player) {
        if (player == null) throw new IllegalArgumentException("A játékos nem lehet null!");
        if (players.stream().anyMatch(p -> p.getId().equals(player.getId()))) {
            throw new IllegalArgumentException("A játékos már hozzá van adva a csapathoz!");
        }
        players.add(player);
        player.setTeamId(this.id);
    }

    public void removePlayer(String playerId) {
        players.removeIf(p -> p.getId().equals(playerId));
    }

    public double getAverageHeight() {
        if (players.isEmpty()) return 0.0;
        return players.stream().mapToInt(Player::getHeightCm).average().orElse(0.0);
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public int getFoundedYear() { return foundedYear; }
    public void setFoundedYear(int foundedYear) { this.foundedYear = foundedYear; }

    public List<Player> getPlayers() { return players; }
    public void setPlayers(List<Player> players) { this.players = players; }

    @Override
    public String toString() {
        return name + " (" + city + ")";
    }
}