package carcassonne.game.board;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import carcassonne.game.board.position.Position;
import carcassonne.game.board.segment.Segment;
import carcassonne.game.board.segment.SegmentPart;
import carcassonne.game.board.tile.Tile;
import carcassonne.game.board.tile.edge.Edge;
import carcassonne.game.board.tile.edge.PathEdge;
import carcassonne.game.board.tile.edge.SimpleEdge;

/**
 * Represents the game board as a mapping from positions to placed tiles.
 * The first tile can be placed anywhere; from the second tile onward,
 * each placement must have at least one orthogonal neighbor and all
 * touching edges must be compatible.
 */
public class Board {

    private Map<Position, Tile> board;
    private static final int[][] DIRECTIONS = { {0, 1}, {0, -1}, {-1, 0}, {1, 0} };

    public Board() {
        this.board = new HashMap<>();
    }

    public Map<Position, Tile> getBoard() {
        return board;
    }

    public int getTotalTiles() {
        return board.size();
    }

    public void removeTile(Position position) {
        this.board.remove(position);
    }

    /**
     * Checks whether a tile can be placed at a given position.
     *
     * @param tile     tile to place
     * @param position target position
     * @return when placement is valid
     */
    public boolean canPlace(Tile tile, Position position) {
        // Position must be free. From the second tile onward, at least one direct
        // neighbor is required.
        if (board.containsKey(position)
            || (getTotalTiles() != 0 && retrieveDirectNeighbors(position).isEmpty())) {
            return false;
        }
        return connectionToOtherTile(tile, position);
    }

    /**
     * Verifies edge compatibility between the tile and its existing direct
     * neighbors.
     *
     * @param tile     tile to connect
     * @param position target position
     * @return when all neighboring edges are compatible
     */
    public boolean connectionToOtherTile(Tile tile, Position position) {
    int x = position.getX();
    int y = position.getY();

    Edge[] edgesTile = {
        tile.getUp(),
        tile.getDown(),
        tile.getLeft(),
        tile.getRight()
    };

    for (int i = 0; i < DIRECTIONS.length; i++) {
        int dx = DIRECTIONS[i][0];
        int dy = DIRECTIONS[i][1];

        Tile otherTile = board.get(new Position(x + dx, y + dy));
        if (otherTile != null) {
            Edge oppositeEdge = getOppositeEdge(otherTile, i);
            if (!oppositeEdge.connectable(edgesTile[i])) {
                return false;
            }
        }
    }
    return true;
    }

    /**
     * Computes the four direct neighbor positions (up, down, left, right)
     * around the given position.
     *
     * The directions are defined by the constant DIRECTIONS and correspond
     * to the four orthogonal tiles adjacent to the given position.
     *
     * @param position the reference position
     * @return a list containing the four neighboring positions
     */
    private List<Position> getNeighborPositions(Position position) {
    List<Position> res = new ArrayList<>();

    int x = position.getX();
    int y = position.getY();

    for (int[] dir : DIRECTIONS) {
        res.add(new Position(x + dir[0], y + dir[1]));
    }

    return res;
    }

    /**
     * Returns the edge of a neighboring tile that faces the current tile
     * according to the direction index.
     *
     * The index corresponds to the DIRECTIONS array:
     * 0 -> neighbor above  (return its DOWN edge)
     * 1 -> neighbor below  (return its UP edge)
     * 2 -> neighbor left   (return its RIGHT edge)
     * 3 -> neighbor right  (return its LEFT edge)
     *
     * @param tile the neighboring tile
     * @param directionIndex index corresponding to a direction in DIRECTIONS
     * @return the edge of the neighboring tile facing the current tile
     */
    private Edge getOppositeEdge(Tile tile, int directionIndex) {
    switch (directionIndex) {
        case 0: return tile.getDown();  // voisin au-dessus
        case 1: return tile.getUp();    // voisin en-dessous
        case 2: return tile.getRight(); // voisin à gauche
        case 3: return tile.getLeft();  // voisin à droite
        default: return null;
    }
}

    /**
     * Retrieves tiles directly adjacent (up, down, left, right) to a position.
     *
     * @param position center position
     * @return list of direct neighbors
     */
    public List<Tile> retrieveDirectNeighbors(Position position) {
    List<Tile> neighbors = new ArrayList<>();

    for (Position p : getNeighborPositions(position)) {
        Tile tile = board.get(p);
        if (tile != null) {
            neighbors.add(tile);
        }
    }

    return neighbors;
    }

