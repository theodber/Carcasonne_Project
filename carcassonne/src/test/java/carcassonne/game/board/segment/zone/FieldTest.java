package carcassonne.game.board.segment.zone;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import carcassonne.game.board.CannotPlaceException;
import carcassonne.game.board.position.Position;
import carcassonne.game.board.segment.SegmentPartTest;
import carcassonne.game.board.segment.zone.elemCity.Blazon;
import carcassonne.game.board.segment.zone.elemCity.NonBlazon;
import carcassonne.game.board.tile.Tile;
import carcassonne.game.board.tile.edge.SimpleEdge;

public class FieldTest extends SegmentPartTest{

    private Field field1;

    @BeforeEach
    public void before() throws CannotPlaceException{
        super.before();
        field1 = (Field) part;
        pointsBeforeCompletion = 0;
        pointsAfterCompletion = 3;
        canBeComplete = false;
        City city = new City(new NonBlazon());
        Position pos;
        Tile tile;
        tile = new Tile(new SimpleEdge(field1),new SimpleEdge(field1),new SimpleEdge(field1),new SimpleEdge(field1));
        pos = new Position(0,-1);
        tile.setPosition(pos);
        board.placeTile(tile, pos);

        tile = new Tile(new SimpleEdge(new Field()),new SimpleEdge(new Field()),new SimpleEdge(new Field()),new SimpleEdge(new Field()));
        pos = new Position(1,-1);
        tile.setPosition(pos);
        board.placeTile(tile, pos);

        tile = new Tile(new SimpleEdge(new Field()), new SimpleEdge(city),new SimpleEdge(new Field()),new SimpleEdge(new Field()));
        pos = new Position(0,0);
        tile.setPosition(pos);
        board.placeTile(tile, pos);

        tile = new Tile(new SimpleEdge(new Field()), new SimpleEdge(new Field()),new SimpleEdge(new Field()),new SimpleEdge(new Field()));
        pos = new Position(0,1);
        tile.setPosition(pos);
        board.placeTile(tile, pos);

        tile = new Tile(new SimpleEdge(new Field()), new SimpleEdge(new Field()),new SimpleEdge(new Field()),new SimpleEdge(new Field()));
        pos = new Position(1,1);
        tile.setPosition(pos);
        board.placeTile(tile, pos);
    }

    protected Field createSegmentPart() {
        return new Field();
    }

    // used to complete the adjacent city, to make the field have 3 points
    public void completePart() throws CannotPlaceException{
        City city = new City(new Blazon());
        Field field = new Field();
        Tile finalTile = new Tile(new SimpleEdge(field),new SimpleEdge(field),new SimpleEdge(field),new SimpleEdge(city));
        Position pos = new Position(1, 0);
        finalTile.setPosition(pos);
        board.placeTile(finalTile, pos);
    }
    
}
