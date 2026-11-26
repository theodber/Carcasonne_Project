package carcassonne.game;

import carcassonne.game.board.Board;
import carcassonne.game.board.CannotPlaceException;
import carcassonne.game.board.position.Position;
import carcassonne.game.board.segment.Segment;
import carcassonne.game.board.segment.SegmentPart;
import carcassonne.game.board.segment.meeple.Meeple;
import carcassonne.game.board.segment.path.Road;
import carcassonne.game.board.segment.zone.City;
import carcassonne.game.board.segment.zone.Field;
import carcassonne.game.board.tile.Tile;
import carcassonne.game.board.tile.TileDeck;
import carcassonne.game.board.tile.edge.Edge;
import carcassonne.game.board.tile.edge.PathEdge;
import carcassonne.game.board.tile.edge.SimpleEdge;
import carcassonne.game.player.Player;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;

/**
 * Represents a game of Carcassonne.
 * This class maintains the global state of the game:
 * the list of players, the current player, the board, and
 * the round number. It does not yet contain the detailed
 * rules logic (tile drawing, placement, scoring), but serves
 * as an entry point for evolving the game mechanics.
 */
public class Game {

    private List<Player> players; 
    private Player currentPlayer; 
    private Board board;
    private TileDeck tileDeck;
    private Tile offeredTile;
    private boolean endGameScored;
    private boolean noPlayableTileLeft;
    private int roundNumber; 

    /**
     * Creates a new game with a list of players and a board
     * with given dimensions.
     *
     * @param tiles list of tiles in the game 
     * @param players list of players participating in the game
     */
    public Game(List<Player> players, List<Tile> tiles) {
        this.board = new Board();
        this.players = players;
        this.currentPlayer = this.players.get((int) Math.floor(Math.random() * this.players.size()));
        this.tileDeck = new TileDeck(tiles);
        this.offeredTile = null;
        this.endGameScored = false;
        this.noPlayableTileLeft = false;
        this.roundNumber = 0 ;
    }

    public List<Player> getPlayers() {
        return players;
    }

    public Player getCurrentPlayer() {
        return currentPlayer;
    }

    /**
     * Adds a new player to the game.
     * <p>
     * No checks are performed on the maximum number of players
     * or duplicates: this responsibility is left to the
     * calling code.
     *
     * @param player player to add
     */
    public void addPlayer(Player player){
        this.players.add(player);
    }

    public Board getBoard() {
        return board;
    }

    public TileDeck getTileDeck() {
        return tileDeck;
    }

    public int getRemainingTiles() {
        return this.tileDeck.size();
    }

    public Tile getOfferedTile() {
        return offeredTile;
    }

    public int getRoundNumber() {
        return roundNumber;
    }

    /**
     * Returns true if the end game has been scored.
     *
     * @return true if the end game has been scored
     */
    public boolean isEndGameScored() {
        return endGameScored;
    }

    /**
     * Advances to the next round by incrementing the round counter.
     */
    public void nextRound() {
        this.roundNumber += 1;
    }

    /**
     * Draws and exposes the next tile to play.
     * If a tile is already offered, returns it.
     * Unplaceable tiles are discarded until a playable one is found.
     *
     * @return current offered tile
     * @throws NoSuchElementException when no playable tile can be offered
     */
    public Tile offerNextTile() {
        if (this.offeredTile != null) {
            return this.offeredTile;
        }
        while (!this.tileDeck.isEmpty()) {
            Tile candidate = this.tileDeck.pickTile();
            boolean playable = this.board.getTotalTiles() == 0 || this.board.isPlacable(candidate);
            if (playable) {
                this.offeredTile = candidate;
                this.noPlayableTileLeft = false;
                return this.offeredTile;
            }
        }
        this.noPlayableTileLeft = true;
        throw new NoSuchElementException("No playable tile can be offered.");
    }

    /**
     * Returns true when no tile remains in deck and no tile is currently offered.
     *
     * @return true if the game is over
     */
    public boolean isGameOver() {
        return this.noPlayableTileLeft || (this.tileDeck.isEmpty() && this.offeredTile == null);
    }

    /**
     * Advances the current player to the next one in turn order.
     */
    private void nextPlayer() {
        int currentIndex = this.players.indexOf(this.currentPlayer);
        int nextIndex = (currentIndex + 1) % this.players.size();
        this.currentPlayer = this.players.get(nextIndex);
    }

