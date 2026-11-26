package carcassonne.game.board.tile;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import carcassonne.game.board.segment.path.Road;
import carcassonne.game.board.segment.path.Stream;
import carcassonne.game.board.segment.zone.Field;
import carcassonne.game.board.tile.edge.PathEdge;
import carcassonne.game.board.tile.mock.MockEdgeTrue;

import org.junit.jupiter.api.Test;

public class PathEdgeTest {

    @Test
    public void testConnectableTrueForMirroredEdge() {
        Field leftZone = new Field();
        Field rightZone = new Field();
        Stream stream = new Stream();
        PathEdge edge = new PathEdge(leftZone, stream, rightZone);
        PathEdge mirrored = new PathEdge(rightZone, stream, leftZone);

        assertTrue(edge.connectable(mirrored));
    }

    @Test
    public void testConnectableTrueForNonMirroredEdge() {
        Field leftZone = new Field();
        Field rightZone = new Field();
        Stream stream = new Stream();
        Road road = new Road();
        PathEdge edge = new PathEdge(leftZone, stream, rightZone);
        PathEdge mirrored = new PathEdge(leftZone, road, rightZone);

        assertFalse(edge.connectable(mirrored));
    }


    @Test
    public void testConnectableFalseForNonPathEdge() {
        PathEdge edge = new PathEdge(new Field(), new Stream(), new Field());

        assertFalse(edge.connectable(new MockEdgeTrue()));
    }
}
