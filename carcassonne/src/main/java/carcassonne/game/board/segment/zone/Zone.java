package carcassonne.game.board.segment.zone;

import carcassonne.game.board.segment.SegmentPart;

/**
 * Zone of a tile (field, city, etc.).
 * A Zone is a part of a tile belonging to a larger segment.
 * It can be numbered to distinguish multiple zones of the same
 * type on a tile.
 */
public abstract class Zone extends SegmentPart{
    
    private Integer num;

    /**
     * Associates an identifier with this zone (for example for several
     * distinct cities on the same tile).
     *
     * @param num identifier of the zone on the tile
     */
    public void setNum(Integer num) {
        this.num = num;
    }

    /**
     * Builds a numbered zone.
     *
     * @param name   representation code of the zone
     * @param num    identifier of the zone on the tile
     */
    public Zone(String name, Integer num){
        super(name);
        this.num = num;
    }

    /**
     * Builds an unnumbered zone.
     *
     * @param name   representation code of the zone
     */
    public Zone(String name){
        super(name);
    }

    public String toString() {
        if (num != null) {
            return this.name + num.toString();
        }
        return this.name;
    }
}
