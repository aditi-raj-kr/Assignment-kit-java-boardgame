package edu.kit.handler;

import edu.kit.game.AiController;
import edu.kit.game.GameState;
import edu.kit.game.GameUtils;
import edu.kit.io.Output;
import edu.kit.model.Unit;

/**
 * Handles the logic for turn management and yielding.
 *
 * @author uiumq
 */
public class TurnHandler {

    /**
     * Minimum valid hand index (1-based).
     */
    private static final int IDX_MIN = 1;
    /**
     * Full hand size limit.
     */
    private static final int HAND_LIMIT = 5;
    /**
     * Maximum token count for discard command.
     */
    private static final int MAX_TOKENS = 2;
    /**
     * Index of top of deck.
     */
    private static final int DECK_TOP = 0;
    /**
     * Team ID for the AI player.
     */
    private static final int TEAM_AI = 2;
    /**
     * Error: must discard a card.
     */
    private static final String ERR_MUST_DISCARD = "You must discard a card.";
    /**
     * Error: cannot discard now.
     */
    private static final String ERR_CANNOT_DISCARD = "You cannot discard now.";
    /**
     * Error: invalid hand index.
     */
    private static final String ERR_INVALID_INDEX = "Invalid hand index.";
    /**
     * Message: discarded.
     */
    private static final String MSG_DISCARDED = " discarded ";
    /**
     * Message: open parenthesis for stats.
     */
    private static final String PAREN_OPEN = " (";
    /**
     * Message: stat separator.
     */
    private static final String STAT_SEP = "/";
    /**
     * Message: close parenthesis with period.
     */
    private static final String PAREN_CLOSE_DOT = ").";
    /**
     * Message: it is turn prefix.
     */
    private static final String MSG_IT_IS = "It is ";
    /**
     * Message: turn suffix.
     */
    private static final String MSG_TURN = "'s turn!";
    /**
     * Message: no cards left in deck.
     */
    private static final String MSG_NO_CARDS = " has no cards left in the deck!";
    /**
     * Message: wins suffix.
     */
    private static final String MSG_WINS = " wins!";

    private final GameState state;

    /**
     * Constructs a new TurnHandler.
     *
     * @param state the game state
     */
    public TurnHandler(GameState state) {
        this.state = state;
    }

    /**
     * Handles the yield command.
     *
     * @param tokens the command tokens
     * @param ai the AI controller
     */
    public void handleYield(String[] tokens, AiController ai) {
        int handSize = state.currentHand().size();
        boolean hasIdx = tokens.length > IDX_MIN;

        if (handSize == HAND_LIMIT && !hasIdx) {
            Output.error(ERR_MUST_DISCARD);
            state.setYieldRestricted(true);
            return;
        }
        if (handSize < HAND_LIMIT && hasIdx) {
            Output.error(ERR_CANNOT_DISCARD);
            state.setYieldRestricted(true);
            return;
        }

        if (hasIdx) {
            processDiscard(tokens, handSize, ai);
            return;
        }

        endTurn(null, ai);
    }

    private void processDiscard(String[] tokens, int handSize, AiController ai) {
        if (tokens.length > MAX_TOKENS) {
            Output.error(ERR_INVALID_INDEX);
            state.setYieldRestricted(true);
            return;
        }
        int idx;
        try {
            idx = Integer.parseInt(tokens[IDX_MIN]);
        } catch (NumberFormatException e) {
            Output.error(ERR_INVALID_INDEX);
            state.setYieldRestricted(true);
            return;
        }
        if (idx < IDX_MIN || idx > handSize) {
            Output.error(ERR_INVALID_INDEX);
            state.setYieldRestricted(true);
            return;
        }

        Unit discarded = state.currentHand().remove(idx - IDX_MIN);
        String discardMsg = state.currentTeamName() + MSG_DISCARDED + GameUtils.unitName(discarded)
                + PAREN_OPEN + discarded.atk() + STAT_SEP + discarded.def() + PAREN_CLOSE_DOT;
        endTurn(discardMsg, ai);
    }

    private void endTurn(String discardMsg, AiController ai) {
        state.clearSelected();
        state.switchTurn();
        state.setPlacedThisTurn(false);
        state.setYieldRestricted(false);
        GameUtils.resetMovedFlags(state);
        if (discardMsg != null) {
            Output.printLine(discardMsg);
        }
        Output.printLine(MSG_IT_IS + state.currentTeamName() + MSG_TURN);

        if (state.currentHand().size() < HAND_LIMIT) {
            if (state.currentDeck().isEmpty()) {
                Output.printLine(state.currentTeamName() + MSG_NO_CARDS);
                Output.printLine(state.otherTeamName() + MSG_WINS);
                state.stop();
                return;
            }
            state.currentHand().add(state.currentDeck().remove(DECK_TOP));
        }

        if (state.running() && state.currentTeam() == TEAM_AI) {
            ai.runTurn();
        }
    }
}