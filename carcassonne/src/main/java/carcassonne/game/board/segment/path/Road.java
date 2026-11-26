package carcassonne.game.board.segment.path;

import carcassonne.game.board.Board;
import carcassonne.game.board.segment.SegmentPart;
import carcassonne.game.board.tile.Tile;
import carcassonne.game.board.tile.edge.Edge;
import carcassonne.game.board.tile.edge.PathEdge;

/**
 * Road segment part
 */
public class Road extends SegmentPart implements Path {
    /**
     * Creates a road segment part.
     */
    public Road() {
        super("r");
    }

    /**
     * Calculates the total points for the road.
     *
     * @param board current board
     * @return total points for the road
     */
    public int getTotalPoints(Board board) {
        return this.getSegment().getParts().size();
    }

    /**
     * Checks whether the road segment is complete.
     *
     * A road is considered complete when, for every part of its segment,
     * each tile side carrying this road is directly connected on the
     * neighboring tile to another PathEdge whose path belongs to the
     * same segment. If a neighboring tile is missing or the opposite
     * edge does not continue the road segment, the road is not complete.
     *
     * This mirrors the logic used for cities, but applied to PathEdge
     * instead of SimpleEdge.
     *
     * @param board current board
     * @return when the road is complete
     */
    public boolean isComplete(Board board) {
        if (this.getSegment() == null || this.getSegment().getParts().isEmpty()) {
            return false;
        }

        for (SegmentPart part : this.getSegment().getParts().keySet()) {
            Tile tile = part.getTile(board);
            if (tile == null) {
                return false;
            }
            if (!checkEdgeContinuity(board, tile, tile.getUp(),
                    board.getUpTile(tile), t -> t.getDown())) {
                return false;
            }
            if (!checkEdgeContinuity(board, tile, tile.getRight(),
                    board.getRightTile(tile), t -> t.getLeft())) {
                return false;
            }
            if (!checkEdgeContinuity(board, tile, tile.getDown(),
                    board.getDownTile(tile), t -> t.getUp())) {
                return false;
            }
            if (!checkEdgeContinuity(board, tile, tile.getLeft(),
                    board.getLeftTile(tile), t -> t.getRight())) {
                return false;
            }
        }
        return true;
    }

    /**
     * Checks that a road edge on a tile is properly continued on the
     * neighboring tile.
     *
     * If edge is a PathEdge whose path belongs to this
     * road's segment, then there must be a neighboring tile and the
     * opposite edge on that neighbor must also be a PathEdge
     * whose path belongs to the same segment. If the edge does not
     * carry this road, no constraint is applied and the method returns
     * true.
     *
     * @param board             current board
     * @param tile              tile on which the edge is located
     * @param edge              edge to check on tile
     * @param neighbor          neighboring tile in the corresponding direction
     * @param oppositeExtractor function giving, from neighbor, the
     *                          opposite edge that should continue the road
     * @return true if the continuity condition is satisfied, false otherwise
     */
    private boolean checkEdgeContinuity(Board board, Tile tile, Edge edge,
                                        Tile neighbor, java.util.function.Function<Tile, Edge> oppositeExtractor) {
        if (!(edge instanceof PathEdge)) {
            return true;
        }
        PathEdge pe = (PathEdge) edge;
        Path path = pe.getPath();
        if (!(path instanceof SegmentPart)) {
            return true;
        }
        SegmentPart pathPart = (SegmentPart) path;
        if (pathPart.getSegment() != this.getSegment()) {
            return true;
        }

        if (neighbor == null) {
            return false;
        }
        Edge opposite = oppositeExtractor.apply(neighbor);
        if (!(opposite instanceof PathEdge)) {
            return false;
        }

        Path oppPath = ((PathEdge) opposite).getPath();
        if (!(oppPath instanceof SegmentPart)) {
            return false;
        }
        SegmentPart oppPart = (SegmentPart) oppPath;
        return oppPart.getSegment() == this.getSegment();
    }

    @Override
    public int getPoints() {
        return 1;
    }
}
