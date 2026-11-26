package carcassonne.game.board.segment.path;

/**
 * Stream path implementation.
 */
public class Stream implements Path {

    private String name;

    /**
     * Creates a stream path.
     */
    public Stream() {
        this.name = "s";
    }

    @Override
    public String toString() {
        return this.name;
    }
}
