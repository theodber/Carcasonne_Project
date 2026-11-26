package carcassonne.game.board;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import carcassonne.game.board.position.Position;
import carcassonne.game.board.segment.path.Road;
import carcassonne.game.board.segment.path.Stream;
import carcassonne.game.board.segment.zone.City;
import carcassonne.game.board.segment.zone.Field;
import carcassonne.game.board.segment.zone.elemCity.ElementCity;
import carcassonne.game.board.segment.zone.elemCity.NonBlazon;
import carcassonne.game.board.tile.Tile;
import carcassonne.game.board.tile.edge.SimpleEdge;
import carcassonne.game.board.tile.edge.PathEdge;
import carcassonne.game.board.tile.mock.MockEdgeTrue;

public class BoardTest {
    
    private Board board;
    private Tile tile;
    private Tile otherTile;
    private Position position;
    private Position neigPosRight;
    private Position neigPosTopRight;

    @BeforeEach
    public void setUp(){
        board = new Board();
        position = new Position(0, 0);
        tile = new Tile(new MockEdgeTrue(), new MockEdgeTrue(), new MockEdgeTrue(), new MockEdgeTrue());
        otherTile = new Tile(new MockEdgeTrue(), new MockEdgeTrue(), new MockEdgeTrue(), new MockEdgeTrue());
        neigPosRight = new Position(1, 0);
        neigPosTopRight = new Position(1, 1);
    }
    
    @Test 
    public void testGetTotalTilesEmpty() {
        assertEquals(0, board.getTotalTiles());
    }

    @Test
    public void testCanPlaceFirstTile() {
        assertTrue(board.canPlace(tile, position));
    }

    @Test
    public void testCanPlace() throws CannotPlaceException{
        board.placeTile(tile,position);
        Position neigPos = new Position(1, 0);
        Tile neigTile = new Tile(new MockEdgeTrue(), new MockEdgeTrue(), new MockEdgeTrue(), new MockEdgeTrue());
        assertTrue(board.canPlace(neigTile, neigPos));
        neigPos = new Position(0, 1);
        neigTile = new Tile(new MockEdgeTrue(), new MockEdgeTrue(), new MockEdgeTrue(), new MockEdgeTrue());
        assertTrue(board.canPlace(neigTile, neigPos));
        neigPos = new Position(-1, 0);
        neigTile = new Tile(new MockEdgeTrue(), new MockEdgeTrue(), new MockEdgeTrue(), new MockEdgeTrue());
        assertTrue(board.canPlace(neigTile, neigPos));
        neigPos = new Position(0, -1);
        neigTile = new Tile(new MockEdgeTrue(), new MockEdgeTrue(), new MockEdgeTrue(), new MockEdgeTrue());
        assertTrue(board.canPlace(neigTile, neigPos));
    }

    @Test 
    public void testRetrieveAllNeighborsNoTile(){
        assertEquals(0,board.retrieveAllNeighbors(position).size());
    }

    @Test 
    public void testRetrieveAllNeighbors() throws CannotPlaceException{
        board.placeTile(tile,position);
        assertEquals(0,board.retrieveAllNeighbors(position).size());
        Tile tile2 = new Tile(new MockEdgeTrue(), new MockEdgeTrue(), new MockEdgeTrue(), new MockEdgeTrue());
        board.placeTile(tile2,neigPosRight);
        assertEquals(1,board.retrieveAllNeighbors(position).size());
    }

    @Test 
    public void testCanPlaceFields() throws CannotPlaceException{
        Field f1 = new Field();
        Field f2 = new Field();
        Tile tile1 = new Tile(new SimpleEdge(f1),new SimpleEdge(f1),new SimpleEdge(f1), new SimpleEdge(f1));
        Tile tile2 = new Tile(new SimpleEdge(f2),new SimpleEdge(f2),new SimpleEdge(f2), new SimpleEdge(f2));
        board.placeTile(tile1,position);
        assertTrue(board.canPlace(tile2, neigPosRight));
    }

