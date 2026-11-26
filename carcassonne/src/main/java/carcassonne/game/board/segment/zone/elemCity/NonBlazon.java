package carcassonne.game.board.segment.zone.elemCity;

/**
 * City element without blazon bonus.
 */
public class NonBlazon extends ElementCity{

    /**
     * Creates a non-blazon city element with neutral bonus.
     */
    public NonBlazon(){
        this.representation = "c";
        this.bonus = 0;
    }

}
