package carcassonne.game.board.tile.edge;

import carcassonne.game.board.segment.zone.Zone;

/**
 * Tile edge carrying a single zone (field, city, ...).
 */
public class SimpleEdge extends Edge{
    
    private Zone zone;

    /**
     * @param zone zone associated with this edge
     */
    public SimpleEdge(Zone zone){
        this.zone = zone;
    }

    /**
     * Returns the zone associated with this edge.
     *
     * @return the zone
     */
    public Zone getZone() {
        return zone;
    }

    /**
     * Returns a string representation of this edge.
     *
     * @return the string representation
     */
    public String toString(){
        return this.zone.toString();
    }

    /**
     * Checks whether this edge can connect to another edge.
     *
     * @param e edge to compare with
     * @return {@code true} when both edges are compatible, {@code false} otherwise
     */
    @Override
    public boolean connectable(Edge e) {
        // Two simple edges are compatible when they carry zones of the same type
        // (e.g. City with City, Field with Field). Path edges are handled by
        // PathEdge.connectable.
        if (!(e instanceof SimpleEdge)) {
            return false;
        }
        SimpleEdge edge = (SimpleEdge) e;
        if (zone == null || edge.getZone() == null) {
            return false;
        }
        return zone.getClass().equals(edge.getZone().getClass());
    }
}
