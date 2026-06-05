package edu.kit.game;

import edu.kit.model.Position;

/**
 * Represents the current state of the game.
 *
 * @author uiumq
 */
public class GameState extends GameStateCore {

    /**
     * Team 1 identifier.
     */
    private static final int TEAM_1 = 1;
    /**
     * Team 2 identifier.
     */
    private static final int TEAM_2 = 2;
    /**
     * Board dimension (number of columns and rows).
     */
    private static final int BOARD_SIZE = 7;
    /**
     * Starting index for board iteration.
     */
    private static final int BOARD_START = 0;

    private Position selected;

    /**
     * Gets the currently selected position.
     *
     * @return the selected position
     */
    public Position selected() {
        return selected;
    }

    /**
     * Sets the currently selected position.
     *
     * @param p the position to select
     */
    public void setSelected(Position p) {
        this.selected = p;
    }

    /**
     * Clears the current selection.
     */
    public void clearSelected() {
        this.selected = null;
    }

    /**
     * Gets the name of the current team.
     *
     * @return the current team's name
     */
    public String currentTeamName() {
        return currentTeam() == TEAM_1 ? team1Name() : team2Name();
    }

    /**
     * Gets the name of the other team.
     *
     * @return the other team's name
     */
    public String otherTeamName() {
        return currentTeam() == TEAM_1 ? team2Name() : team1Name();
    }

    /**
     * Gets the number of units on the board for Team 1 (excluding King).
     *
     * @return Team 1's board count
     */
    public int team1BoardCount() {
        return countBoardUnitsExcludingKings(TEAM_1);
    }

    /**
     * Gets the number of units on the board for Team 2 (excluding King).
     *
     * @return Team 2's board count
     */
    public int team2BoardCount() {
        return countBoardUnitsExcludingKings(TEAM_2);
    }

    /**
     * Gets the number of units on the board for the current team (excluding
     * King).
     *
     * @return the current team's board count
     */
    public int currentTeamBoardCount() {
        return countBoardUnitsExcludingKings(currentTeam());
    }

    /**
     * Finds the position of the Farmer King for a specific team.
     *
     * @param team the team ID
     * @return the position of the Farmer King, or null if not found
     */
    public Position farmerKingPosition(int team) {
        for (int c = BOARD_START; c < BOARD_SIZE; c++) {
            for (int r = BOARD_START; r < BOARD_SIZE; r++) {
                Position p = new Position(c, r);
                var piece = board().getPiece(p);
                if (piece != null && piece.isKing() && piece.team() == team) {
                    return p;
                }
            }
        }
        return null;
    }

    private int countBoardUnitsExcludingKings(int team) {
        int count = BOARD_START;
        for (int c = BOARD_START; c < BOARD_SIZE; c++) {
            for (int r = BOARD_START; r < BOARD_SIZE; r++) {
                var piece = board().getPiece(new Position(c, r));
                if (piece != null && !piece.isKing() && piece.team() == team) {
                    count++;
                }
            }
        }
        return count;
    }
}