package carcassonne.game.board.segment.zone.elemCity;

/**
 * City element with blazon bonus.
 */
public class Blazon extends ElementCity{

    /**
     * Creates a blazon city element with representation and score bonus.
     */
    public Blazon() {
        this.representation = "C";
        this.bonus = 1;
    }
}
