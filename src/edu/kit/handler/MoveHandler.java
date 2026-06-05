package edu.kit.handler;

import edu.kit.game.DuelResolver;
import edu.kit.game.GameState;
import edu.kit.game.GameUtils;
import edu.kit.game.MergeResolver;
import edu.kit.io.BoardRenderer;
import edu.kit.io.Output;
import edu.kit.model.Piece;
import edu.kit.model.Position;

/**
 * Handles the logic for moving units.
 *
 * @author uiumq
 */
public class MoveHandler {

    /**
     * Index of the command argument in tokens.
     */
    private static final int ARG_IDX = 1;
    /**
     * Expected token count for move command.
     */
    private static final int TWO_TOKENS = 2;
    /**
     * Zero value for damage threshold comparisons.
     */
    private static final int NO_DAMAGE = 0;
    /**
     * Regex for valid board field input.
     */
    private static final String SELECT_REGEX = "^[A-Ga-g][1-7]$";
    /**
     * Display name of the Farmer King.
     */
    private static final String KING_DISPLAY = "Farmer King";
    /**
     * Display for an unrevealed unit.
     */
    private static final String UNKNOWN_DISPLAY = "???";
    /**
     * Open parenthesis for stat display.
     */
    private static final String PAREN_OPEN = " (";
    /**
     * Stat separator.
     */
    private static final String STAT_SEP = "/";
    /**
     * Close parenthesis.
     */
    private static final String PAREN_CLOSE = ")";
    /**
     * Error: no field selected.
     */
    private static final String ERR_NO_FIELD = "No field selected.";
    /**
     * Error: invalid argument count.
     */
    private static final String ERR_INVALID_ARGS = "Invalid number of arguments.";
    /**
     * Error: no unit on selected field.
     */
    private static final String ERR_NO_UNIT = "No unit selected.";
    /**
     * Error: unit belongs to the other team.
     */
    private static final String ERR_WRONG_TEAM = "You can only move your own units.";
    /**
     * Error: unit already moved this turn.
     */
    private static final String ERR_ALREADY_MOVED = "This unit has already moved.";
    /**
     * Error: invalid field.
     */
    private static final String ERR_INVALID_FIELD = "Invalid field.";
    /**
     * Error: must move orthogonally.
     */
    private static final String ERR_NOT_ORTHOGONAL = "You can only move one field orthogonally.";
    /**
     * Error: cannot move onto own king.
     */
    private static final String ERR_OWN_KING = "You cannot move onto your Farmer King.";
    /**
     * Error: king cannot duel.
     */
    private static final String ERR_KING_DUEL = "Farmer King cannot duel.";
    /**
     * Message: unit no longer blocks.
     */
    private static final String MSG_NO_LONGER_BLOCKS = " no longer blocks.";
    /**
     * Message: unit moves to.
     */
    private static final String MSG_MOVES_TO = " moves to ";
    /**
     * Message: period.
     */
    private static final String MSG_DOT = ".";
    /**
     * Message: king moves to.
     */
    private static final String MSG_KING_MOVES = "Farmer King moves to ";
    /**
     * Message: and connector.
     */
    private static final String MSG_AND = " and ";
    /**
     * Message: on location.
     */
    private static final String MSG_ON = " on ";
    /**
     * Message: join forces.
     */
    private static final String MSG_JOIN_FORCES = " join forces!";
    /**
     * Message: merge success.
     */
    private static final String MSG_SUCCESS = "Success!";
    /**
     * Message: union failed prefix.
     */
    private static final String MSG_UNION_FAILED = "Union failed. ";
    /**
     * Message: unit eliminated with period.
     */
    private static final String MSG_ELIMINATED_DOT = " was eliminated.";
    /**
     * Message: attacks connector.
     */
    private static final String MSG_ATTACKS = ") attacks ";
    /**
     * Message: exclamation.
     */
    private static final String EXCLAIM = "!";
    /**
     * Message: was flipped on.
     */
    private static final String MSG_FLIPPED = ") was flipped on ";
    /**
     * Message: unit eliminated with exclamation.
     */
    private static final String MSG_ELIMINATED = " was eliminated!";
    /**
     * Message: team takes damage.
     */
    private static final String MSG_TAKES = " takes ";
    /**
     * Message: damage suffix.
     */
    private static final String MSG_DAMAGE = " damage!";

    private final GameState state;
    private final BoardRenderer renderer;

    /**
     * Constructs a new MoveHandler.
     *
     * @param state the game state
     * @param renderer the board renderer
     */
    public MoveHandler(GameState state, BoardRenderer renderer) {
        this.state = state;
        this.renderer = renderer;
    }

