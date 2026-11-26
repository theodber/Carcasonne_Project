package carcassonne.game.board.segment;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import carcassonne.game.board.Board;
import carcassonne.game.board.position.Position;
import carcassonne.game.board.segment.meeple.Meeple;

/**
 * Groups several SegmentPart instances that form a scored entity.
 * A segment may represent, for example, a road, a city, or any
 * coherent set of parts of the same type. It keeps track of its
 * completion status for point calculation.
 */
public class Segment {

    private Map<SegmentPart, Position> parts;
    private List<SegmentPart> partOrder;

    /**
     * Creates an empty, initially incomplete segment.
     */
    public Segment() {
        this.parts = new HashMap<>();
        this.partOrder = new ArrayList<>();
    }

    /**
     * Creates a segment containing an initial part.
     *
     * @param initialPart first part that makes up this segment
     * @param pos         position of the initial part on the board
     */
    public Segment(SegmentPart initialPart, Position pos) {
        this.parts = new HashMap<>();
        this.partOrder = new ArrayList<>();
        this.addPart(initialPart, pos);
    }

    /**
     * Check if the segment contains a meeple
     * @return true if there is a meeple, false otherwise
     */
    public boolean hasMeeples() {
        for (SegmentPart onePart : this.parts.keySet()) {
            if (onePart.hasMeeple()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns all the meeples placed on this segment to their owners.
     */
    public void returnMeeples() {
        for (SegmentPart sp : this.parts.keySet()) {
            sp.returnMeeple();
        }
    }

    /**
     * Adds a new part to the segment.
     *
     * @param part part to add
     * @param pos  position of the part on the board
     */
    public void addPart(SegmentPart part, Position pos) {
        this.parts.put(part, pos);
        if (!this.partOrder.contains(part)) {
            this.partOrder.add(part);
        }
        part.setSegment(this);
    }

    public Map<SegmentPart, Position> getParts() {
        return parts;
    }

    public List<SegmentPart> getPartOrder() {
        return partOrder;
    }

    /**
     * Check if all the part of the segment form a complete segment and bring points
     * at the end of the game
     * 
     * @param board board to check on
     * @return true if the segment is complete, false otherwise
     */
    public boolean isComplete(Board board) {
        if (this.parts.isEmpty()) {
            return true;
        }
        for (SegmentPart part : this.parts.keySet()) {
            if (!part.isComplete(board)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Returns the meeples placed on this segment to their owners if the segment is complete.
     * 
     * @param board board to check on
     */
    public void returnMeeplesIfComplete(Board board) {
        if (this.isComplete(board)) {
            this.returnMeeples();
        }
    }

    /**
     * Computes the number of points for the segment.
     * If the segment is not complete, it does not yield any points.
     * Otherwise, the points of each SegmentPart are summed.
     *
     * @param board board to check on
     * @return total score of this segment, or 0 if incomplete
     */
    public int getPoints(Board board) {
        if (this.parts.isEmpty() || !this.isComplete(board)) {
            return 0;
        }
        int points = 0;
        for (SegmentPart part : this.parts.keySet()) {
            points += part.getPoints();
        }
        return points;
    }

    public int size() {
        return parts.size();
    }
    
    /**
     * Places a meeple on a specific segment part by index.
     *
     * @param m         meeple to place
     * @param partIndex index of the targeted part in insertion order
     */
    public void placeMeeple(Meeple m, int partIndex) {
        if (partIndex < 0 || partIndex >= this.partOrder.size()) {
            throw new IllegalArgumentException("Invalid segment part index: " + partIndex);
        }
        this.placeMeepleWithSegmentPart(m, this.partOrder.get(partIndex));
    }

    /**
     * Returns a segment part by index (based on insertion order).
     *
     * @param index selected part index
     * @return segment part at the given index
     */
    public SegmentPart getPartAtIndex(int index) {
        if (index < 0 || index >= this.partOrder.size()) {
            throw new IllegalArgumentException("Invalid segment part index: " + index);
        }
        return this.partOrder.get(index);
    }

    /**
     * Places a meeple on the given segment part.
     *
     * @param m            meeple to place
     * @param selectedPart targeted part of this segment
     */
    public void placeMeepleWithSegmentPart(Meeple m, SegmentPart selectedPart) {
        if (m == null) {
            throw new IllegalArgumentException("Meeple cannot be null.");
        }
        if (selectedPart == null || !this.parts.containsKey(selectedPart)) {
            throw new IllegalArgumentException("The selected segment part does not belong to this segment.");
        }
        if (this.hasMeeples()) {
            throw new IllegalStateException("This segment already contains a meeple.");
        }
        selectedPart.setMeeple(m);
    }

    /**
     * Merge two segment together to form one segment
     * @param other the other segment
     */
    public void merge(Segment other) {
        if (this == other || other == null) {
            return; 
        }
        for (Map.Entry<SegmentPart, Position> entry : other.getParts().entrySet()) {
            this.addPart(entry.getKey(), entry.getValue());
        }
        other.getParts().clear();
        other.getPartOrder().clear();
    }

    
    
}
