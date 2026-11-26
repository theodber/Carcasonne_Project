package carcassonne.game.board.position;

/**
 * Coordinates on the board.
 */
public class Position {
    private final int x;
    private final int y;

    /**
     * Creates a board position.
     *
     * @param x horizontal coordinate
     * @param y vertical coordinate
     */
    public Position(int x, int y) {
        this.x = x;
        this.y = y;
    }

    /**
     * Returns the hash code of this position.
     *
     * @return the hash code
     */
    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + x;
        result = prime * result + y;
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (! (obj instanceof Position)) {
            return false;
        }
        Position other = (Position) obj;
        return x == other.x && y == other.y;
    }



    public int getX() { return x; }
    public int getY() { return y; }

}
