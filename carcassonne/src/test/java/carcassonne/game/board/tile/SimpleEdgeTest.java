package carcassonne.game.board.tile;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import carcassonne.game.board.segment.zone.City;
import carcassonne.game.board.segment.zone.Field;
import carcassonne.game.board.segment.zone.elemCity.NonBlazon;
import carcassonne.game.board.tile.edge.SimpleEdge;
import carcassonne.game.board.tile.mock.MockEdgeTrue;

public class SimpleEdgeTest {

	@Test
	public void testConnectableTrue() {
		SimpleEdge edge = new SimpleEdge(new Field());
		SimpleEdge other = new SimpleEdge(new Field());

		assertTrue(edge.connectable(other));
	}

	@Test
	public void testConnectableFalse() {
		SimpleEdge edge = new SimpleEdge(new Field());
		SimpleEdge other = new SimpleEdge(new City(new NonBlazon()));

		assertFalse(edge.connectable(other));
	}

	@Test
	public void testConnectableFalseForNonSimpleEdge() {
		SimpleEdge edge = new SimpleEdge(new Field());

		assertFalse(edge.connectable(new MockEdgeTrue()));
	}

	@Test
	public void testConnectableFalseWhenZoneIsNull() {
		SimpleEdge edge = new SimpleEdge(null);
		SimpleEdge other = new SimpleEdge(new Field());

		assertFalse(edge.connectable(other));
	}
}
