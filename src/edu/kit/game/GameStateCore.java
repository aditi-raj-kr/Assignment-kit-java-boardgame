package edu.kit.game;

import java.util.ArrayList;
import java.util.List;

import edu.kit.model.Board;
import edu.kit.model.Unit;

/**
 * Core data properties for the game state to satisfy Checkstyle method limits.
 *
 * @author uiumq
 */
public class GameStateCore {

    /**
     * Team 1 identifier.
     */
    private static final int TEAM_1 = 1;
    /**
     * Team 2 identifier.
     */
    private static final int TEAM_2 = 2;
    /**
     * Initial life points for each team.
     */
    private static final int INITIAL_LP = 8000;
    /**
     * Default name for team 1.
     */
    private static final String DEFAULT_TEAM1 = "Player";
    /**
     * Default name for team 2.
     */
    private static final String DEFAULT_TEAM2 = "Enemy";

    private final Board board = new Board();
    private boolean running = true;
    private int currentTeam = TEAM_1; // 1 or 2
    private int team1Lp = INITIAL_LP;
    private int team2Lp = INITIAL_LP;
    private String team1Name = DEFAULT_TEAM1;
    private String team2Name = DEFAULT_TEAM2;
    private final List<Unit> team1Hand = new ArrayList<>();
    private final List<Unit> team2Hand = new ArrayList<>();
    private final List<Unit> team1Deck = new ArrayList<>();
    private final List<Unit> team2Deck = new ArrayList<>();
    private boolean placedThisTurn = false;
    private boolean yieldRestricted = false;

    /**
     * Gets the game board.
     *
     * @return the board
     */
    public Board board() {
        return board;
    }

    /**
     * Checks if the game is currently running.
     *
     * @return true if the game is running, false otherwise
     */
    public boolean running() {
        return running;
    }

    /**
     * Stops the game.
     */
    public void stop() {
        this.running = false;
    }

    /**
     * Gets the ID of the current team.
     *
     * @return the current team ID (1 or 2)
     */
    public int currentTeam() {
        return currentTeam;
    }

    /**
     * Sets the current team.
     *
     * @param team the team ID to set (1 or 2)
     */
    public void setCurrentTeam(int team) {
        this.currentTeam = team;
    }

    /**
     * Switches the turn to the other team.
     */
    public void switchTurn() {
        this.currentTeam = (this.currentTeam == TEAM_1) ? TEAM_2 : TEAM_1;
    }

    /**
     * Checks if a unit has been placed this turn.
     *
     * @return true if a unit has been placed, false otherwise
     */
    public boolean placedThisTurn() {
        return placedThisTurn;
    }

    /**
     * Sets whether a unit has been placed this turn.
     *
     * @param placed true if a unit has been placed
     */
    public void setPlacedThisTurn(boolean placed) {
        this.placedThisTurn = placed;
    }

    /**
     * Checks if yielding is restricted (e.g. must discard).
     *
     * @return true if yielding is restricted
     */
    public boolean yieldRestricted() {
        return yieldRestricted;
    }

    /**
     * Sets whether yielding is restricted.
     *
     * @param restricted true if yielding is restricted
     */
    public void setYieldRestricted(boolean restricted) {
        this.yieldRestricted = restricted;
    }

    /**
     * Gets Team 1's life points.
     *
     * @return Team 1's LP
     */
    public int team1Lp() {
        return team1Lp;
    }

    /**
     * Gets Team 2's life points.
     *
     * @return Team 2's LP
     */
    public int team2Lp() {
        return team2Lp;
    }

    /**
     * Sets Team 1's life points.
     *
     * @param lp the new LP value
     */
    public void setTeam1Lp(int lp) {
        this.team1Lp = lp;
    }

    /**
     * Sets Team 2's life points.
     *
     * @param lp the new LP value
     */
    public void setTeam2Lp(int lp) {
        this.team2Lp = lp;
    }

    /**
     * Gets Team 1's name.
     *
     * @return Team 1's name
     */
    public String team1Name() {
        return team1Name;
    }

    /**
     * Gets Team 2's name.
     *
     * @return Team 2's name
     */
    public String team2Name() {
        return team2Name;
    }

    /**
     * Sets the team names.
     *
     * @param team1 Team 1's name
     * @param team2 Team 2's name
     */
    public void setTeamNames(String team1, String team2) {
        if (team1 != null) {
            this.team1Name = team1;
        }
        if (team2 != null) {
            this.team2Name = team2;
        }
    }

    /**
     * Gets Team 1's hand.
     *
     * @return Team 1's hand
     */
    public List<Unit> team1Hand() {
        return team1Hand;
    }

    /**
     * Gets Team 2's hand.
     *
     * @return Team 2's hand
     */
    public List<Unit> team2Hand() {
        return team2Hand;
    }

    /**
     * Gets Team 1's deck.
     *
     * @return Team 1's deck
     */
    public List<Unit> team1Deck() {
        return team1Deck;
    }

    /**
     * Gets Team 2's deck.
     *
     * @return Team 2's deck
     */
    public List<Unit> team2Deck() {
        return team2Deck;
    }

    /**
     * Gets the current team's hand.
     *
     * @return the current team's hand
     */
    public List<Unit> currentHand() {
        return currentTeam == TEAM_1 ? team1Hand : team2Hand;
    }

    /**
     * Gets the current team's deck.
     *
     * @return the current team's deck
     */
    public List<Unit> currentDeck() {
        return currentTeam == TEAM_1 ? team1Deck : team2Deck;
    }
}