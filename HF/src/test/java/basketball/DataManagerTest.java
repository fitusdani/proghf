package basketball;

import basketball.model.Player;
import basketball.model.Position;
import basketball.model.Team;
import basketball.service.DataManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DataManagerTest {
    private DataManager dataManager;

    @BeforeEach
    void setUp() {
        dataManager = new DataManager();
        Team team = new Team("T1", "Falco", "Szombathely", 1980);
        Player p1 = new Player("P1", "Perl Zoltán", Position.SG, 9, 195, "T1");
        Player p2 = new Player("P2", "Keller Ákos", Position.C, 14, 208, "T1");
        team.addPlayer(p1);
        team.addPlayer(p2);
        dataManager.addTeam(team);
    }

    @Test
    void testFilterPlayersByPosition() {
        List<Player> centers = dataManager.filterPlayersByPosition(Position.C);
        assertEquals(1, centers.size());
        assertEquals("Keller Ákos", centers.get(0).getName());
    }

    @Test
    void testSearchPlayersByName() {
        List<Player> results = dataManager.searchPlayersByName("Perl");
        assertEquals(1, results.size());
        assertEquals("Perl Zoltán", results.get(0).getName());
    }

    @Test
    void testSaveAndLoadDatabase(@TempDir Path tempDir) throws IOException {
        File file = tempDir.resolve("database_test.json").toFile();
        
        dataManager.saveToFile(file);
        assertTrue(file.exists());

        DataManager newManager = new DataManager();
        newManager.loadFromFile(file);

        assertEquals(1, newManager.getTeams().size());
        assertEquals(2, newManager.getAllPlayers().size());
    }
}