package carcassonne.game.board.segment.zone;

import carcassonne.game.board.Board;
import carcassonne.game.board.segment.SegmentPart;
import carcassonne.game.board.segment.zone.elemCity.ElementCity;
import carcassonne.game.board.tile.Tile;
import carcassonne.game.board.tile.edge.Edge;
import carcassonne.game.board.tile.edge.SimpleEdge;

/**
 * Zone of type city.
 * The city is composed of an ElementCity (with or without blazon)
 * which influences its representation and base score.
 */
public class City extends Zone {

    private final ElementCity element;
    private int pointTile;

    /**
     * Creates a city from a city element.
     *
     * @param element element describing the city (blazon, simple, ...)
     */
    public City(ElementCity element) {
        super(element.getRepresentation());
        this.pointTile = 1 + element.getBonus();
        this.element = element;
    }

    public ElementCity getElement() {
        return element;
    }

    public int getPoints() {
        return pointTile;
    }

    /**
     * Calculate and return the total of points that the City has
     * 
     * @param board the board in which the City is
     * @return the number of points
     */
    public int getTotalPoints(Board board) {
        int res = 0;
        for (SegmentPart part : this.getSegment().getParts().keySet()) {
            res += part.getPoints();
        }
        return res;
    }

    /**
     * Checks whether the city is complete.
     *
     * A city is considered complete when, for every part of the segment,
     * each side of the tile where this part appears that contains this
     * city is directly adjacent to another city on the neighboring tile.
     *
     * So every border where the city touches the edge of a tile
     * must be closed by another city edge; if a neighboring tile is missing
     * or if the opposite edge is not a city, the city is not complete.
     *
     * @param board board to check on
     * @return when the city is complete
     */
    public boolean isComplete(Board board) {
        for (SegmentPart onePart : this.getSegment().getParts().keySet()) {
            Tile tile = onePart.getTile(board);
            if (tile == null) {
                return false;
            }

            Edge up = tile.getUp();
            if (up instanceof SimpleEdge && ((SimpleEdge) up).getZone() == onePart) {
                Tile neighbor = board.getUpTile(tile);
                if (neighbor == null) {
                    return false;
                }
                Edge opposite = neighbor.getDown();
                if (!(opposite instanceof SimpleEdge)
                        || !(((SimpleEdge) opposite).getZone() instanceof City)) {
                    return false;
                }
            }

            Edge right = tile.getRight();
            if (right instanceof SimpleEdge && ((SimpleEdge) right).getZone() == onePart) {
                Tile neighbor = board.getRightTile(tile);
                if (neighbor == null) {
                    return false;
                }
                Edge opposite = neighbor.getLeft();
                if (!(opposite instanceof SimpleEdge)
                        || !(((SimpleEdge) opposite).getZone() instanceof City)) {
                    return false;
                }
            }

            Edge down = tile.getDown();
            if (down instanceof SimpleEdge && ((SimpleEdge) down).getZone() == onePart) {
                Tile neighbor = board.getDownTile(tile);
                if (neighbor == null) {
                    return false;
                }
                Edge opposite = neighbor.getUp();
                if (!(opposite instanceof SimpleEdge)
                        || !(((SimpleEdge) opposite).getZone() instanceof City)) {
                    return false;
                }
            }

            Edge left = tile.getLeft();
            if (left instanceof SimpleEdge && ((SimpleEdge) left).getZone() == onePart) {
                Tile neighbor = board.getLeftTile(tile);
                if (neighbor == null) {
                    return false;
                }
                Edge opposite = neighbor.getRight();
                if (!(opposite instanceof SimpleEdge)
                        || !(((SimpleEdge) opposite).getZone() instanceof City)) {
                    return false;
                }
            }
        }
        return true;
    }
}
