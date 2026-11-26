package carcassonne.game.player;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class PlayerTest {

    private Player player;

    @BeforeEach
    public void before() {
        this.player = new Player("p1");
    }

    @Test
    public void testIncrementMeeplesRemaining() {
        player.incrementMeeplesRemaining();
        assertEquals(8, player.getMeeplesRemaining());
    }

    @Test
    public void testDecrementMeeplesRemaining() {
        player.decrementMeeplesRemaining();
        assertEquals(6, player.getMeeplesRemaining());
    }
}
