package carcassonne.game.board.tile.mock;

import carcassonne.game.board.tile.edge.Edge;

public class MockEdgeTrue extends Edge {

    /**
     * MockEdge constructor used for testing.
     */
    public MockEdgeTrue() {
    }

    public String toString() {
        return "This is the MockEdge";
    }
    
    public boolean connectable(Edge e) {
        return true;
    }
}
