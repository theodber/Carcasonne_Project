package carcassonne.game.board.tile.edge;

/**
 * Side of a tile.
 * An edge can be a simple SimpleEdge or contain a path
 * PathEdge. Its textual representation encodes the zones and
 * segments it carries.
 */
public abstract class Edge {

    public Edge(){
    }

    public abstract String toString();

    public abstract boolean connectable(Edge e);
}
