package basketball;

import basketball.model.Player;
import basketball.model.Position;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PlayerTest {

    @Test
    void testPlayerCreationValidData() {
        Player player = new Player("1", "Teszt Elek", Position.PG, 10, 190, "T1");
        assertEquals("Teszt Elek", player.getName());
        assertEquals(10, player.getJerseyNumber());
        assertEquals(190, player.getHeightCm());
    }

    @Test
    void testInvalidJerseyNumberThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> 
            new Player("1", "Teszt Elek", Position.PG, -5, 190, "T1")
        );
    }

    @Test
    void testInvalidHeightThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> 
            new Player("1", "Teszt Elek", Position.PG, 10, -180, "T1")
        );
    }

    @Test
    void testPositionAssignment() {
        Player player = new Player("1", "Teszt Elek", Position.SF, 7, 200, "T1");
        assertEquals(Position.SF, player.getPosition());
    }
}