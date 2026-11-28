package basketball;

import basketball.model.Player;
import basketball.model.Position;
import basketball.model.Team;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TeamTest {
    private Team team;

    @BeforeEach
    void setUp() {
        team = new Team("T1", "Teszt SE", "Budapest", 2000);
    }

    @Test
    void testAddPlayerToTeam() {
        Player player = new Player("P1", "Játékos 1", Position.PG, 4, 185, null);
        team.addPlayer(player);

        assertEquals(1, team.getPlayers().size());
        assertEquals("T1", player.getTeamId());
    }

    @Test
    void testRemovePlayerFromTeam() {
        Player player = new Player("P1", "Játékos 1", Position.PG, 4, 185, null);
        team.addPlayer(player);
        team.removePlayer("P1");

        assertTrue(team.getPlayers().isEmpty());
    }

    @Test
    void testCalculateAverageHeight() {
        Player p1 = new Player("P1", "Játékos 1", Position.PG, 4, 180, null);
        Player p2 = new Player("P2", "Játékos 2", Position.C, 15, 200, null);

        team.addPlayer(p1);
        team.addPlayer(p2);

        assertEquals(190.0, team.getAverageHeight(), 0.01);
    }

    @Test
    void testDuplicatePlayerAdditionThrowsException() {
        Player p1 = new Player("P1", "Játékos 1", Position.PG, 4, 180, null);
        team.addPlayer(p1);

        assertThrows(IllegalArgumentException.class, () -> team.addPlayer(p1));
    }
}