    /**
     * Handles the move command.
     *
     * @param tokens the command tokens
     */
    public void handleMove(String[] tokens) {
        if (state.selected() == null) {
            Output.error(ERR_NO_FIELD);
            return;
        }
        if (tokens.length != TWO_TOKENS) {
            Output.error(ERR_INVALID_ARGS);
            return;
        }

        Position from = state.selected();
        Piece piece = state.board().getPiece(from);
        if (piece == null) {
            Output.error(ERR_NO_UNIT);
            return;
        }
        if (piece.team() != state.currentTeam()) {
            Output.error(ERR_WRONG_TEAM);
            return;
        }
        if (piece.hasMovedThisTurn()) {
            Output.error(ERR_ALREADY_MOVED);
            return;
        }

        processMoveTarget(tokens, from, piece);
    }

    private void processMoveTarget(String[] tokens, Position from, Piece piece) {
        Position to;
        if (!tokens[ARG_IDX].matches(SELECT_REGEX)) {
            Output.error(ERR_INVALID_FIELD);
            return;
        }
        to = Position.fromString(tokens[ARG_IDX]);
        if (to == null || !state.board().isValid(to)) {
            Output.error(ERR_INVALID_FIELD);
            return;
        }

        if (!GameUtils.isOrthogonalStepOrSame(from, to)) {
            Output.error(ERR_NOT_ORTHOGONAL);
            return;
        }

        Piece targetPiece = state.board().getPiece(to);

        if (targetPiece != null && targetPiece.isKing() && targetPiece.team() == piece.team() && !from.equals(to)) {
            Output.error(ERR_OWN_KING);
            return;
        }

        executeMoveAction(from, to, piece, targetPiece);
    }

    private void executeMoveAction(Position from, Position to, Piece piece, Piece targetPiece) {
        if (from.equals(to)) {
            handleEnPlace(from, piece);
        } else if (targetPiece == null) {
            handleEmptyTarget(from, to, piece);
        } else if (targetPiece.team() == piece.team()) {
            handleFriendlyMerge(from, to, piece, targetPiece);
        } else {
            if (piece.isKing()) {
                Output.error(ERR_KING_DUEL);
                return;
            }
            handleEnemyDuel(from, to, piece, targetPiece);
        }
    }

    private void handleEnPlace(Position from, Piece piece) {
        if (piece.isBlocking()) {
            Output.printLine(GameUtils.unitName(piece.unit()) + MSG_NO_LONGER_BLOCKS);
            piece.setBlocking(false);
        }
        piece.setMovedThisTurn(true);
        Output.printLine(GameUtils.unitName(piece.unit()) + MSG_MOVES_TO + from + MSG_DOT);
        renderer.printBoard(state.board(), state.selected(), state.currentTeam());
        GameUtils.printShow(state, false);
    }

    private void handleEmptyTarget(Position from, Position to, Piece piece) {
        if (piece.isBlocking()) {
            Output.printLine(GameUtils.unitName(piece.unit()) + MSG_NO_LONGER_BLOCKS);
            piece.setBlocking(false);
        }
        state.board().removeUnit(from);
        state.board().placePiece(to, piece);
        state.setSelected(to);
        piece.setMovedThisTurn(true);
        Output.printLine(GameUtils.unitName(piece.unit()) + MSG_MOVES_TO + to + MSG_DOT);
        renderer.printBoard(state.board(), state.selected(), state.currentTeam());
        GameUtils.printShow(state, false);
    }

    private void handleFriendlyMerge(Position from, Position to, Piece piece, Piece targetPiece) {
        if (piece.isBlocking()) {
            Output.printLine(GameUtils.unitName(piece.unit()) + MSG_NO_LONGER_BLOCKS);
            piece.setBlocking(false);
        }

        if (piece.isKing()) {
            state.board().removeUnit(to);
            state.board().removeUnit(from);
            state.board().placePiece(to, piece);
            state.setSelected(to);
            piece.setMovedThisTurn(true);
            Output.printLine(MSG_KING_MOVES + to + MSG_DOT);
        } else {
            Output.printLine(GameUtils.unitName(piece.unit()) + MSG_MOVES_TO + to + MSG_DOT);
            Output.printLine(GameUtils.unitName(piece.unit()) + MSG_AND
                    + GameUtils.unitName(targetPiece.unit()) + MSG_ON + to + MSG_JOIN_FORCES);

            MergeResolver.MergeResult merge = MergeResolver.merge(piece, targetPiece);
            state.board().removeUnit(from);
            if (merge.merged()) {
                state.board().placePiece(to, merge.piece());
                Output.printLine(MSG_SUCCESS);
            } else {
                state.board().removeUnit(to);
                state.board().placePiece(to, piece);
                piece.setMovedThisTurn(true);
                Output.printLine(MSG_UNION_FAILED + GameUtils.unitName(targetPiece.unit()) + MSG_ELIMINATED_DOT);
            }
            state.setSelected(to);
        }
        renderer.printBoard(state.board(), state.selected(), state.currentTeam());
        GameUtils.printShow(state, false);
    }

