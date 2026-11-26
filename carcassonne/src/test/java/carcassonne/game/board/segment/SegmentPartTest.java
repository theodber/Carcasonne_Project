package carcassonne.game.board.segment;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import carcassonne.game.board.Board;
import carcassonne.game.board.CannotPlaceException;

public abstract class SegmentPartTest {

    protected Board board;
    protected int pointsBeforeCompletion;
    protected int pointsAfterCompletion;
    protected boolean canBeComplete = true;
    protected SegmentPart part;

    @BeforeEach
    public void before() throws CannotPlaceException {
        board = new Board();
        part = createSegmentPart();
    }

    protected abstract SegmentPart createSegmentPart();

    public abstract void completePart() throws CannotPlaceException;

    @Test 
    public void testGetPoints() throws CannotPlaceException{
        assertEquals(pointsBeforeCompletion, part.getTotalPoints(board));
        completePart();
        assertEquals(pointsAfterCompletion, part.getTotalPoints(board));
    }

    @Test 
    public void testIsComplete() throws CannotPlaceException{
        assertFalse(part.isComplete(board));
        completePart();
        if (canBeComplete) {
            assertTrue(part.isComplete(board));
        } else {
            assertFalse(part.isComplete(board));
        }
    }
}
