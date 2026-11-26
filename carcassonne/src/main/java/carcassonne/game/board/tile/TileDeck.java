package carcassonne.game.board.tile;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Draw pile of tiles.
 */
public class TileDeck {

    private final List<Tile> tiles;

    public TileDeck(List<Tile> initialTiles) {
        this.tiles = new ArrayList<>(initialTiles);
    }

    /**
     * Returns the number of tiles in the deck.
     *
     * @return the number of tiles
     */
    public int size() {
        return this.tiles.size();
    }

    /**
     * Returns true if the deck is empty.
     *
     * @return true if the deck is empty
     */
    public boolean isEmpty() {
        return this.tiles.isEmpty();
    }

    
    /**
     * Adds a tile to the deck.
     *
     * @param tile the tile to add
     */
    public void addTile(Tile tile) {
        this.tiles.add(tile);
    }

    /**
     * Adds a list of tiles to the deck.
     *
     * @param newTiles the list of tiles to add
     */
    public void addTiles(List<Tile> newTiles) {
        this.tiles.addAll(newTiles);
    }

    /**
     * Picks a tile from the deck. The picked tile is removed from the deck.
     *
     * @return the picked tile
     * @throws NoSuchElementException if the deck is empty
     */
    public Tile pickTile() {
        if (this.tiles.isEmpty()) {
            throw new NoSuchElementException("No tiles left in the deck.");
        }
        return this.tiles.remove(0);
    }
}