    /**
     * Scores completed segments for every player and returns meeples from those segments
     */
    private void scoreCompletedSegments() {
        for (Player player : this.players) {
            List<Segment> completedSegments = new ArrayList<>();
            for (Segment segment : player.getSegments()) {
                if (segment.isComplete(this.board)) {
                    player.addScore(segment.getPoints(this.board));
                    segment.returnMeeples();
                    completedSegments.add(segment);
                }
            }
            player.getSegments().removeAll(completedSegments);
        }
    }

    /**
     * Scores all remaining meeple segments at end of game 
     */
    public void scoreEndGame() {
        if (this.endGameScored) {
            return;
        }
        if (!this.isGameOver()) {
            throw new IllegalStateException("Cannot score end game before game is over.");
        }
        Set<Segment> scoredSegments = new HashSet<>();
        for (Player player : this.players) {
            List<Segment> remainingSegments = new ArrayList<>(player.getSegments());
            for (Segment segment : remainingSegments) {
                if (segment.size() == 0 || scoredSegments.contains(segment)) {
                    continue;
                }
                SegmentPart part = segment.getPartAtIndex(0);
                int points = part.getTotalPoints(this.board);
                if (!(part instanceof Field) && segment.isComplete(this.board)) {
                    points = 0;
                }
                player.addScore(points);
                segment.returnMeeples();
                scoredSegments.add(segment);
            }
            player.getSegments().clear();
        }
        this.endGameScored = true;
    }

    /**
     * Plays one round
     *
     * @param tile          tile to place
     * @param position      target board position
     * @param meepleSegment segment where to place the meeple (optional)
     * @param partIndex     index of the segment part for meeple placement (optional)
     * @throws CannotPlaceException when tile placement is illegal
     */
    public void playOneRound(Tile tile, Position position, Segment meepleSegment, Integer partIndex) throws CannotPlaceException {
        if ((meepleSegment == null) != (partIndex == null)) {
            throw new IllegalArgumentException("meepleSegment and partIndex must be both provided or both null.");
        }
        this.board.placeTile(tile, position);
        if (meepleSegment != null) {
            if (!meepleSegment.getParts().containsValue(position)) {
                throw new IllegalArgumentException("Meeple segment must belong to the tile placed this turn.");
            }
            this.placeMeeple(meepleSegment, partIndex);
        }
        this.scoreCompletedSegments();
        this.nextRound();
        this.nextPlayer();
    }

    /**
     * Plays one round using the currently offered tile.
     * If no tile is currently offered, one is drawn first.
     *
     * @param position      target board position
     * @param meepleSegment segment where to place the meeple (optional)
     * @param partIndex     index of the segment part for meeple placement (optional)
     * @throws CannotPlaceException when tile placement is illegal
     */
    public void playOfferedTile(Position position, Segment meepleSegment, Integer partIndex) throws CannotPlaceException {
        Tile tileToPlay = this.offerNextTile();
        this.playOneRound(tileToPlay, position, meepleSegment, partIndex);
        this.offeredTile = null;
    }

    /**
     * Places the offered tile at the given position without scoring or advancing
     * the turn. Intended for interactive flows where the meeple choice happens
     * after placement.
     *
     * @param position target board position
     * @return the placed tile
     * @throws CannotPlaceException when tile placement is illegal
     */
    public Tile placeOfferedTileAt(Position position) throws CannotPlaceException {
        Tile tileToPlay = this.offerNextTile();
        this.board.placeTile(tileToPlay, position);
        return tileToPlay;
    }
    /**
     * Finishes the current turn: scores completed segments and advances to the
     * next player.
     */
    public void finishTurn() {
        this.scoreCompletedSegments();
        this.nextRound();
        this.nextPlayer();
        this.offeredTile = null; // La tuile est consommée seulement ici
    }