    @Test 
    public void testGetFreeAdjacentPosition() throws CannotPlaceException{
        board.placeTile(tile,position);
        assertEquals(4,board.getFreeAdjacentPosition().size());
    }

    @Test 
    public void testGetAllPlacablePosition() throws CannotPlaceException{
        ElementCity elemCity = new NonBlazon();
        City c1 = new City(elemCity);
        City c2 = new City(elemCity);
        Field f1 = new Field();
        Field f2 = new Field();
        Tile tile1 = new Tile(new SimpleEdge(f1),new SimpleEdge(c1),new SimpleEdge(f1), new SimpleEdge(f1));
        Tile tile2 = new Tile(new SimpleEdge(f2),new SimpleEdge(f2),new SimpleEdge(f2), new SimpleEdge(c2));
        board.placeTile(tile1,position);
        assertEquals(4, board.getAllPlacablePosition(tile2).size());
    }

    @Test 
    public void testIsPlacable() throws CannotPlaceException{
        ElementCity elemCity = new NonBlazon();
        City c1 = new City(elemCity);
        City c2 = new City(elemCity);
        Field f1 = new Field();
        Field f2 = new Field();
        Tile tile1 = new Tile(new SimpleEdge(f1),new SimpleEdge(c1),new SimpleEdge(f1), new SimpleEdge(f1));
        Tile tile2 = new Tile(new SimpleEdge(f2),new SimpleEdge(f2),new SimpleEdge(c2), new SimpleEdge(f2));
        board.placeTile(tile1,position);
        assertFalse(board.canPlace(tile2, neigPosRight));
        assertTrue(board.isPlacable(tile2)); 
    }

    @Test 
    public void testCanPlaceCity() throws CannotPlaceException{
        ElementCity elemCity = new NonBlazon();
        City c1 = new City(elemCity);
        City c2 = new City(elemCity);
        Field f1 = new Field();
        Field f2 = new Field();
        Tile tile1 = new Tile(new SimpleEdge(f1),new SimpleEdge(c1),new SimpleEdge(f1), new SimpleEdge(f1));
        Tile tile2 = new Tile(new SimpleEdge(f2),new SimpleEdge(f2), new SimpleEdge(f2), new SimpleEdge(c2));
        board.placeTile(tile1,position);
        assertTrue(board.canPlace(tile2, neigPosRight));
    }

    @Test
    public void testCanPlaceRoadAdjacentToRoad() throws CannotPlaceException {
        Field field = new Field();
        Road road = new Road();

        Tile tile1 = new Tile(new SimpleEdge(field), new PathEdge(field, road, field),
                              new SimpleEdge(field), new SimpleEdge(field));
        Tile tile2 = new Tile(new SimpleEdge(field), new SimpleEdge(field),
                              new SimpleEdge(field), new PathEdge(field, road, field));

        board.placeTile(tile1, position);
        assertTrue(board.canPlace(tile2, neigPosRight));
    }

    @Test
    public void testCanPlaceStreamNextToStream() throws CannotPlaceException {
        Field field = new Field();
        Stream stream = new Stream();

        Tile tile1 = new Tile(new SimpleEdge(field), new PathEdge(field, stream, field),
                              new SimpleEdge(field), new SimpleEdge(field));
        Tile tile2 = new Tile(new SimpleEdge(field), new SimpleEdge(field),
                              new SimpleEdge(field), new PathEdge(field, stream, field));

        board.placeTile(tile1, position);
        assertTrue(board.canPlace(tile2, neigPosRight));
    }

    @Test
    public void testCannotPlaceOnOccupiedPosition() throws CannotPlaceException {
        board.placeTile(tile,position);
        assertFalse(board.canPlace(tile, position));
    }

    @Test
    public void testCannotPlaceWithoutNeighbors() throws CannotPlaceException {
        board.placeTile(tile,position);
        assertFalse(board.canPlace(otherTile, new Position(1, 1)));
    }

    @Test
    public void testPlaceTileSuccess() throws CannotPlaceException {
        board.placeTile(tile,position);
        assertEquals(1, board.getTotalTiles());
    }
    
