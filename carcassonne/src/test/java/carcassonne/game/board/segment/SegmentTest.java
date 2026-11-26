package carcassonne.game.board.segment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import carcassonne.game.board.Board;
import carcassonne.game.board.position.Position;


public class SegmentTest {

    private Segment segment;
    private SegmentPart mock1;
    private Position position;
    private Board board;


    @BeforeEach
    public void before() {
        this.segment = new Segment();
        this.mock1 = new MockSegmentPart(false, false);
        this.position = new Position(0, 0);
        this.board = new Board();
    }


    @Test 
    public void testAddPart() {
        assertEquals(0, segment.size());
        segment.addPart(mock1, position);
        assertEquals(1, segment.size());
        assertTrue(segment.getParts().keySet().contains(mock1));
    }

    @Test 
    public void testIsCompleteNoPart() {
        assertTrue(segment.isComplete(board));
    }

    @Test 
    public void testIsCompleteFalse() {
        segment.addPart(new MockSegmentPart(true, false),position);
        segment.addPart(mock1,position);
        assertFalse(segment.isComplete(board));
    }

    @Test 
    public void testIsCompleteTrue() {
        segment.addPart(new MockSegmentPart(true, false),position);
        segment.addPart(new MockSegmentPart(true, false),position);
        assertTrue(segment.isComplete(board));
    }

    @Test 
    public void testEmptySegmentNoPoint() {
        assertEquals(0, segment.getPoints(board));
    }

}