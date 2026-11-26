package carcassonne.game.board.tile.edge;

import carcassonne.game.board.segment.path.Path;
import carcassonne.game.board.segment.zone.Zone;

/**
 * Tile edge composed of a zone, a path, and another zone.
 * Allows modeling, for example, a road crossing two fields.
 */
public class PathEdge extends Edge{
    
    private Zone zone1;
    private Path path;
    private Zone zone2;

    /**
     * @param zone1 first zone adjacent to the path
     * @param path  path located on this edge
     * @param zone2 second zone adjacent to the path
     */
    public PathEdge(Zone zone1, Path path, Zone zone2){
        this.zone1 = zone1;
        this.path = path;
        this.zone2 = zone2;
    }

    /**
     * Returns the first zone adjacent to the path.
     *
     * @return the first zone
     */
    public Zone getZone1() {
        return zone1;
    }

    /**
     * Returns the path located on this edge.
     *
     * @return the path
     */
    public Path getPath() {
        return path;
    }

    /**
     * Returns the second zone adjacent to the path.
     *
     * @return the second zone
     */
    public Zone getZone2() {
        return zone2;
    }

    public String toString(){
        return this.zone1.toString()+this.path.toString()+this.zone2.toString();
    }

    /**
     * Check if two path edge are connectable 
     * @param e other edge
     * @return true if they are, false otherwise
     */
    public boolean connectable(Edge e) {
        if (!(e instanceof PathEdge)) {
            return false;
        }
        PathEdge other = (PathEdge) e;

        // Two path edges are compatible if they carry zones of the same
        // types (field with field, city with city, ...) in opposite order
        // and a path of the same type (road with road, stream with stream).
        if (zone1 == null || zone2 == null || other.getZone1() == null || other.getZone2() == null) {
            return false;
        }
        if (path == null || other.getPath() == null) {
            return false;
        }

        boolean zonesMatch = zone1.getClass().equals(other.getZone2().getClass())
                           && zone2.getClass().equals(other.getZone1().getClass());
        boolean pathsMatch = path.getClass().equals(other.getPath().getClass());

        return zonesMatch && pathsMatch;
    }

    

}