    @Test
    public void testRetrieveDirectNeighborsEmpty() {
        assertEquals(0, board.retrieveDirectNeighbors(position).size());
    }

    @Test
    public void testRetrieveDirectNeighbors() throws CannotPlaceException {  
        board.placeTile(tile,position);
        assertEquals(0, board.retrieveDirectNeighbors(neigPosTopRight).size());
        assertEquals(1, board.retrieveDirectNeighbors(neigPosRight).size());
    }

    @Test
    public void testRetrieveDirectNeighborsTwoNeighbors() throws CannotPlaceException { 
        Tile currTile;
        Position pos;
        board.placeTile(new Tile(new MockEdgeTrue(), new MockEdgeTrue(), new MockEdgeTrue(), new MockEdgeTrue()), new Position(0,0));
        currTile = new Tile(new MockEdgeTrue(), new MockEdgeTrue(), new MockEdgeTrue(), new MockEdgeTrue());
        pos = new Position(0, 1);
        board.placeTile(currTile, pos);

        currTile = new Tile(new MockEdgeTrue(), new MockEdgeTrue(), new MockEdgeTrue(), new MockEdgeTrue());
        pos = new Position(1, 0);
        board.placeTile(currTile, pos);

        assertEquals(2, board.retrieveDirectNeighbors(new Position(0, 0 )).size());
    }
    

    @Test
    public void testPlaceTileOnOccupiedPositionThrowsException() throws CannotPlaceException {
        board.placeTile(tile,position);       
        assertThrows(CannotPlaceException.class, () -> {
            board.placeTile(otherTile,position);
        });
    }

    @Test
    public void testPlaceTileWithoutNeighborsThrowsException() throws CannotPlaceException {
        board.placeTile(tile, new Position(0, 0));
        assertThrows(CannotPlaceException.class, () -> {
            board.placeTile(new Tile(new MockEdgeTrue(), new MockEdgeTrue(), new MockEdgeTrue(), new MockEdgeTrue()), new Position(5, 5));
        });
    }

    @Test
    public void testRetrieveAllNeighborsEmpty() throws CannotPlaceException {
        assertEquals(0, board.retrieveAllNeighbors(position).size());
        board.placeTile(tile,position);
        assertEquals(0, board.retrieveAllNeighbors(new Position(24,24)).size ());
    }

    @Test
    public void testClearBoard() throws CannotPlaceException {
        board.placeTile(tile,position);
        assertEquals(1, board.getTotalTiles());
        board.clearBoard();
        assertEquals(0, board.getTotalTiles());
    }

    @Test
    public void testConnectionToOtherTileNoNeighbors() {
        // Aucun voisin autour de la position : la connexion doit être considérée comme valide
        assertTrue(board.connectionToOtherTile(tile, position));
    }

    @Test
    public void testCannotPlaceWithIncompatibleSimpleEdgeNeighbor() throws CannotPlaceException {
        Field field = new Field();
        Tile center = new Tile(new SimpleEdge(field), new SimpleEdge(field),
                               new SimpleEdge(field), new SimpleEdge(field));
        board.placeTile(center, position);

        City city = new City(new NonBlazon());
        Tile right = new Tile(new SimpleEdge(field), new SimpleEdge(field),
                              new SimpleEdge(field), new SimpleEdge(city));

        assertFalse(board.canPlace(right, neigPosRight));
    }

    @Test
    public void testCannotPlaceWithIncompatiblePathEdgeNeighbor() throws CannotPlaceException {
        Field field = new Field();
        Road road = new Road();
        Tile center = new Tile(new SimpleEdge(field), new PathEdge(field, road, field),
                               new SimpleEdge(field), new SimpleEdge(field));
        board.placeTile(center, position);

        Stream stream = new Stream();
        Tile right = new Tile(new SimpleEdge(field), new SimpleEdge(field),
                              new SimpleEdge(field), new PathEdge(field, stream, field));

        assertFalse(board.canPlace(right, neigPosRight));
    }


}