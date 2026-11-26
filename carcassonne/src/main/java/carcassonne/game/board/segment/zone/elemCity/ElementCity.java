package carcassonne.game.board.segment.zone.elemCity;

/**
 * Element that makes up a city (with or without blazon).
 * The element defines a representation symbol and a bonus
 * applied to the associated city's points.
 */
public abstract class ElementCity {

    protected String representation;
    protected int bonus;

    public ElementCity(){}

    public String getRepresentation(){
        return this.representation;
    }

    public int getBonus() {
        return bonus;
    }

}
