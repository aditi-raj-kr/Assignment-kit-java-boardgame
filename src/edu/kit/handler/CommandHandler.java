package edu.kit.handler;

import edu.kit.game.AiController;
import edu.kit.game.GameState;
import edu.kit.game.GameUtils;
import edu.kit.io.BoardRenderer;
import edu.kit.io.Output;
import edu.kit.model.Position;
import edu.kit.model.Unit;

/**
 * Handles user commands and game logic execution.
 *
 * @author uiumq
 */
public class CommandHandler {
    /**
     * Regex used to split input into tokens.
     */
    private static final String SPLIT_REGEX = "\\s+";
    /**
     * Index of the command token in the split array.
     */
    private static final int CMD_IDX = 0;
    /**
     * Index of the first argument token.
     */
    private static final int ARG_IDX = 1;
    /**
     * Zero length constant used for empty-token check.
     */
    private static final int EMPTY_LEN = 0;
    /**
     * Expected token count for single-token commands.
     */
    private static final int ONE_TOKEN = 1;
    /**
     * Expected token count for two-token commands.
     */
    private static final int TWO_TOKENS = 2;
    /**
     * Command string: hand.
     */
    private static final String CMD_HAND = "hand";
    /**
     * Command string: yield.
     */
    private static final String CMD_YIELD = "yield";
    /**
     * Command string: quit.
     */
    private static final String CMD_QUIT = "quit";
    /**
     * Command string: board.
     */
    private static final String CMD_BOARD = "board";
    /**
     * Command string: select.
     */
    private static final String CMD_SELECT = "select";
    /**
     * Command string: show.
     */
    private static final String CMD_SHOW = "show";
    /**
     * Command string: place.
     */
    private static final String CMD_PLACE = "place";
    /**
     * Command string: move.
     */
    private static final String CMD_MOVE = "move";
    /**
     * Command string: flip.
     */
    private static final String CMD_FLIP = "flip";
    /**
     * Command string: block.
     */
    private static final String CMD_BLOCK = "block";
    /**
     * Command string: state.
     */
    private static final String CMD_STATE = "state";
    /**
     * Command string: debug.
     */
    private static final String CMD_DEBUG = "debug";
    /**
     * Error when only hand/yield/quit are currently allowed.
     */
    private static final String ERR_YIELD_RESTRICTED = "Only hand and yield are allowed right now.";
    /**
     * Regex for valid board field input (e.g. A1, g7).
     */
    private static final String SELECT_REGEX = "^[A-Ga-g][1-7]$";
    /**
     * Error message for an invalid field coordinate.
     */
    private static final String ERR_INVALID_FIELD = "Invalid field.";
    /**
     * Starting index for hand display numbering.
     */
    private static final int HAND_IDX_START = 1;
    /**
     * LP suffix shown in the state display.
     */
    private static final String LP_SUFFIX = "/8000 LP";
    /**
     * Deck-count suffix shown in the state display.
     */
    private static final String DC_SUFFIX = "/40";
    /**
     * Board-count suffix shown in the state display.
     */
    private static final String BC_SUFFIX = "/5";
    /**
     * Debug option: show AI hand.
     */
    private static final String DEBUG_OPT_HAND = "hand";
    /**
     * Debug option: show AI deck.
     */
    private static final String DEBUG_OPT_DECK = "deck";
    /**
     * Number of deck entries shown in the debug deck view.
     */
    private static final int DEBUG_DECK_LIMIT = 5;
    /**
     * Starting index for debug deck iteration.
     */
    private static final int LOOP_START = 0;
    /**
     * DC display label prefix.
     */
    private static final String DC_LABEL = "DC: ";
    /**
     * BC display label prefix.
     */
    private static final String BC_LABEL = "BC: ";
    /**
     * Hand index display open bracket.
     */
    private static final String HAND_OPEN = "[";
    /**
     * Hand index display close-bracket-and-space.
     */
    private static final String HAND_CLOSE = "] ";
    /**
     * Separator between ATK and DEF values in unit display.
     */
    private static final String STAT_SEP = "/";
    /**
     * Open parenthesis for stat display.
     */
    private static final String PAREN_OPEN = " (";
    /**
     * Close parenthesis for stat display.
     */
    private static final String PAREN_CLOSE = ")";
    /**
     * Debug hand header prefix.
     */
    private static final String DBG_HAND_HDR = "--- AI Hand (Team ";
    /**
     * Debug deck header.
     */
    private static final String DBG_DECK_HDR = "--- AI Deck (Top 5) ---";
    /**
     * Header/footer divider suffix.
     */
    private static final String HDR_SUFFIX = ") ---";
    /**
     * Separator between unit qualifier and role in debug output.
     */
    private static final String NAME_SEP = " ";
    /**
     * Error message for an unknown command.
     */
    private static final String ERR_UNKNOWN_CMD = "Unknown command.";
    /**
     * Error message for an invalid number of arguments.
     */
    private static final String ERR_INVALID_ARGS = "Invalid number of arguments.";
    /**
     * Error message for an invalid debug option.
     */
    private static final String ERR_INVALID_DEBUG = "Invalid debug option.";
    private final BoardRenderer renderer;
    private final GameState state;
    private final AiController ai;
    private final PlaceHandler placeHandler;
    private final MoveHandler moveHandler;
    private final TurnHandler turnHandler;
    private final FlipBlockHandler flipBlockHandler;
    /**
     * Constructs a new CommandHandler.
     *
     * @param renderer the board renderer
     * @param state the game state
     */
    public CommandHandler(BoardRenderer renderer, GameState state) {
        this.renderer = renderer;
        this.state = state;
        this.ai = new AiController(state, this);
        this.placeHandler = new PlaceHandler(state, renderer);
        this.moveHandler = new MoveHandler(state, renderer);
        this.turnHandler = new TurnHandler(state);
        this.flipBlockHandler = new FlipBlockHandler(state, renderer);
    }

