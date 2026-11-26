package carcassonne.game.board;

/**
 * Exception thrown when a tile placement is invalid.
 */
public class CannotPlaceException extends Exception{

    public CannotPlaceException(){
        super();
    }

    public CannotPlaceException(String message){
        super(message);
    }
}