    /**
     * Plays one round using the offered tile and auto-places a meeple with
     * priority: monastery, city, road, field.
     *
     * @param position target board position
     * @throws CannotPlaceException when tile placement is illegal
     */
    public void playOfferedTileAutoMeeple(Position position) throws CannotPlaceException {
        Tile tileToPlay = this.offerNextTile();
        this.board.placeTile(tileToPlay, position);

        if (this.currentPlayer.getMeeplesRemaining() > 0) {
            Segment segment = chooseMonasterySegment(tileToPlay);
            if (segment == null) segment = chooseCitySegment(tileToPlay);
            if (segment == null) segment = chooseRoadSegment(tileToPlay);
            if (segment == null) segment = chooseFieldSegment(tileToPlay);
            if (segment != null && !segment.hasMeeples()) {
                this.placeMeeple(segment, 0);
            }
        }

        this.scoreCompletedSegments();
        this.nextRound();
        this.nextPlayer();
        this.offeredTile = null;
    }

    /**
     * Places a meeple from the current player on the selected segment part.
     *
     * @param segment   target segment on the placed tile
     * @param partIndex index of the targeted segment part
     */
    public void placeMeeple(Segment segment, int partIndex) {
        if (segment == null) {
            throw new IllegalArgumentException("Segment cannot be null.");
        }
        if (this.currentPlayer.getMeeplesRemaining() <= 0) {
            throw new IllegalStateException("Current player has no meeple remaining.");
        }
        Meeple meeple = new Meeple(this.currentPlayer, segment.getPartAtIndex(partIndex));
        segment.placeMeeple(meeple, partIndex);
        this.currentPlayer.decrementMeeplesRemaining();
        if (!this.currentPlayer.getSegments().contains(segment)) {
            this.currentPlayer.getSegments().add(segment);
        }
    }

    /**
     * Chooses a monastery segment from the given tile.
     *
     * @param tile the tile to inspect
     * @return the monastery segment or null if not found
     */
    private Segment chooseMonasterySegment(Tile tile) {
        if (tile.getMonastery() == null) return null;
        return tile.getMonastery().getSegment();
    }

    /**
     * Chooses a city segment from the given tile.
     *
     * @param tile the tile to inspect
     * @return the city segment or null if not found
     */
    private Segment chooseCitySegment(Tile tile) {
        return findSegmentByType(tile, City.class);
    }

    /**
     * Chooses a road segment from the given tile.
     *
     * @param tile the tile to inspect
     * @return the road segment or null if not found
     */
    private Segment chooseRoadSegment(Tile tile) {
        return findSegmentByType(tile, Road.class);
    }

    /**
     * Chooses a field segment from the given tile.
     *
     * @param tile the tile to inspect
     * @return the field segment or null if not found
     */
    private Segment chooseFieldSegment(Tile tile) {
        return findSegmentByType(tile, Field.class);
    }

    /**
     * Finds a segment of the specified type on the given tile.
     *
     * @param tile the tile to inspect
     * @param type the type of segment to find
     * @return the segment or null if not found
     */
    private Segment findSegmentByType(Tile tile, Class<?> type) {
        Segment s;
        if ((s = segmentFromEdge(tile.getUp(), type)) != null) return s;
        if ((s = segmentFromEdge(tile.getRight(), type)) != null) return s;
        if ((s = segmentFromEdge(tile.getDown(), type)) != null) return s;
        if ((s = segmentFromEdge(tile.getLeft(), type)) != null) return s;
        return null;
    }

    /**
     * Retrieves a segment from an edge based on its type.
     *
     * @param edge the edge to inspect
     * @param type the type of segment to find
     * @return the segment or null if not found
     */
    private Segment segmentFromEdge(Edge edge, Class<?> type) {
        if (edge instanceof SimpleEdge) {
            SegmentPart part = ((SimpleEdge) edge).getZone();
            if (type.isInstance(part)) return part.getSegment();
            return null;
        }
        if (edge instanceof PathEdge) {
            PathEdge pe = (PathEdge) edge;
            SegmentPart z1 = pe.getZone1();
            SegmentPart z2 = pe.getZone2();
            if (type.isInstance(z1)) return z1.getSegment();
            if (type.isInstance(z2)) return z2.getSegment();
            if (pe.getPath() instanceof SegmentPart && type.isInstance(pe.getPath())) {
                return ((SegmentPart) pe.getPath()).getSegment();
            }
            return null;
        }
        return null;
    }

    /**
     * Prints final results for all players.
     */
    public void printFinalResults() {
        for (Player player : this.players) {
            System.out.println(player.getName() + " - score: " + player.getScore());
        }
    }
}
