package carcassonne.game.board.segment;

import java.util.ArrayList;
import java.util.List;

import carcassonne.game.board.Board;
import carcassonne.game.board.position.Position;
import carcassonne.game.board.segment.meeple.Meeple;
import carcassonne.game.board.tile.*;
import carcassonne.game.board.tile.edge.Edge;

/**
 * Elementary part of a scored segment.
 * A SegmentPart may correspond, for example, to a piece of
 * road, a city tile, or a special tile element. It has a name
 * (used for textual representation) and a point value. The same
 * SegmentPart instance can be referenced by several edges
 * but is associated with a single Segment for scoring.
 */
public abstract class SegmentPart {

    protected String name;
    protected Segment segment;
    protected Meeple meeple = null;

    /**
     * Builds a new segment part.
     *
     * @param name textual representation or code of the part
     */
    public SegmentPart(String name) {
        this.name = name;
    }

    /*
    * return the point of the segment part
    */
    public abstract int getPoints();

    public void setSegment(Segment segment) {
        this.segment = segment;
    }

    public void setMeeple(Meeple m) {
        this.meeple = m;
    }

    public boolean hasMeeple() {
        return this.meeple != null;
    }

    public Segment getSegment() {
        return this.segment;
    }

    public String toString() {
        return this.name;
    }

    /**
     * Returns the meeple placed on this segment part to its owner, if any.
     * If there is no meeple on this part, this method does nothing.
     */
    public void returnMeeple() {
        if (this.meeple != null) {
            this.meeple.getOwner().incrementMeeplesRemaining();
            this.meeple = null;
        }
    }

    public abstract int getTotalPoints(Board board);

    public String getName() {
        return this.name;
    }

    /**
     * 
     * @return the position where the segment part is
     */
    public Position getPosition() {
        return this.segment.getParts().get(this);
    }

    /**
     * 
     * @param board the board 
     * @return the tile where the segment part is one the board given
     */
    public Tile getTile(Board board) {
        return board.getBoard().get(this.segment.getParts().get(this));
    }

    /**
     * return the 4 neighbors edges of the tile where the segmentPart is
     * @param board the board where the segment part is
     * @return a list of 4 neighbors edges
     */
    public List<Edge> getNeighborEdges(Board board) {
        List<Edge> neighEdges = new ArrayList<>();
        Tile tile = this.getTile(board);
        Tile curTile;
        if ((curTile = board.getLeftTile(tile)) != null) neighEdges.add(curTile.getRight());
        if ((curTile = board.getUpTile(tile)) != null) neighEdges.add(curTile.getDown());
        if ((curTile = board.getRightTile(tile)) != null) neighEdges.add(curTile.getLeft());
        if ((curTile = board.getDownTile(tile)) != null) neighEdges.add(curTile.getUp());
        return neighEdges;
    }

    public abstract boolean isComplete(Board board);
}
