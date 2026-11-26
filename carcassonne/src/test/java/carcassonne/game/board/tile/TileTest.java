package carcassonne.game.board.tile;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import carcassonne.game.board.segment.SegmentPart;
import carcassonne.game.board.segment.elemTile.Monastery;
import carcassonne.game.board.segment.path.Path;
import carcassonne.game.board.segment.zone.City;
import carcassonne.game.board.segment.zone.Field;
import carcassonne.game.board.segment.zone.Zone;
import carcassonne.game.board.segment.zone.elemCity.NonBlazon;
import carcassonne.game.board.tile.edge.Edge;
import carcassonne.game.board.tile.edge.PathEdge;
import carcassonne.game.board.tile.edge.SimpleEdge;
import carcassonne.game.board.tile.mock.MockEdgeTrue;
import carcassonne.game.board.Board;

public class TileTest {
    
    private Tile tile;
    private Edge up;
    private Edge right;
    private Edge down;
    private Edge left;

    @BeforeEach 
    public void before() {
        up = new MockEdgeTrue();
        right = new MockEdgeTrue();
        down = new MockEdgeTrue();
        left = new MockEdgeTrue();
        tile = new Tile(up, right, down, left);
    }

    @Test 
    public void testClockWiseRotate() {
        assertSame(tile.getUp(), up);
        assertSame(tile.getRight(), right);
        assertSame(tile.getDown(), down);
        assertSame(tile.getLeft(), left);
        tile.clockWiseRotate();
        assertSame(tile.getUp(), left);
        assertSame(tile.getRight(), up);
        assertSame(tile.getDown(), right);
        assertSame(tile.getLeft(), down);
    }


    /**
     * Test that getSegmentPartByNumber returns the monastery when edgeIndex is 4
     */
    @Test 
    public void testGetSegmentPartByNumberMonastery() {
        Monastery monastery = new Monastery();
        tile.setMonastery(monastery);
        
        SegmentPart result = tile.getSegmentPartByNumber(4, 0);
        
        assertSame(result, monastery);
    }

    /**
     * Test that getSegmentPartByNumber returns the zone from SimpleEdge for each direction
     */
    @Test 
    public void testGetSegmentPartByNumberSimpleEdgeUp() {
        Zone zone = new City(new NonBlazon());
        SimpleEdge edge = new SimpleEdge(zone);
        tile.setUp(edge);
        
        SegmentPart result = tile.getSegmentPartByNumber(0, 0);
        
        assertSame(result, zone);
    }

    @Test 
    public void testGetSegmentPartByNumberSimpleEdgeRight() {
        Zone zone = new Field();
        SimpleEdge edge = new SimpleEdge(zone);
        tile.setRight(edge);
        
        SegmentPart result = tile.getSegmentPartByNumber(1, 0);
        
        assertSame(result, zone);
    }

    @Test 
    public void testGetSegmentPartByNumberSimpleEdgeDown() {
        Zone zone = new City(new NonBlazon());
        SimpleEdge edge = new SimpleEdge(zone);
        tile.setDown(edge);
        
        SegmentPart result = tile.getSegmentPartByNumber(2, 0);
        
        assertSame(result, zone);
    }

    @Test 
    public void testGetSegmentPartByNumberSimpleEdgeLeft() {
        Zone zone = new Field();
        SimpleEdge edge = new SimpleEdge(zone);
        tile.setLeft(edge);
        
        SegmentPart result = tile.getSegmentPartByNumber(3, 0);
        
        assertSame(result, zone);
    }

    /**
     * Test that getSegmentPartByNumber returns zone1 from PathEdge when partIndex is 0
     */
    @Test 
    public void testGetSegmentPartByNumberPathEdgeZone1() {
        Zone zone1 = new Field();
        Zone zone2 = new Field();
        Path path = new MockPath();
        PathEdge edge = new PathEdge(zone1, path, zone2);
        tile.setUp(edge);
        
        SegmentPart result = tile.getSegmentPartByNumber(0, 0);
        
        assertSame(result, zone1);
    }

    /**
     * Test that getSegmentPartByNumber returns the path from PathEdge when partIndex is 1 and path is SegmentPart
     */
    @Test 
    public void testGetSegmentPartByNumberPathEdgePath() {
        Zone zone1 = new Field();
        Zone zone2 = new Field();
        MockSegmentPath path = new MockSegmentPath();
        PathEdge edge = new PathEdge(zone1, path, zone2);
        tile.setRight(edge);
        
        SegmentPart result = tile.getSegmentPartByNumber(1, 1);
        
        assertSame(result, path);
    }

    /**
     * Test that getSegmentPartByNumber returns zone2 from PathEdge when partIndex is 2
     */
    @Test 
    public void testGetSegmentPartByNumberPathEdgeZone2() {
        Zone zone1 = new Field();
        Zone zone2 = new City(new NonBlazon());
        Path path = new MockPath();
        PathEdge edge = new PathEdge(zone1, path, zone2);
        tile.setDown(edge);
        
        SegmentPart result = tile.getSegmentPartByNumber(2, 2);
        
        assertSame(result, zone2);
    }

    /**
     * Test that getSegmentPartByNumber returns null when partIndex is out of range for PathEdge
     */
    @Test 
    public void testGetSegmentPartByNumberPathEdgeInvalidPartIndex() {
        Zone zone1 = new Field();
        Zone zone2 = new Field();
        Path path = new MockPath();
        PathEdge edge = new PathEdge(zone1, path, zone2);
        tile.setLeft(edge);
        
        SegmentPart result = tile.getSegmentPartByNumber(3, 5);
        
        assertNull(result);
    }

    /**
     * Test that getSegmentPartByNumber returns null for invalid edgeIndex
     */
    @Test 
    public void testGetSegmentPartByNumberInvalidEdgeIndex() {
        SegmentPart result = tile.getSegmentPartByNumber(10, 0);
        
        assertNull(result);
    }


    /**
     * Mock implementation of Path interface for testing
     */
    private static class MockPath implements Path {
        @Override
        public String toString() {
            return "MockPath";
        }
    }

    private static class MockSegmentPath extends SegmentPart implements Path {
        public MockSegmentPath() {
            super("P");
        }

        @Override
        public int getPoints() {
            return 0;
        }

        @Override
        public int getTotalPoints(Board board) {
            return 0;
        }

        @Override
        public boolean isComplete(Board board) {
            return false;
        }
    }

}
