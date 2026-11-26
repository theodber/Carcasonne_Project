package connection;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import carcassonne.game.board.position.Position;
import carcassonne.game.board.segment.path.Path;
import carcassonne.game.board.segment.path.Road;
import carcassonne.game.board.segment.path.Stream;
import carcassonne.game.board.segment.zone.City;
import carcassonne.game.board.segment.zone.Field;
import carcassonne.game.board.segment.zone.Zone;
import carcassonne.game.board.segment.zone.elemCity.Blazon;
import carcassonne.game.board.segment.zone.elemCity.NonBlazon;
import carcassonne.game.board.tile.Tile;
import carcassonne.game.board.tile.edge.Edge;
import carcassonne.game.board.tile.edge.PathEdge;
import carcassonne.game.board.tile.edge.SimpleEdge;
public class TileParserTest {

    private Map<String, Path> pathCache;
    private Map<String, Zone> zoneCache;
    
    @BeforeEach
    public void before() {
        pathCache = new HashMap<>();
        zoneCache = new HashMap<>();
    }

    @Test 
    public void testGetOrCreatePathRoad() {
        Path p = TileParser.getOrCreatePath("r", pathCache);
        assertTrue(p instanceof Road);
        assertEquals(1,pathCache.size());
    }

    @Test 
    public void testGetOrCreatePathStream() {
        Path p = TileParser.getOrCreatePath("s", pathCache);
        assertTrue(p instanceof Stream);
        assertEquals(1,pathCache.size());
    }

    @Test 
    public void testGetOrCreatePathUnknown() {
        assertThrows(IllegalArgumentException.class, () -> {
            TileParser.getOrCreatePath("a", pathCache);
        });
        assertEquals(0,pathCache.size());
    }

    @Test 
    public void testGetOrCreatePathReturnSameIfSameSymbol() {
        Path p1 = TileParser.getOrCreatePath("s", pathCache);
        Path p2 = TileParser.getOrCreatePath("s", pathCache);
        assertSame(p1,p2);
        assertEquals(1,pathCache.size());
    }

    @Test 
    public void testGetOrCreateZoneCity() {
        Zone z = TileParser.getOrCreateZone("c", zoneCache);
        assertTrue(z instanceof City);
        assertTrue(((City) z).getElement() instanceof NonBlazon);
        assertEquals(1,zoneCache.size());
    }

    @Test 
    public void testGetOrCreateZoneCityWithBlazon() {
        Zone z = TileParser.getOrCreateZone("C", zoneCache);
        assertTrue(z instanceof City);
        assertTrue(((City) z).getElement() instanceof Blazon);
        assertEquals(1,zoneCache.size());
    }

    @Test 
    public void testGetOrCreateZoneField() {
        Zone z = TileParser.getOrCreateZone("f", zoneCache);
        assertTrue(z instanceof Field);
        assertEquals(1,zoneCache.size());
    }

    @Test 
    public void testGetOrCreateZoneUnknown() {
        assertThrows(IllegalArgumentException.class, () -> {
            TileParser.getOrCreateZone("a", zoneCache);
        });
        assertEquals(0,zoneCache.size());
    }

    @Test 
    public void testGetOrCreateZoneReturnSameIfSameSymbol() {
        Zone z1 = TileParser.getOrCreateZone("c", zoneCache);
        Zone z2 = TileParser.getOrCreateZone("c", zoneCache);
        assertSame(z1,z2);
        assertEquals(1,zoneCache.size());
    }

    @Test 
    public void testGetOrCreateZoneDifferentNumber() {
        Zone z1 = TileParser.getOrCreateZone("c0", zoneCache);
        Zone z2 = TileParser.getOrCreateZone("c1", zoneCache);
        assertFalse(z1.equals(z2));
        assertEquals(2,zoneCache.size());
    }

    @Test 
    public void testParseSimpleEdge() {
        Edge e= TileParser.parseEdge("c", zoneCache, pathCache);
        assertTrue(e instanceof SimpleEdge);
        assertEquals(1, zoneCache.size());
        assertEquals(0, pathCache.size());
    }

    @Test 
    public void testParsePathEdge() {
        Edge e= TileParser.parseEdge("f0rf", zoneCache, pathCache);
        assertTrue(e instanceof PathEdge);
        assertEquals(2, zoneCache.size());
        assertEquals(1, pathCache.size());
    }

    @Test
    public void testParseTile() {
        Tile tile = TileParser.parseTile("f-f-f-f", new Position(0, 0));
        assertEquals("f-f-f-f", tile.getDescription());
        Zone f1 = ((SimpleEdge)tile.getUp()).getZone();
        Zone f2 = ((SimpleEdge)tile.getRight()).getZone();
        Zone f3 = ((SimpleEdge)tile.getDown()).getZone();
        Zone f4 = ((SimpleEdge)tile.getLeft()).getZone();
        assertTrue(f1 == f2 && f3 == f4 && f1 == f3);
    }

    @Test
    public void testParseTileMonastery() {
        Tile tile = TileParser.parseTile("f-f-f-f:A", new Position(0, 0));
        assertNotNull(tile.getMonastery());
    }

    @Test
    public void testParseDifferentFieldTile() {
        Tile tile = TileParser.parseTile("f-c0-f-c1", new Position(0, 0));
        Zone f1 = ((SimpleEdge)tile.getUp()).getZone();
        Zone c0 = ((SimpleEdge)tile.getRight()).getZone();
        Zone f2 = ((SimpleEdge)tile.getDown()).getZone();
        Zone c1 = ((SimpleEdge)tile.getLeft()).getZone();
        assertTrue(f1 == f2);
        assertFalse(c0 == c1);
    }

}