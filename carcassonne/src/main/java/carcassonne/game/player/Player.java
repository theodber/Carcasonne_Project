package carcassonne.game.player;

import carcassonne.game.board.segment.Segment;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a Carcassonne player.
 * A player has a name, a supply of meeples, and a
 * collection of segments on which they have placed meeples.
 */
public class Player {

    private String name;
    private List<Segment> segments;
    private int meeplesRemaining;
    private int score;

    /**
     * Creates a player with a name and 7 available meeples.
     *
     * @param name display name for the player
     */
    public Player(String name){
        this.name = name;
        this.segments = new ArrayList<>();
        this.meeplesRemaining = 7;
        this.score = 0;
    }

    public String getName() {
        return name;
    }

    public List<Segment> getSegments() {
        return segments;
    } 

    public int getMeeplesRemaining(){
        return meeplesRemaining;
    }

    public int getScore() {
        return score;
    }

    public void incrementMeeplesRemaining(){
        meeplesRemaining++;
    }

    public void decrementMeeplesRemaining(){
        meeplesRemaining--;
    }

    public void addScore(int points) {
        this.score += points;
    }
}
