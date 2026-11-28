package basketball.service;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import basketball.model.Player;
import basketball.model.Position;
import basketball.model.Team;

public class DataManager {
    private List<Team> teams = new ArrayList<>();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public DataManager() {
        objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
         objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    public void addTeam(Team team) {
        teams.add(team);
    }

    public List<Team> getTeams() {
        return teams;
    }

    public List<Player> getAllPlayers() {
        List<Player> allPlayers = new ArrayList<>();
        for (Team team : teams) {
            allPlayers.addAll(team.getPlayers());
        }
        return allPlayers;
    }

    public List<Player> filterPlayersByPosition(Position position) {
        return getAllPlayers().stream()
                .filter(p -> p.getPosition() == position)
                .collect(Collectors.toList());
    }

    public List<Player> searchPlayersByName(String query) {
        if (query == null || query.trim().isEmpty()) {
            return getAllPlayers();
        }
        String lowerQuery = query.toLowerCase();
        return getAllPlayers().stream()
                .filter(p -> p.getName().toLowerCase().contains(lowerQuery))
                .collect(Collectors.toList());
    }

    public void saveToFile(File file) throws IOException {
        objectMapper.writeValue(file, teams);
    }

    public void loadFromFile(File file) throws IOException {
        Team[] loadedTeams = objectMapper.readValue(file, Team[].class);
        teams.clear();
        for (Team t : loadedTeams) {
            teams.add(t);
        }
    }

    public List<Player> filterPlayers(String nameQuery, Position position, String teamId) {
    return getAllPlayers().stream()
            .filter(p -> nameQuery == null || nameQuery.trim().isEmpty() ||
                    p.getName().toLowerCase().contains(nameQuery.trim().toLowerCase()))
            .filter(p -> position == null || p.getPosition() == position)
            .filter(p -> teamId == null || teamId.equals(p.getTeamId()))
            .collect(Collectors.toList());
    }
    public void removeTeam(String teamId) {
    teams.removeIf(t -> t.getId().equals(teamId));
    }

    public void removePlayer(String playerId) {
        for (Team team : teams) {
            team.removePlayer(playerId);
        }
    }
}