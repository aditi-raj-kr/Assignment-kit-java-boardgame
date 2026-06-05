package edu.kit.handler;

import edu.kit.game.GameState;
import edu.kit.game.GameUtils;
import edu.kit.io.BoardRenderer;
import edu.kit.io.Output;
import edu.kit.model.Piece;

/**
 * Handles the flip and block commands for units.
 *
 * @author uiumq
 */
public class FlipBlockHandler {

    /**
     * Error message when no field is selected.
     */
    private static final String ERR_NO_FIELD = "No field selected.";
    /**
     * Error message when no unit is on the selected field.
     */
    private static final String ERR_NO_UNIT = "No unit selected.";
    /**
     * Error message when trying to flip an opponent's unit.
     */
    private static final String ERR_WRONG_TEAM_FLIP = "You can only flip your own units.";
    /**
     * Error message when trying to block with an opponent's unit.
     */
    private static final String ERR_WRONG_TEAM_BLOCK = "You can only block with your own units.";
    /**
     * Error message when the unit has already moved this turn.
     */
    private static final String ERR_ALREADY_MOVED = "This unit has already moved.";
    /**
     * Error message when the unit is already revealed.
     */
    private static final String ERR_ALREADY_REVEALED = "This unit is already revealed.";
    /**
     * Error message when trying to block with the Farmer King.
     */
    private static final String ERR_KING_BLOCK = "Farmer King cannot block.";
    /**
     * Flip confirmation message fragment.
     */
    private static final String FLIP_MSG = " was flipped on ";
    /**
     * Block confirmation message fragment.
     */
    private static final String BLOCK_MSG = " blocks!";
    /**
     * Message fragment after flip.
     */
    private static final String EXCLAIM = "!";
    /**
     * Open parenthesis for stat display.
     */
    private static final String PAREN_OPEN = " (";
    /**
     * Close parenthesis for stat display.
     */
    private static final String PAREN_CLOSE = ")";
    /**
     * Separator between ATK and DEF values in display.
     */
    private static final String STAT_SEP = "/";

    private final GameState state;
    private final BoardRenderer renderer;

    /**
     * Constructs a new FlipBlockHandler.
     *
     * @param state the game state
     * @param renderer the board renderer
     */
    public FlipBlockHandler(GameState state, BoardRenderer renderer) {
        this.state = state;
        this.renderer = renderer;
    }

    /**
     * Handles the flip command.
     */
    public void handleFlip() {
        if (state.selected() == null) {
            Output.error(ERR_NO_FIELD);
            return;
        }

        Piece piece = state.board().getPiece(state.selected());
        if (piece == null) {
            Output.error(ERR_NO_UNIT);
            return;
        }
        if (piece.team() != state.currentTeam()) {
            Output.error(ERR_WRONG_TEAM_FLIP);
            return;
        }
        if (piece.hasMovedThisTurn()) {
            Output.error(ERR_ALREADY_MOVED);
            return;
        }
        if (piece.isRevealed()) {
            Output.error(ERR_ALREADY_REVEALED);
            return;
        }

        piece.reveal();
        Output.printLine(
                GameUtils.unitName(piece.unit()) + PAREN_OPEN + piece.unit().atk() + STAT_SEP + piece.unit().def()
                + PAREN_CLOSE + FLIP_MSG + state.selected() + EXCLAIM);
        renderer.printBoard(state.board(), state.selected(), state.currentTeam());
        GameUtils.printShow(state, false);
    }

    /**
     * Handles the block command.
     */
    public void handleBlock() {
        if (state.selected() == null) {
            Output.error(ERR_NO_FIELD);
            return;
        }

        Piece piece = state.board().getPiece(state.selected());
        if (piece == null) {
            Output.error(ERR_NO_UNIT);
            return;
        }
        if (piece.team() != state.currentTeam()) {
            Output.error(ERR_WRONG_TEAM_BLOCK);
            return;
        }
        if (piece.isKing()) {
            Output.error(ERR_KING_BLOCK);
            return;
        }
        if (piece.hasMovedThisTurn()) {
            Output.error(ERR_ALREADY_MOVED);
            return;
        }

        piece.setBlocking(true);
        piece.setMovedThisTurn(true);
        Output.printLine(GameUtils.unitName(piece.unit()) + PAREN_OPEN + state.selected() + PAREN_CLOSE + BLOCK_MSG);
        renderer.printBoard(state.board(), state.selected(), state.currentTeam());
        GameUtils.printShow(state, false);
    }
}
