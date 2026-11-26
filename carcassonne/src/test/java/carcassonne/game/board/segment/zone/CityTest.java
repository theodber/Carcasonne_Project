package carcassonne.game.board.segment.zone;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import carcassonne.game.board.segment.SegmentPart;
import carcassonne.game.board.segment.SegmentPartTest;
import carcassonne.game.board.segment.zone.elemCity.*;
import carcassonne.game.board.tile.edge.SimpleEdge;
import carcassonne.game.board.tile.Tile;
import carcassonne.game.board.CannotPlaceException;
import carcassonne.game.board.position.Position;

public class CityTest extends SegmentPartTest{

    private City cityWithoutBlazon;
    private City cityWithBlazon;

    @Override
    protected SegmentPart createSegmentPart() {
        return new City(new NonBlazon());
    }

    @BeforeEach
    public void before() throws CannotPlaceException{
        super.before();
        ElementCity nonBlazon = new NonBlazon();
        ElementCity blazon = new Blazon();
        cityWithoutBlazon = (City) part;
        cityWithBlazon = new City(blazon);
        City city = new City(nonBlazon);
        pointsBeforeCompletion = 4;
        pointsAfterCompletion = 6;
        Field field1 = new Field();
        Field field2 = new Field();
        Field field3 = new Field();
        Position pos;
        Tile tile;
        tile = new Tile(new SimpleEdge(field1),new SimpleEdge(cityWithoutBlazon),new SimpleEdge(cityWithoutBlazon),new SimpleEdge(field1));
        pos = new Position(0,0);
        tile.setPosition(pos);
        board.placeTile(tile, pos);
        tile = new Tile(new SimpleEdge(field2),new SimpleEdge(field2),new SimpleEdge(cityWithBlazon),new SimpleEdge(cityWithBlazon));
        pos = new Position(1,0);
        tile.setPosition(pos);
        board.placeTile(tile, pos);
        tile = new Tile(new SimpleEdge(city), new SimpleEdge(city),new SimpleEdge(field3),new SimpleEdge(field3));
        pos = new Position(0,1);
        tile.setPosition(pos);
        board.placeTile(tile, pos);
    }  

    @Test
    public void testBlazon(){
        assertFalse(cityWithoutBlazon.getPoints()==cityWithBlazon.getPoints());
    }

    public void completePart() throws CannotPlaceException{
        City city = new City(new Blazon());
        Field field = new Field();
        Tile finalTile = new Tile(new SimpleEdge(city),new SimpleEdge(field),new SimpleEdge(field),new SimpleEdge(city));
        Position pos = new Position(1, 1);
        finalTile.setPosition(pos);
        board.placeTile(finalTile, pos);
    }
    
}
