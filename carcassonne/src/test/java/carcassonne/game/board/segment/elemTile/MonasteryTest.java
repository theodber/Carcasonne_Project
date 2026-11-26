package carcassonne.game.board.segment.elemTile;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import carcassonne.game.board.Board;
import carcassonne.game.board.CannotPlaceException;
import carcassonne.game.board.position.Position;
import carcassonne.game.board.segment.SegmentPart;
import carcassonne.game.board.segment.SegmentPartTest;
import carcassonne.game.board.segment.zone.Field;
import carcassonne.game.board.tile.Tile;
import carcassonne.game.board.tile.edge.SimpleEdge;

public class MonasteryTest extends SegmentPartTest{

    private Monastery monastery;

    @Override
    protected SegmentPart createSegmentPart() {
        return new Monastery();
    }

    @BeforeEach
    public void before() throws CannotPlaceException{
        super.before();
        monastery = (Monastery) part;
        pointsBeforeCompletion = 8;
        pointsAfterCompletion = 9;
        Position pos;
        Tile tile;
        // On place les tuiles champs autour de la tuile monastere, sauf une (le coin en haut à droite). 
        for (int x=-1;x<2;x++){
            for (int y=-1;y<2;y++){
                if ((x==0&&y==0) || (x==1&&y==1) ) continue;
                tile = new Tile(new SimpleEdge(new Field()),new SimpleEdge(new Field()),new SimpleEdge(new Field()),new SimpleEdge(new Field()));
                pos = new Position(x,y);
                tile.setPosition(pos);
                board.placeTile(tile, pos);
            }
        }
        Tile tileWithMonastery = new Tile(new SimpleEdge(new Field()),new SimpleEdge(new Field()),new SimpleEdge(new Field()),new SimpleEdge(new Field()), monastery);
        pos = new Position(0,0);
        tileWithMonastery.setPosition(pos);
        board.placeTile(tileWithMonastery, pos);
    }

    @Test
    public void testMonasteryAloneNotComplete() throws CannotPlaceException {
        Board emptyBoard = new Board();
        Monastery singleMonastery = new Monastery();
        Tile tileWithMonastery = new Tile(new SimpleEdge(new Field()), new SimpleEdge(new Field()),
                                          new SimpleEdge(new Field()), new SimpleEdge(new Field()), singleMonastery);
        Position pos = new Position(0, 0);
        tileWithMonastery.setPosition(pos);
        emptyBoard.placeTile(tileWithMonastery, pos);

        assertEquals(1, singleMonastery.getTotalPoints(emptyBoard));
        assertFalse(singleMonastery.isComplete(emptyBoard));
    }

    @Override
    public void completePart() throws CannotPlaceException {
        Tile topRightTile = new Tile(new SimpleEdge(new Field()),new SimpleEdge(new Field()),new SimpleEdge(new Field()),new SimpleEdge(new Field()));
        Position topRightPos = new Position(1,1);
        topRightTile.setPosition(topRightPos);
        board.placeTile(topRightTile, topRightPos);
    }



}
