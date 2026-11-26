package carcassonne.game;

import static org.junit.jupiter.api.Assertions.*;

import carcassonne.game.board.Board;
import carcassonne.game.board.CannotPlaceException;
import carcassonne.game.board.position.Position;
import carcassonne.game.board.segment.Segment;
import carcassonne.game.board.segment.SegmentPart;
import carcassonne.game.board.tile.Tile;
import carcassonne.game.board.tile.mock.MockEdgeTrue;
import carcassonne.game.player.Player;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class GameTest {

    private List<Player> players;
    private List<Tile> tiles;

    @BeforeEach
    public void setUp() {
        players = new ArrayList<>();
        players.add(new Player("p1"));
        players.add(new Player("p2"));

        tiles = new ArrayList<>();
        tiles.add(new Tile(new MockEdgeTrue(), new MockEdgeTrue(), new MockEdgeTrue(), new MockEdgeTrue()));
        tiles.add(new Tile(new MockEdgeTrue(), new MockEdgeTrue(), new MockEdgeTrue(), new MockEdgeTrue()));
        tiles.add(new Tile(new MockEdgeTrue(), new MockEdgeTrue(), new MockEdgeTrue(), new MockEdgeTrue()));
    }

    @Test
    public void testAddPlayer() {
        Game game = new Game(players, tiles);
        Player p3 = new Player("p3");
        game.addPlayer(p3);
        assertEquals(3, game.getPlayers().size());
        assertTrue(game.getPlayers().contains(p3));
    }

    @Test
    public void testNextRoundIncrementsRound() {
        Game game = new Game(players, tiles);
        game.nextRound();
        game.nextRound();
        assertEquals(2, game.getRoundNumber());
    }

    @Test
    public void testGetRemainingTilesDecreasesAfterOffer() {
        Game game = new Game(players, tiles);
        assertEquals(3, game.getRemainingTiles());
        game.offerNextTile();
        assertEquals(2, game.getRemainingTiles());
    }

    @Test
    public void testOfferNextTileReturnsSameTileWhenAlreadyOffered() {
        Game game = new Game(players, tiles);
        Tile first = game.offerNextTile();
        Tile second = game.offerNextTile();
        assertSame(first, second);
        assertNotNull(game.getOfferedTile());
    }

    @Test
    public void testOfferNextTileThrowsWhenNoPlayableTile() {
        Game game = new Game(players, new ArrayList<>());
        assertThrows(NoSuchElementException.class, game::offerNextTile);
        assertTrue(game.isGameOver());
    }

    @Test
    public void testIsGameOver() {
        Game game = new Game(players, new ArrayList<>());
        assertTrue(game.isGameOver());
    }

    @Test
    public void testPlayOfferedTilePlacesTileAndClearsOffer() throws CannotPlaceException {
        Game game = new Game(players, tiles);
        game.offerNextTile();
        game.playOfferedTile(new Position(0, 0), null, null);
        assertEquals(1, game.getBoard().getTotalTiles());
        assertNull(game.getOfferedTile());
        assertEquals(1, game.getRoundNumber());
    }


    @Test
    public void testFinishTurnAdvancesRoundAndCurrentPlayer() {
        Game game = new Game(players, tiles);
        Player before = game.getCurrentPlayer();

        game.finishTurn();
        assertEquals(1, game.getRoundNumber());
        assertNotSame(before, game.getCurrentPlayer());
    }

    @Test
    public void testPlayOneRoundSuccessAdvancesRoundAndCurrentPlayer() throws CannotPlaceException {
        Game game = new Game(players, tiles);
        Player before = game.getCurrentPlayer();

        Tile tile = new Tile(new MockEdgeTrue(), new MockEdgeTrue(), new MockEdgeTrue(), new MockEdgeTrue());
        game.playOneRound(tile, new Position(0, 0), null, null);
        assertEquals(1, game.getBoard().getTotalTiles());
        assertEquals(1, game.getRoundNumber());
        assertNotSame(before, game.getCurrentPlayer());
    }

    @Test
    public void testPlaceMeepleDecrementsMeeple() {
        Game game = new Game(players, tiles);
        Player current = game.getCurrentPlayer();
        int before = current.getMeeplesRemaining();

        Segment segment = new Segment();
        segment.addPart(new TestSegmentPart(true, 0, 0), new Position(0, 0));

        game.placeMeeple(segment, 0);

        assertEquals(before - 1, current.getMeeplesRemaining());
        assertTrue(current.getSegments().contains(segment));
    }

    @Test
    public void testPlaceMeepleThrowsWhenSegmentIsNull() {
        Game game = new Game(players, tiles);
        assertThrows(IllegalArgumentException.class, () -> game.placeMeeple(null, 0));
    }

    @Test
    public void testPlaceMeepleThrowsWhenPartIndexIsInvalid() {
        Game game = new Game(players, tiles);
        Segment segment = new Segment();
        segment.addPart(new TestSegmentPart(true, 0, 0), new Position(0, 0));
        assertThrows(IllegalArgumentException.class, () -> game.placeMeeple(segment, 3));
    }

    @Test
    public void testMeepleThrowsWhenCurrentPlayerHasNoMeeple() {
        Game game = new Game(players, tiles);
        Player current = game.getCurrentPlayer();
        for (int i = 0; i < 7; i++) {
            current.decrementMeeplesRemaining();
        }

        Segment segment = new Segment();
        segment.addPart(new TestSegmentPart(true, 0, 0), new Position(0, 0));
        assertThrows(IllegalStateException.class, () -> game.placeMeeple(segment, 0));
    }

    @Test
    public void testPlayOneRoundWithMeepleThrows() {
        Game game = new Game(players, tiles);
        Tile tile = new Tile(new MockEdgeTrue(), new MockEdgeTrue(), new MockEdgeTrue(), new MockEdgeTrue());
        Segment segment = new Segment();
        segment.addPart(new TestSegmentPart(true, 0, 0), new Position(0, 0));

        assertThrows(IllegalArgumentException.class,
                () -> game.playOneRound(tile, new Position(0, 0), segment, null));
    }

    @Test
    public void testPlayOneRoundMeepleSegmentNotPlacedTile() {
        Game game = new Game(players, tiles);
        Tile tile = new Tile(new MockEdgeTrue(), new MockEdgeTrue(), new MockEdgeTrue(), new MockEdgeTrue());
        Segment otherTileSegment = new Segment();
        otherTileSegment.addPart(new TestSegmentPart(true, 0, 0), new Position(5, 5));

        assertThrows(IllegalArgumentException.class,
                () -> game.playOneRound(tile, new Position(0, 0), otherTileSegment, 0));
    }

    @Test
    public void testScoreEndGameThrowsIfGameNotOver() {
        Game game = new Game(players, tiles);
        assertThrows(IllegalStateException.class, game::scoreEndGame);
    }

    @Test
    public void testScoreEndGameAddsRemainingPoints() {
        Game game = new Game(players, new ArrayList<>());
        Player p1 = game.getPlayers().get(0);
        Segment segment = new Segment();
        segment.addPart(new TestSegmentPart(false, 0, 6), new Position(0, 0));
        p1.getSegments().add(segment);

        assertDoesNotThrow(game::scoreEndGame);
        assertEquals(6, p1.getScore());
        assertTrue(game.isEndGameScored());

        game.scoreEndGame();
        assertEquals(6, p1.getScore());
    }

    private static class TestSegmentPart extends SegmentPart {
        private final boolean complete;
        private final int points;
        private final int totalPoints;

        TestSegmentPart(boolean complete, int points, int totalPoints) {
            super("test");
            this.complete = complete;
            this.points = points;
            this.totalPoints = totalPoints;
        }

        @Override
        public int getPoints() {
            return points;
        }

        @Override
        public int getTotalPoints(Board board) {
            return totalPoints;
        }

        @Override
        public boolean isComplete(Board board) {
            return complete;
        }
    }
}