    /**
     * Retrieves all adjacent tiles around a position, including diagonals.
     *
     * @param position center position
     * @return list of neighboring tiles in the surrounding 3x3 area, excluding
     *         center
     */
    public List<Tile> retrieveAllNeighbors(Position position) {
        List<Tile> neighbors = new ArrayList<>();
        int x = position.getX();
        int y = position.getY();
        Tile neighbor;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                if (dx == 0 && dy == 0) {
                    continue;
                }
                if ((neighbor = board.get(new Position(x + dx, y + dy))) != null) {
                    neighbors.add(neighbor);
                }
            }
        }
        return neighbors;
    }

    /**
     * Places a tile when the placement is valid.
     *
     * @param tile     tile to place
     * @param position target position
     * @throws CannotPlaceException when placement rules are not satisfied
     */
    public void placeTile(Tile tile, Position position) throws CannotPlaceException {
        if (canPlace(tile, position)) {
            board.put(position, tile);
            tile.setPosition(position);
            initSegmentsForTile(tile, position);
            connectSegments(tile);
        } else {
            throw new CannotPlaceException("impossible de placer cette tuile a la position x : " + position.getX()
                    + " y : " + position.getY());
        }
    }

    /**
     * Removes all placed tiles from the board.
     */
    public void clearBoard() {
        board.clear();
    }

    /**
     * Returns the tile located at a relative position from the given tile.
     *
     * @param tile the reference tile
     * @param dx horizontal offset
     * @param dy vertical offset
     * @return the neighboring tile if present, null otherwise
     */
    private Tile getNeighbor(Tile tile, int dx, int dy) {
        Position p = tile.getPosition();
        return board.get(new Position(p.getX() + dx, p.getY() + dy));
    }
    
    public Tile getLeftTile(Tile tile) {
        return getNeighbor(tile, -1, 0);
    }

    public Tile getRightTile(Tile tile) {
        return getNeighbor(tile, 1, 0);
    }

    public Tile getUpTile(Tile tile) {
        return getNeighbor(tile, 0, -1);
    }

    public Tile getDownTile(Tile tile) {
        return getNeighbor(tile, 0, 1);
    }

    /**
     * Retrieves tiles directly adjacent (up, down, left, right) to a position.
     * But only the ones that are free
     *
     * @param position center position
     * @return list of direct free neighbors
     */
    public List<Position> retrieveDirectFreeNeighbors(Position position) {
    List<Position> neighbors = new ArrayList<>();

    for (Position p : getNeighborPositions(position)) {
        if (!board.containsKey(p)) {
            neighbors.add(p);
        }
    }

    return neighbors;
    }

    /**
     * Retrieves all free positions that are directly adjacent
     * to at least one tile currently placed on the board.
     *
     * A position is considered free if it is not already occupied by a tile
     * in the board map.
     *
     * @return a set containing all unique free adjacent positions around
     *         the tiles currently present on the board
     */
    public Set<Position> getFreeAdjacentPosition() {
        Set<Position> positions = new HashSet<>();
        for (Tile tile : this.board.values()) {
            List<Position> freeNeighbors = this.retrieveDirectFreeNeighbors(tile.getPosition());
            for (Position freePosition : freeNeighbors) {
                positions.add(freePosition);
            }
        }
        return positions;
    }

    /**
     * Returns all positions where the given tile can be legally placed
     * on the board.
     *
     * The method iterates over all free positions adjacent to the tiles
     * currently present on the board and checks if the tile can be placed at each
     * position.
     *
     * @param tile the tile to test
     * @return a list of valid positions where the tile can be placed.
     *         The list is empty if no placement is possible.
     */
    public List<Position> getAllPlacablePosition(Tile tile) {
        List<Position> res = new ArrayList<>();
        for (Position position : this.getFreeAdjacentPosition()) {
            if (canPlace(tile, position))
                res.add(position);
        }
        return res;
    }

    /**
     * Determines whether the given tile can be placed on the board
     * in at least one position and in at least one orientation.
     *
     * The method tests the four possible orientations of the tile.
     * If at least one orientation allows a valid placement, the method returns
     * true.
     *
     * @param tile the tile to test
     * @return true if the tile can be placed on the board, false otherwise
     */
    public boolean isPlacable(Tile tile) {
        for (int i = 0; i < 4; i++) {
            tile.clockWiseRotate();
            if (!this.getAllPlacablePosition(tile).isEmpty())
                return true;
        }
        return false;
    }

    /**
     * Connects the segments of the given tile with its neighbors.
     *
     * @param tile the tile for which to connect segments
     */
    private void connectSegments(Tile tile) {
        Tile neighbor;
        if ((neighbor = getUpTile(tile)) != null) {
            mergeEdges(tile.getUp(), neighbor.getDown());
        }
        if ((neighbor = getDownTile(tile)) != null) {
            mergeEdges(tile.getDown(), neighbor.getUp());
        }
        if ((neighbor = getLeftTile(tile)) != null) {
            mergeEdges(tile.getLeft(), neighbor.getRight());
        }
        if ((neighbor = getRightTile(tile)) != null) {
            mergeEdges(tile.getRight(), neighbor.getLeft());
        }
    }

    /**
     * Merges the segments of two edges.
     *
     * @param edge1 the first edge
     * @param edge2 the second edge
     */
    private void mergeEdges(Edge edge1, Edge edge2) {
        if (edge1 instanceof SimpleEdge && edge2 instanceof SimpleEdge) {
            SimpleEdge se1 = (SimpleEdge) edge1;
            SimpleEdge se2 = (SimpleEdge) edge2;
            se1.getZone().getSegment().merge(se2.getZone().getSegment());
        } 
        else if (edge1 instanceof PathEdge && edge2 instanceof PathEdge) {
            PathEdge pe1 = (PathEdge) edge1;
            PathEdge pe2 = (PathEdge) edge2;
            if (pe1.getPath() instanceof SegmentPart) {
                SegmentPart p1 = (SegmentPart) pe1.getPath();
                SegmentPart p2 = (SegmentPart) pe2.getPath();
                p1.getSegment().merge(p2.getSegment());
            }
            pe1.getZone1().getSegment().merge(pe2.getZone2().getSegment());
            pe1.getZone2().getSegment().merge(pe2.getZone1().getSegment());
        }
    }

    /**
     * Initializes the segments for the given tile at the specified position.
     *
     * @param tile the tile for which to initialize segments
     * @param position the position of the tile
     */
    private void initSegmentsForTile(Tile tile, Position position) {
        if (tile.getMonastery() != null) {
            SegmentPart monastery = tile.getMonastery();
            if (monastery.getSegment() == null) {
                Segment segment = new Segment();
                segment.addPart(monastery, position);
            } else if (!monastery.getSegment().getParts().containsKey(monastery)) {
                monastery.getSegment().addPart(monastery, position);
            }
        }
        for (SegmentPart part : collectParts(tile)) {
            if (part.getSegment() == null) {
                Segment segment = new Segment();
                segment.addPart(part, position);
            } else if (!part.getSegment().getParts().containsKey(part)) {
                part.getSegment().addPart(part, position);
            }
        }
    }

    /**
     * Collects all segment parts from the edges of the given tile.
     *
     * @param tile the tile for which to collect parts
     * @return the list of segment parts
     */
    private List<SegmentPart> collectParts(Tile tile) {
        List<SegmentPart> parts = new ArrayList<>();
        collectPartsFromEdge(tile.getUp(), parts);
        collectPartsFromEdge(tile.getRight(), parts);
        collectPartsFromEdge(tile.getDown(), parts);
        collectPartsFromEdge(tile.getLeft(), parts);
        return parts;
    }

    /**
     * Collects segment parts from a single edge.
     *
     * @param edge the edge from which to collect parts
     * @param parts the list to which to add the parts
     */
    private void collectPartsFromEdge(Edge edge, List<SegmentPart> parts) {
        if (edge instanceof SimpleEdge) {
            SimpleEdge se = (SimpleEdge) edge;
            parts.add(se.getZone());
        } else if (edge instanceof PathEdge) {
            PathEdge pe = (PathEdge) edge;
            parts.add(pe.getZone1());
            parts.add(pe.getZone2());
            if (pe.getPath() instanceof SegmentPart) {
                parts.add((SegmentPart) pe.getPath());
            }
        }
    }

}