    private void handleEnemyDuel(Position from, Position to, Piece piece, Piece targetPiece) {
        if (piece.isBlocking()) {
            Output.printLine(GameUtils.unitName(piece.unit()) + MSG_NO_LONGER_BLOCKS);
            piece.setBlocking(false);
        }

        boolean attackerWasRevealed = piece.isRevealed();
        boolean defenderWasRevealed = targetPiece.isRevealed();
        String attackerName = GameUtils.unitName(piece.unit());
        String defenderNameForAttack;
        String defenderStats;
        if (targetPiece.isKing()) {
            defenderNameForAttack = KING_DISPLAY;
            defenderStats = "";
        } else {
            defenderNameForAttack = defenderWasRevealed ? GameUtils.unitName(targetPiece.unit()) : UNKNOWN_DISPLAY;
            defenderStats = defenderWasRevealed 
                ? PAREN_OPEN + targetPiece.unit().atk() + STAT_SEP + targetPiece.unit().def() + PAREN_CLOSE : "";
        }

        Output.printLine(attackerName + PAREN_OPEN + piece.unit().atk() + STAT_SEP + piece.unit().def() + MSG_ATTACKS
                + defenderNameForAttack + defenderStats + MSG_ON + to + EXCLAIM);

        printDuelRevealMessages(from, to, piece, targetPiece, attackerWasRevealed, defenderWasRevealed);
        resolveAndApplyDuel(from, to, piece, targetPiece, attackerWasRevealed, defenderWasRevealed);
    }

    private void printDuelRevealMessages(Position from, Position to, Piece piece, Piece targetPiece,
            boolean attackerRevealed, boolean defenderRevealed) {
        if (!attackerRevealed) {
            Output.printLine(GameUtils.unitName(piece.unit()) + PAREN_OPEN + piece.unit().atk() + STAT_SEP
                    + piece.unit().def() + MSG_FLIPPED + from + EXCLAIM);
        }
        if (!defenderRevealed && !targetPiece.isKing()) {
            Output.printLine(GameUtils.unitName(targetPiece.unit()) + PAREN_OPEN + targetPiece.unit().atk() + STAT_SEP
                    + targetPiece.unit().def() + MSG_FLIPPED + to + EXCLAIM);
        }
    }

    private void resolveAndApplyDuel(Position from, Position to, Piece piece, Piece targetPiece,
            boolean attackerWasRevealed, boolean defenderWasRevealed) {
        piece.reveal();
        targetPiece.reveal();
        DuelResolver.DuelResult duel = DuelResolver.resolve(piece, targetPiece);

        if (duel.outcome() == DuelResolver.Outcome.ATTACKER_WINS || duel.outcome() == DuelResolver.Outcome.BOTH_REMOVED) {
            Output.printLine(GameUtils.unitName(targetPiece.unit()) + MSG_ELIMINATED);
        }
        if (duel.outcome() == DuelResolver.Outcome.DEFENDER_WINS || duel.outcome() == DuelResolver.Outcome.BOTH_REMOVED) {
            Output.printLine(GameUtils.unitName(piece.unit()) + MSG_ELIMINATED);
        }

        if (duel.damageToDefenderTeam() > NO_DAMAGE) {
            Output.printLine(GameUtils.teamName(state, targetPiece.team()) + MSG_TAKES
                    + duel.damageToDefenderTeam() + MSG_DAMAGE);
        }
        if (duel.damageToAttackerTeam() > NO_DAMAGE) {
            Output.printLine(GameUtils.teamName(state, piece.team()) + MSG_TAKES
                    + duel.damageToAttackerTeam() + MSG_DAMAGE);
        }

        GameUtils.applyDuelDamage(state, duel, piece.team(), targetPiece.team());
        finalizeDuelPosition(duel, from, to, piece);
        GameUtils.checkLifePoints(state);
        renderer.printBoard(state.board(), state.selected(), state.currentTeam());
        GameUtils.printShow(state, false);
    }

    private void finalizeDuelPosition(DuelResolver.DuelResult duel, Position from, Position to, Piece piece) {
        if (duel.outcome() == DuelResolver.Outcome.ATTACK_KING) {
            piece.setMovedThisTurn(true);
        } else if (duel.outcome() == DuelResolver.Outcome.ATTACKER_WINS) {
            state.board().removeUnit(to);
            state.board().removeUnit(from);
            state.board().placePiece(to, piece);
            state.setSelected(to);
            piece.setMovedThisTurn(true);
            Output.printLine(GameUtils.unitName(piece.unit()) + MSG_MOVES_TO + to + MSG_DOT);
        } else if (duel.outcome() == DuelResolver.Outcome.DEFENDER_WINS) {
            state.board().removeUnit(from);
        } else if (duel.outcome() == DuelResolver.Outcome.BOTH_REMOVED) {
            state.board().removeUnit(from);
            state.board().removeUnit(to);
        } else {
            piece.setMovedThisTurn(true);
        }
    }
}
