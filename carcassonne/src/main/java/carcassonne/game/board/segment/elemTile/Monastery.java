package carcassonne.game.board.segment.elemTile;

import carcassonne.game.board.Board;

/**
 * "Monastery" element placed in the center of a tile.
 */
public class Monastery extends ElementTile {

    /**
     * Creates a monastery.
     */
    public Monastery() {
        super("A");
    } 

    /**
     * Checks whether the monastery is complete
     *
     * @param board board to check on
     * @return when the monastery is complete
     */
    public boolean isComplete(Board board) {
        return (board.retrieveAllNeighbors(this.getPosition()).size() == 8);   
    }

    /**
     * Calculates the points for the monastery based on the number of neighbors
     * tiles
     *
     * @param board board to check on
     * @return points for the monastery
     */
    public int getTotalPoints(Board board) {
        return (board.retrieveAllNeighbors(this.getPosition()).size())+1;
    }

    @Override
    public int getPoints() {
        return 0;
    }
}