    /**
     * Handles a single command line input.
     *
     * @param input the command string
     */
    public void handle(String input) {
        String[] tokens = input.trim().split(SPLIT_REGEX);
        if (tokens.length == EMPTY_LEN || tokens[CMD_IDX].isEmpty()) {
            return;
        }
        String cmd = tokens[CMD_IDX].toLowerCase();
        if (state.yieldRestricted() && !(cmd.equals(CMD_HAND) || cmd.equals(CMD_YIELD) || cmd.equals(CMD_QUIT))) {
            Output.error(ERR_YIELD_RESTRICTED);
            return;
        }
        dispatchCommand(cmd, tokens);
    }

    private void dispatchCommand(String cmd, String[] tokens) {
        switch (cmd) {
            case CMD_QUIT -> {
                if (checkExactArgs(tokens, ONE_TOKEN)) {
                    state.stop();
                }
            }
            case CMD_BOARD -> {
                if (checkExactArgs(tokens, ONE_TOKEN)) {
                    renderer.printBoard(state.board(), state.selected(), state.currentTeam());
                }
            }
            case CMD_SELECT ->
                handleSelect(tokens);
            case CMD_HAND -> {
                if (checkExactArgs(tokens, ONE_TOKEN)) {
                    handleHand();
                }
            }
            case CMD_SHOW -> {
                if (checkExactArgs(tokens, ONE_TOKEN)) {
                    GameUtils.printShow(state, true);
                }
            }
            case CMD_PLACE ->
                placeHandler.handlePlace(tokens);
            case CMD_MOVE ->
                moveHandler.handleMove(tokens);
            case CMD_FLIP -> {
                if (checkExactArgs(tokens, ONE_TOKEN)) {
                    flipBlockHandler.handleFlip();
                }
            }
            case CMD_BLOCK -> {
                if (checkExactArgs(tokens, ONE_TOKEN)) {
                    flipBlockHandler.handleBlock();
                }
            }
            case CMD_YIELD ->
                turnHandler.handleYield(tokens, ai);
            case CMD_STATE -> {
                if (checkExactArgs(tokens, ONE_TOKEN)) {
                    handleState();
                }
            }
            case CMD_DEBUG ->
                handleDebug(tokens);
            default ->
                Output.error(ERR_UNKNOWN_CMD);
        }
    }

