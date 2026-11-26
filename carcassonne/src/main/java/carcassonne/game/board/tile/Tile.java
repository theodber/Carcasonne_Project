package carcassonne.game.board.tile;

import carcassonne.game.board.position.Position;
import carcassonne.game.board.segment.SegmentPart;
import carcassonne.game.board.segment.elemTile.ElementTile;
import carcassonne.game.board.segment.elemTile.Monastery;
import carcassonne.game.board.tile.edge.Edge;
import carcassonne.game.board.tile.edge.PathEdge;
import carcassonne.game.board.tile.edge.SimpleEdge;

/**
 * Carcassonne tile composed of four sides.
 * Each side is represented by an Edge. Tiles can be
 * built directly by providing the edges or initialized
 * and then oriented by rotation.
 */
public class Tile {

    private Edge up;
    private Edge right;
    private Edge down;
    private Edge left;
    private Position position;
    private ElementTile monastery;
    private String description;

    
    /**
     * Builds a tile with the specified edges for each direction.
     *
     * @param up    upper edge
     * @param right right edge
     * @param down  lower edge
     * @param left  left edge
     */
    public Tile(Edge up, Edge right, Edge down, Edge left) {
        this.up=up;
        this.right = right;
        this.down = down;
        this.left = left;
        this.monastery = null;
    }

    /**
     * Builds a tile with the specified edges for each direction.
     *
     * @param up    upper edge
     * @param right right edge
     * @param down  lower edge
     * @param left  left edge
     * @param monastery  monastery
     */
    public Tile(Edge up, Edge right, Edge down, Edge left, ElementTile monastery) {
        this.up=up;
        this.right = right;
        this.down = down;
        this.left = left;
        this.monastery = monastery;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setMonastery(ElementTile mona){
        this.monastery = mona;
    }

    public ElementTile getMonastery(){
        return this.monastery;
    }

    /**
     * Returns the upper edge of the tile.
     *
     * @return the upper edge
     */
    public Edge getUp() {
        return up;
    }

    /**
     * Returns the right edge of the tile.
     *
     * @return the right edge
     */
    public Edge getRight() {
        return right;
    }

    /**
     * Returns the lower edge of the tile.
     *
     * @return the lower edge
     */
    public Edge getDown() {
        return down;
    }

    /**
     * Returns the left edge of the tile.
     *
     * @return the left edge
     */
    public Edge getLeft() {
        return left;
    }

    /**
     * Sets the upper edge of the tile.
     *
     * @param edge the upper edge
     */
    public void setUp(Edge edge) {
        up = edge;
    }

    /**
     * Sets the right edge of the tile.
     *
     * @param edge the right edge
     */ 
    public void setRight(Edge edge) {
        right = edge;
    }

    /**
     * Sets the lower edge of the tile.
     *
     * @param edge the lower edge
     */
    public void setDown(Edge edge) {
        down = edge;
    }

    /**
     * Sets the left edge of the tile.
     *
     * @param edge the left edge
     */    
    public void setLeft(Edge edge) {
        left = edge;
    }
 
    /**
     * Sets the position of the tile.
     *
     * @param position the position
     */
    public void setPosition(Position position){
        this.position = position;
    }
    
    /**
     * Returns the position of the tile.
     *
     * @return the position
     */
    public Position getPosition() {
        return position;
    }

    /**
     * Rotates the tile 90° clockwise.
     * The edge references are rearranged so that the left edge
     * becomes the top, the top becomes the right, the right
     * becomes the bottom, etc.
     */
    public void clockWiseRotate() {
        Edge tmp1 = up;
        this.setUp(left);
        Edge tmp2 = right;
        this.setRight(tmp1);
        tmp1 = down;
        this.setDown(tmp2);
        this.setLeft(tmp1);
    }

    /**
     * Return a segment part by the index of the edge and of the part 
     * @param edgeIndex the index of the edge wanted
     * @param partIndex the index of the part if it is a path edge
     * @return the segment part wanted
     */
    public SegmentPart getSegmentPartByNumber(int edgeIndex, int partIndex) {
        if (edgeIndex == 4) {
            return this.getMonastery();
        }

        Edge edge;
        switch (edgeIndex) {
            case 0: edge = this.getUp(); break;
            case 1: edge = this.getRight(); break;
            case 2: edge = this.getDown(); break;
            case 3: edge = this.getLeft(); break;
            default: return null;
        }

        if (edge instanceof SimpleEdge) {
            return ((SimpleEdge) edge).getZone();
        } else if (edge instanceof PathEdge) {
            PathEdge pathEdge = (PathEdge) edge;
            if (partIndex == 0) return pathEdge.getZone1();
            if (partIndex == 1 && pathEdge.getPath() instanceof SegmentPart) {
                return (SegmentPart) pathEdge.getPath();
            }
            if (partIndex == 2) return pathEdge.getZone2();
        }

        return null;
    }
}
