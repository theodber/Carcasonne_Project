package carcassonne.game.board.segment.elemTile;

import carcassonne.game.board.segment.SegmentPart;

/**
 * Specific element contained in the center of a tile (e.g. monastery).
 */
public abstract class ElementTile extends SegmentPart{
    
    /**
     * Creates an element tile.
     *
     * @param name the name of the element tile
     */
    public ElementTile(String name){
        super(name);
    }
}
