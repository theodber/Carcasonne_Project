package connection;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import carcassonne.game.board.position.Position;
import carcassonne.game.board.segment.Segment;
import carcassonne.game.board.segment.SegmentPart;
import carcassonne.game.board.segment.elemTile.Monastery;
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

/**
 * Utility class used to build Tile instances from a textual description.
 * The description encodes, for each edge, the zones and paths that compose
 * the tile, as well as the possible presence of a monastery.
 */
public class TileParser {

    /**
     * Parses a textual tile description and creates the corresponding Tile
     * located at the given position.
     *
     * The description is composed of four edges separated by '-', in the
     * order up-right-down-left. Each edge can be either a single zone
     * identifier or a pattern zone-path-zone. An optional ":A" suffix
     * indicates the presence of a monastery on the tile.
     *
     * @param description textual description of the tile
     * @param pos         board position where the tile is placed
     * @return the Tile built from the description
     * @throws IllegalArgumentException if the description does not match the
     *                                  expected format
     */
    public static Tile parseTile(String description, Position pos) {
        String[] parts = description.split(":");
        boolean hasMonastery = (parts.length > 1 && parts[1].equals("A"));
        
        String[] edgesStr = parts[0].split("-");
        if (edgesStr.length != 4) {
            throw new IllegalArgumentException("Description de tuile invalide : " + description);
        }

        Map<String, Zone> zoneCache = new HashMap<>();
        Map<String, Path> pathCache = new HashMap<>();

        Edge up = parseEdge(edgesStr[0], zoneCache, pathCache);
        Edge right = parseEdge(edgesStr[1], zoneCache, pathCache);
        Edge down = parseEdge(edgesStr[2], zoneCache, pathCache);
        Edge left = parseEdge(edgesStr[3], zoneCache, pathCache);

        Tile tile = new Tile(up, right, down, left, null);
        if (hasMonastery) {
            tile.setMonastery(new Monastery());
        }
        tile.setDescription(description); 
        return tile;
    }

    /**
     * Parses a textual description of a single edge.
     *
     * The edge can represent either a single zone or a combination
     * zone-path-zone, in which case a PathEdge is created.
     *
     * @param edgeStr   textual description of the edge
     * @param dir       direction of the edge on the tile
     * @param zoneCache cache of already created zones, keyed by identifier
     * @param pathCache cache of already created paths, keyed by identifier
     * @return the Edge corresponding to the description
     */
    public static Edge parseEdge(String edgeStr, Map<String, Zone> zoneCache, Map<String, Path> pathCache) {
        Pattern pathPattern = Pattern.compile("^([cfC][0-9]*)([rs][0-9]*)([cfC][0-9]*)$");
        Matcher m = pathPattern.matcher(edgeStr);
        
        if (m.matches()) {
            Zone z1 = getOrCreateZone(m.group(1), zoneCache);
            Path p = getOrCreatePath(m.group(2), pathCache);
            Zone z2 = getOrCreateZone(m.group(3), zoneCache);
            return new PathEdge(z1, p, z2);
        } else {
            Zone z = getOrCreateZone(edgeStr, zoneCache);
            return new SimpleEdge(z);
        }
    }

    /**
     * Returns the Zone associated with the given key, creating it if
     * necessary and storing it in the provided cache.
     *
     * The first character of the key determines the type of zone
     * (city with or without blazon, or field) and the optional
     * numeric suffix identifies different parts of a same logical
     * zone on the tile.
     *
     * @param key   textual identifier of the zone
     * @param cache cache that stores zones by their identifier
     * @return the Zone corresponding to the key
     * @throws IllegalArgumentException if the zone type is unknown
     */
    public static Zone getOrCreateZone(String key, Map<String, Zone> cache) {
        if (cache.containsKey(key)) return cache.get(key);
        
        char type = key.charAt(0);
        Integer num = key.length() > 1 ? Integer.parseInt(key.substring(1)) : null;

        Zone z;
        if (type == 'c') z = new City(new NonBlazon());
        else if (type == 'C') z = new City(new Blazon());
        else if (type == 'f') z = new Field();
        else throw new IllegalArgumentException("Type de zone inconnu : " + type);

        if (num != null) z.setNum(num);
        // Pre-assign a segment to avoid null segments during merges.
        if (z.getSegment() == null) {
            z.setSegment(new Segment());
        }
        cache.put(key, z);
        return z;
    }

    /**
     * Returns the Path associated with the given key, creating it if
     * necessary and storing it in the provided cache.
     *
     * The first character of the key determines the kind of path
     * (road or stream). The created path is oriented according to
     * the given direction and linked to a Segment if required.
     *
     * @param key   textual identifier of the path
     * @param dir   direction of the path on the tile edge
     * @param cache cache that stores paths by their identifier
     * @return the Path corresponding to the key
     * @throws IllegalArgumentException if the path type is unknown
     */
    public static Path getOrCreatePath(String key, Map<String, Path> cache) {
        if (cache.containsKey(key)) return cache.get(key);
        
        char type = key.charAt(0);
        Path p;
        if (type == 'r') p = new Road();
        else if (type == 's') p = new Stream();
        else throw new IllegalArgumentException("Type de voie inconnu : " + type);

        if (p instanceof SegmentPart) {
            SegmentPart part = (SegmentPart) p;
            if (part.getSegment() == null) {
                part.setSegment(new Segment());
            }
        }
        
        cache.put(key, p);
        return p;
    }
}
