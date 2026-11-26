package carcassonne.game.board.tile.mock;

import carcassonne.game.board.tile.edge.Edge;

public class MockEdgeFalse extends Edge {

    /**
     * MockEdge constructor used for testing.
     */
    public MockEdgeFalse() {
    }

    public String toString() {
        return "This is the MockEdge";
    }
    
    public boolean connectable(Edge e) {
        return false;
    }
}
