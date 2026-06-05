package edu.kit.model;

/**
 * Represents the game board (7x7 grid).
 *
 * @author uiumq
 */
public class Board {
    /**
     * Minimum coordinate value.
     */
    private static final int MIN_COORD = 0;
    /**
     * Board size: number of rows and columns.
     */
    private static final int BOARD_SIZE = 7;

    // 7x7 Grid. Row 0 is bottom (1), Row 6 is top (7).
    private final Piece[][] grid = new Piece[BOARD_SIZE][BOARD_SIZE];

    /**
     * Places a piece at the specified position.
     *
     * @param p the position
     * @param piece the piece to place
     */
    public void placePiece(Position p, Piece piece) {
        grid[p.col()][p.row()] = piece;
    }

    /**
     * Gets the piece at the specified position.
     *
     * @param p the position
     * @return the piece, or null if empty
     */
    public Piece getPiece(Position p) {
        return grid[p.col()][p.row()];
    }

    /**
     * Removes the unit at the specified position.
     *
     * @param p the position
     */
    public void removeUnit(Position p) {
        grid[p.col()][p.row()] = null;
    }

    /**
     * Checks if a position is within the board bounds.
     *
     * @param p the position to check
     * @return true if valid, false otherwise
     */
    public boolean isValid(Position p) {
        return p != null && p.col() >= MIN_COORD && p.col() < BOARD_SIZE && p.row() >= MIN_COORD && p.row() < BOARD_SIZE;
    }
}