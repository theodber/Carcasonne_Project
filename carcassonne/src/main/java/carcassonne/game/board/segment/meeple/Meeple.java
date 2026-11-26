package carcassonne.game.board.segment.meeple;

import carcassonne.game.board.segment.SegmentPart;
import carcassonne.game.player.Player;

/**
 * Meeple placed by a player on a segment part.
 */
public class Meeple {

    private Player owner;
    private SegmentPart place;
    
    /**
     * Creates a meeple assigned to an owner and a placement.
     *
     * @param owner player owning this meeple
     * @param place segment part where the meeple is placed
     */
    public Meeple(Player owner, SegmentPart place){
        this.owner = owner;
        this.place = place;
    }

    public Player getOwner() {
        return owner;
    }

    public SegmentPart getPlace() {
        return place;
    }

}
