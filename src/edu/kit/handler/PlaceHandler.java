package edu.kit.handler;

import edu.kit.io.BoardRenderer;
import edu.kit.io.Output;
import edu.kit.model.Piece;
import edu.kit.model.Position;
import edu.kit.model.Unit;
import edu.kit.game.GameState;
import edu.kit.game.GameUtils;
import edu.kit.game.MergeResolver;

/**
 * Handles the logic for placing units.
 *
 * @author uiumq
 */
public class PlaceHandler {

    /**
     * Minimum number of tokens required for place command.
     */
    private static final int MIN_TOKENS = 2;
    /**
     * Minimum valid hand index (1-based).
     */
    private static final int IDX_MIN = 1;
    /**
     * Maximum units allowed on board per team.
     */
    private static final int MAX_BOARD_UNITS = 5;
    /**
     * Error: no field selected.
     */
    private static final String ERR_NO_FIELD = "No field selected.";
    /**
     * Error: missing hand index.
     */
    private static final String ERR_MISSING_INDEX = "Missing hand index.";
    /**
     * Error: already placed this turn.
     */
    private static final String ERR_ALREADY_PLACED = "You already placed a unit this turn.";
    /**
     * Error: invalid field.
     */
    private static final String ERR_INVALID_FIELD = "Invalid field.";
    /**
     * Error: must place next to king.
     */
    private static final String ERR_NOT_ADJACENT = "You can only place next to your Farmer King.";
    /**
     * Error: cannot place on enemy unit.
     */
    private static final String ERR_ENEMY_TARGET = "You cannot place on an enemy unit.";
    /**
     * Error: cannot place on king.
     */
    private static final String ERR_KING_TARGET = "You cannot place on a Farmer King.";
    /**
     * Error: invalid hand index.
     */
    private static final String ERR_INVALID_INDEX = "Invalid hand index.";
    /**
     * Message: places.
     */
    private static final String MSG_PLACES = " places ";
    /**
     * Message: on location.
     */
    private static final String MSG_ON = " on ";
    /**
     * Message: period.
     */
    private static final String MSG_DOT = ".";
    /**
     * Message: and connector.
     */
    private static final String MSG_AND = " and ";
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
     * Message: eliminated with period.
     */
    private static final String MSG_ELIMINATED_DOT = " was eliminated.";
    /**
     * Message: eliminated with exclamation.
     */
    private static final String MSG_ELIMINATED_EXCLAIM = " was eliminated!";

    private final GameState state;
    private final BoardRenderer renderer;

    /**
     * Constructs a new PlaceHandler.
     *
     * @param state the game state
     * @param renderer the board renderer
     */
    public PlaceHandler(GameState state, BoardRenderer renderer) {
        this.state = state;
        this.renderer = renderer;
    }

    /**
     * Handles the place command.
     *
     * @param tokens the command tokens
     */
    public void handlePlace(String[] tokens) {
        if (!validateInitialState(tokens)) {
            return;
        }

        Position target = state.selected();
        if (!validateTarget(target)) {
            return;
        }

        java.util.List<Unit> unitsToPlace = parseUnitsFromHand(tokens);
        if (unitsToPlace == null) {
            return;
        }

        executePlacements(target, unitsToPlace);

        state.setPlacedThisTurn(true);
        renderer.printBoard(state.board(), state.selected(), state.currentTeam());
        GameUtils.printShow(state, false);
    }

    private boolean validateInitialState(String[] tokens) {
        if (state.selected() == null) {
            Output.error(ERR_NO_FIELD);
            return false;
        }
        if (tokens.length < MIN_TOKENS) {
            Output.error(ERR_MISSING_INDEX);
            return false;
        }
        if (state.placedThisTurn()) {
            Output.error(ERR_ALREADY_PLACED);
            return false;
        }
        return true;
    }

    private boolean validateTarget(Position target) {
        if (!state.board().isValid(target)) {
            Output.error(ERR_INVALID_FIELD);
            return false;
        }

        Position kingPos = state.farmerKingPosition(state.currentTeam());
        if (kingPos == null || !GameUtils.isAdjacentOrSame(kingPos, target)) {
            Output.error(ERR_NOT_ADJACENT);
            return false;
        }

        Piece targetPiece = state.board().getPiece(target);
        if (targetPiece != null && targetPiece.team() != state.currentTeam()) {
            Output.error(ERR_ENEMY_TARGET);
            return false;
        }
        if (targetPiece != null && targetPiece.isKing()) {
            Output.error(ERR_KING_TARGET);
            return false;
        }
        return true;
    }

    private java.util.List<Unit> parseUnitsFromHand(String[] tokens) {
        var handSnapshot = new java.util.ArrayList<>(state.currentHand());
        var indices = new java.util.ArrayList<Integer>();
        var seen = new java.util.HashSet<Integer>();

        for (int i = IDX_MIN; i < tokens.length; i++) {
            int idx;
            try {
                idx = Integer.parseInt(tokens[i]);
            } catch (NumberFormatException e) {
                Output.error(ERR_INVALID_INDEX);
                return null;
            }
            if (idx < IDX_MIN || idx > handSnapshot.size() || !seen.add(idx)) {
                Output.error(ERR_INVALID_INDEX);
                return null;
            }
            indices.add(idx);
        }

        var unitsToPlace = new java.util.ArrayList<Unit>();
        for (int idx : indices) {
            unitsToPlace.add(handSnapshot.get(idx - IDX_MIN));
        }

        indices.sort(java.util.Comparator.reverseOrder());
        for (int idx : indices) {
            state.currentHand().remove(idx - IDX_MIN);
        }
        return unitsToPlace;
    }

    private void executePlacements(Position target, java.util.List<Unit> unitsToPlace) {
        for (Unit unit : unitsToPlace) {
            Piece placed = new Piece(unit, state.currentTeam(), false, false, false, false);
            Piece onField = state.board().getPiece(target);

            Output.printLine(state.currentTeamName() + MSG_PLACES + GameUtils.unitName(unit) + MSG_ON + target + MSG_DOT);

            if (onField == null) {
                state.board().placePiece(target, placed);
            } else {
                String onFieldName = GameUtils.unitName(onField.unit());
                Output.printLine(GameUtils.unitName(unit) + MSG_AND + onFieldName + MSG_ON + target + MSG_JOIN_FORCES);

                MergeResolver.MergeResult merge = MergeResolver.merge(placed, onField);
                if (merge.merged()) {
                    state.board().placePiece(target, merge.piece());
                    Output.printLine(MSG_SUCCESS);
                } else {
                    state.board().removeUnit(target);
                    state.board().placePiece(target, placed);
                    Output.printLine(MSG_UNION_FAILED + onFieldName + MSG_ELIMINATED_DOT);
                }
            }

            if (state.currentTeamBoardCount() > MAX_BOARD_UNITS) {
                Output.printLine(GameUtils.unitName(unit) + MSG_ELIMINATED_EXCLAIM);
                state.board().removeUnit(target);
            }
        }
    }
}