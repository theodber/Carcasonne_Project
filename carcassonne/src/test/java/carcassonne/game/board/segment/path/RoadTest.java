package carcassonne.game.board.segment.path;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import carcassonne.game.board.CannotPlaceException;
import carcassonne.game.board.position.Position;
import carcassonne.game.board.segment.SegmentPart;
import carcassonne.game.board.segment.SegmentPartTest;
import carcassonne.game.board.segment.elemTile.Monastery;
import carcassonne.game.board.segment.zone.City;
import carcassonne.game.board.segment.zone.Field;
import carcassonne.game.board.segment.zone.elemCity.NonBlazon;
import carcassonne.game.board.tile.Tile;
import carcassonne.game.board.tile.edge.PathEdge;
import carcassonne.game.board.tile.edge.SimpleEdge;


public class RoadTest extends SegmentPartTest {

    Road road;

    @Override
    protected SegmentPart createSegmentPart() {
        return new Road();
    }

    @BeforeEach
    public void before() throws CannotPlaceException{
        super.before();
        road = (Road) part;
        City city = new City(new NonBlazon());
        Position pos;
        Tile tile;
        tile = new Tile(new SimpleEdge(new Field()),new PathEdge(new Field(), road, new Field()),new SimpleEdge(new Field()),new SimpleEdge(city));
        pos = new Position(0,0);
        tile.setPosition(pos);
        board.placeTile(tile, pos);
        pointsBeforeCompletion = 1;
        pointsAfterCompletion = 2;
    }
    
    @Override
    public void completePart() throws CannotPlaceException {
        Monastery monastery = new Monastery();
        Field field = new Field();
        Tile finalTile = new Tile(new SimpleEdge(field),new SimpleEdge(field), new SimpleEdge(field), new PathEdge(field, new Road(), field), monastery);
        Position pos = new Position(1, 0);
        finalTile.setPosition(pos);
        board.placeTile(finalTile, pos);
    }

}
