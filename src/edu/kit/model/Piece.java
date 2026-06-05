package edu.kit.model;

/**
 * Represents a piece on the board, wrapping a Unit with game state (team, revealed, etc.).
 *
 * @author uiumq
 */
public class Piece {
    private final Unit unit;
    private final int team; // 1 or 2
    private final boolean king;
    private boolean revealed;
    private boolean blocking;
    private boolean movedThisTurn;

    /**
     * Constructs a new Piece.
     *
     * @param unit the underlying unit
     * @param team the team ID (1 or 2)
     * @param king whether this piece is a King
     * @param revealed whether this piece is revealed
     * @param blocking whether this piece is blocking
     * @param movedThisTurn whether this piece has moved this turn
     */
    public Piece(Unit unit, int team, boolean king, boolean revealed, boolean blocking, boolean movedThisTurn) {
        this.unit = unit;
        this.team = team;
        this.king = king;
        this.revealed = revealed;
        this.blocking = blocking;
        this.movedThisTurn = movedThisTurn;
    }

    /**
     * Gets the underlying unit.
     *
     * @return the unit
     */
    public Unit unit() {
        return unit;
    }

    /**
     * Gets the team ID.
     *
     * @return the team ID
     */
    public int team() {
        return team;
    }

    /**
     * Checks if this piece is a King.
     *
     * @return true if King, false otherwise
     */
    public boolean isKing() {
        return king;
    }

    /**
     * Checks if this piece is revealed.
     *
     * @return true if revealed or is a King (Kings are always revealed), false otherwise
     */
    public boolean isRevealed() {
        return revealed || king;
    }

    /**
     * Reveals this piece.
     */
    public void reveal() {
        this.revealed = true;
    }

    /**
     * Checks if this piece is blocking.
     *
     * @return true if blocking, false otherwise
     */
    public boolean isBlocking() {
        return blocking;
    }

    /**
     * Sets the blocking state.
     *
     * @param blocking true to block, false otherwise
     */
    public void setBlocking(boolean blocking) {
        this.blocking = blocking;
    }

    /**
     * Checks if this piece has moved this turn.
     *
     * @return true if moved, false otherwise
     */
    public boolean hasMovedThisTurn() {
        return movedThisTurn;
    }

    /**
     * Sets the moved flag for this turn.
     *
     * @param movedThisTurn true if moved, false otherwise
     */
    public void setMovedThisTurn(boolean movedThisTurn) {
        this.movedThisTurn = movedThisTurn;
    }
}