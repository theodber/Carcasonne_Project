package carcassonne.game.board.tile;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;


import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

import org.junit.jupiter.api.Test;

import carcassonne.game.board.tile.mock.MockEdgeTrue;

public class TileDeckTest {

	private Tile newTile() {
		return new Tile(new MockEdgeTrue(), new MockEdgeTrue(), new MockEdgeTrue(), new MockEdgeTrue());
	}

	@Test
	public void testSize() {
		List<Tile> initialTiles = new ArrayList<>();
		initialTiles.add(newTile());

		TileDeck deck = new TileDeck(initialTiles);
		initialTiles.add(newTile());

		assertEquals(1, deck.size());
	}

	@Test
	public void testIsNotEmpty() {
		TileDeck deck = new TileDeck(new ArrayList<>());

		deck.addTile(newTile());

		assertEquals(1, deck.size());
		assertFalse(deck.isEmpty());
	}

	@Test
	public void testAddMutiplesTile() {
		TileDeck deck = new TileDeck(new ArrayList<>());
		List<Tile> tilesToAdd = List.of(newTile(), newTile(), newTile());

		deck.addTiles(tilesToAdd);
		assertEquals(3, deck.size());
	}

	@Test
	public void testPickTileThrowsWhenDeckIsEmpty() {
		TileDeck deck = new TileDeck(new ArrayList<>());
		assertThrows(NoSuchElementException.class, deck::pickTile);
	}
}
