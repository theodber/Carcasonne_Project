package carcassonne.game.board.segment.zone;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import carcassonne.game.board.Board;
import carcassonne.game.board.segment.Segment;
import carcassonne.game.board.segment.SegmentPart;
import carcassonne.game.board.tile.Tile;
import carcassonne.game.board.tile.edge.Edge;
import carcassonne.game.board.tile.edge.PathEdge;
import carcassonne.game.board.tile.edge.SimpleEdge;

/**
 * Zone of type field.
 */
public class Field extends Zone{
    
    public Field(){
        super("f");
    }

    /**
     * A field is never complete and bring points only at the end of the game
     * 
     * @param board board to check on
     * @return when the field is complete
     */
    public boolean isComplete(Board board){
        return false;
    }

    public int getPoints(){
        return 0;
    }

    /**
     * Calculate and return the total of points that the Field has
     * 
     * @param board the board in which the Field is
     * @return the number of points
     */
    public int getTotalPoints(Board board) {
        List<Segment> countedCities = new ArrayList<>();

        for (SegmentPart fieldPart : this.getSegment().getParts().keySet()) {
            Tile tile = fieldPart.getTile(board);
            Set<Zone> zonesOnTile = new HashSet<>();
            zonesOnTile.add(getZone1(tile.getUp()));
            zonesOnTile.add(getZone2(tile.getUp()));
            zonesOnTile.add(getZone1(tile.getRight()));
            zonesOnTile.add(getZone2(tile.getRight()));
            zonesOnTile.add(getZone1(tile.getDown()));
            zonesOnTile.add(getZone2(tile.getDown()));
            zonesOnTile.add(getZone1(tile.getLeft()));
            zonesOnTile.add(getZone2(tile.getLeft()));
            for (Zone zone : zonesOnTile) {
                if (zone != null && !zone.equals(fieldPart)) {
                    if (areNeighbors(fieldPart, zone, tile)) {
                        if (isCity(zone) && zone.getSegment() != null) {
                            Segment citySegment = zone.getSegment();
                            if (!countedCities.contains(citySegment) && citySegment.isComplete(board)) {
                                countedCities.add(citySegment);
                            }
                        }
                    }
                }
            }
        }
        return countedCities.size() * 3;
    }

    /**
     * Return if two segments of the same tile are neighbors or not, that is to say if they are directly connected or not
     * @param p1 one segment part
     * @param p2 a second segment part
     * @param tile the tile 
     * @return true if p1 and p2 are neighbors, false otherwise
     */
    private boolean areNeighbors(SegmentPart p1, SegmentPart p2, Tile tile) {
        if (p1 == null || p2 == null || tile == null) return false;
        
        Zone leftUp = getZone1(tile.getUp());
        Zone rightUp = getZone2(tile.getUp());
        Zone upRight = getZone1(tile.getRight());
        Zone downRight = getZone2(tile.getRight());
        Zone leftDown = getZone1(tile.getDown());
        Zone rightDow = getZone2(tile.getDown());
        Zone downLeft = getZone1(tile.getLeft());
        Zone upLeft = getZone2(tile.getLeft());

        return isPair(p1, p2, rightUp, upRight) || 
               isPair(p1, p2, downRight, leftDown) || 
               isPair(p1, p2, rightDow, downLeft) || 
               isPair(p1, p2, upLeft, leftUp);
    }

    /**
     * Check if the two segment parts correspond to the two zone in one sens or the other
     * @param p1 
     * @param p2
     * @param z1
     * @param z2
     * @return
     */
    private boolean isPair(SegmentPart p1, SegmentPart p2, Zone z1, Zone z2) {
        if (z1 == null || z2 == null) return false;
        return (p1.equals(z1) && p2.equals(z2)) || (p1.equals(z2) && p2.equals(z1));
    }

    /**
     * Return the zone1 if the edge is a PathEdge and the zone if the edge is a SimpleEdge
     * @param e the Edge
     * @return the correct zone
     */
    private Zone getZone1(Edge e) {
        if (e == null) return null;
        if (e instanceof SimpleEdge) return ((SimpleEdge) e).getZone();
        if (e instanceof PathEdge) return ((PathEdge) e).getZone1();
        return null;
    }

    /**
     * Return the zone2 if the edge is a PathEdge and the zone if the edge is a SimpleEdge
     * @param e the Edge
     * @return the correct zone
     */
    private Zone getZone2(Edge e) {
        if (e == null) return null;
        if (e instanceof SimpleEdge) return ((SimpleEdge) e).getZone();
        if (e instanceof PathEdge) return ((PathEdge) e).getZone2();
        return null;
    }

    /**
     * Return true if the segment part is a city
     * @param part the segment part 
     * @return true if the segment part is a city, false otherwise
     */
     private boolean isCity(SegmentPart part) {
        return part != null && part instanceof City;
    }

}