    private boolean checkExactArgs(String[] tokens, int expected) {
        if (tokens.length != expected) {
            Output.error(ERR_INVALID_ARGS);
            return false;
        }
        return true;
    }

    private void handleSelect(String[] tokens) {
        if (!checkExactArgs(tokens, TWO_TOKENS)) {
            return;
        }

        if (!tokens[ARG_IDX].matches(SELECT_REGEX)) {
            Output.error(ERR_INVALID_FIELD);
            return;
        }

        Position p = Position.fromString(tokens[ARG_IDX]);
        if (p == null) {
            Output.error(ERR_INVALID_FIELD);
            return;
        }
        state.setSelected(p);
        renderer.printBoard(state.board(), state.selected(), state.currentTeam());
        GameUtils.printShow(state, true);
    }

    private void handleHand() {
        int idx = HAND_IDX_START;
        for (Unit u : state.currentHand()) {
            Output.printLine(HAND_OPEN + idx + HAND_CLOSE + GameUtils.unitName(u) + PAREN_OPEN + u.atk() + STAT_SEP
                    + u.def() + PAREN_CLOSE);
            idx++;
        }
    }

    private void handleState() {
        Output.printLine(GameUtils.padLine(state.team1Name(), state.team2Name()));
        Output.printLine(GameUtils.padLine(state.team1Lp() + LP_SUFFIX, state.team2Lp() + LP_SUFFIX));
        Output.printLine(GameUtils.padLine(DC_LABEL + state.team1Deck().size() + DC_SUFFIX,
                DC_LABEL + state.team2Deck().size() + DC_SUFFIX));
        Output.printLine(GameUtils.padLine(BC_LABEL + state.team1BoardCount() + BC_SUFFIX,
                BC_LABEL + state.team2BoardCount() + BC_SUFFIX));
        renderer.printBoard(state.board(), state.selected(), state.currentTeam());
        GameUtils.printShow(state, false);
    }

    private void handleDebug(String[] tokens) {
        if (!checkExactArgs(tokens, TWO_TOKENS)) {
            return;
        }
        if (DEBUG_OPT_HAND.equals(tokens[ARG_IDX])) {
            Output.printLine(DBG_HAND_HDR + state.team2Name() + HDR_SUFFIX);
            int idx = HAND_IDX_START;
            for (Unit u : state.team2Hand()) {
                Output.printLine(HAND_OPEN + idx + HAND_CLOSE + u.qualifier() + NAME_SEP + u.role()
                        + PAREN_OPEN + u.atk() + STAT_SEP + u.def() + PAREN_CLOSE);
                idx++;
            }
        } else if (DEBUG_OPT_DECK.equals(tokens[ARG_IDX])) {
            Output.printLine(DBG_DECK_HDR);
            for (int i = LOOP_START; i < Math.min(DEBUG_DECK_LIMIT, state.team2Deck().size()); i++) {
                Unit u = state.team2Deck().get(i);
                Output.printLine(u.qualifier() + NAME_SEP + u.role());
            }
        } else {
            Output.error(ERR_INVALID_DEBUG);
        }
    }

    /**
     * Executes an AI move.
     *
     * @param from the starting position
     * @param to the target position
     */
    public void aiMove(Position from, Position to) {
        state.setSelected(from);
        moveHandler.handleMove(new String[]{CMD_MOVE, to.toString()});
    }

    /**
     * Executes an AI placement.
     *
     * @param target the target position
     * @param handIndex the index in hand
     */
    public void aiPlace(Position target, int handIndex) {
        state.setSelected(target);
        placeHandler.handlePlace(new String[]{CMD_PLACE, String.valueOf(handIndex)});
    }

    /**
     * Executes an AI block.
     *
     * @param pos the position to block
     */
    public void aiBlock(Position pos) {
        state.setSelected(pos);
        flipBlockHandler.handleBlock();
    }

    /**
     * Executes an AI yield.
     *
     * @param idx the index to discard, or null
     */
    public void aiYield(Integer idx) {
        if (idx == null) {
            turnHandler.handleYield(new String[]{CMD_YIELD}, ai);
        } else {
            turnHandler.handleYield(new String[]{CMD_YIELD, String.valueOf(idx)}, ai);
        }
    }
}