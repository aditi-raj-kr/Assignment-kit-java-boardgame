package edu.kit.game;

import edu.kit.io.Output;
import edu.kit.model.Piece;
import edu.kit.model.Position;
import edu.kit.model.Unit;

/**
 * Utility methods for game output formatting.
 *
 * @author uiumq
 */
public final class GameUtils {

    /**
     * Qualifier of the Farmer King unit.
     */
    private static final String KING_QUALIFIER = "Farmer";
    /**
     * Role of the Farmer King unit.
     */
    private static final String KING_ROLE = "King";
    /**
     * Display name of the Farmer King.
     */
    private static final String KING_DISPLAY = "Farmer King";
    /**
     * Separator between unit qualifier and role.
     */
    private static final String SPACE = " ";
    /**
     * Team 1 identifier.
     */
    private static final int TEAM_1 = 1;
    /**
     * Inner character width for padLine layout.
     */
    private static final int PAD_INNER_WIDTH = 29;
    /**
     * Minimum number of spaces between columns in padLine.
     */
    private static final int MIN_PAD_SPACES = 1;
    /**
     * Indentation prefix for padLine output.
     */
    private static final String PAD_INDENT = "  ";
    /**
     * Maximum delta for adjacent cells (1 step).
     */
    private static final int ADJ_DELTA = 1;
    /**
     * Zero distance used in orthogonal check.
     */
    private static final int ORTHO_ZERO = 0;
    /**
     * Single step sum used in orthogonal check.
     */
    private static final int ORTHO_STEP = 1;
    /**
     * Error message when no field is selected.
     */
    private static final String ERR_NO_FIELD = "No field selected.";
    /**
     * Label when no unit occupies a cell.
     */
    private static final String LABEL_NO_UNIT = "<no unit>";
    /**
     * Suffix appended to team name for Farmer King display.
     */
    private static final String KING_TEAM_SUFFIX = "'s Farmer King";
    /**
     * Prefix for an unrevealed unit's info display.
     */
    private static final String UNKNOWN_TEAM_PREFIX = "??? (Team ";
    /**
     * Closing bracket for team labels.
     */
    private static final String CLOSE_BRACKET = ")";
    /**
     * ATK display for an unrevealed unit.
     */
    private static final String UNKNOWN_ATK = "ATK: ???";
    /**
     * DEF display for an unrevealed unit.
     */
    private static final String UNKNOWN_DEF = "DEF: ???";
    /**
     * Opening segment of the team label in unit display.
     */
    private static final String TEAM_LABEL_OPEN = " (Team ";
    /**
     * ATK label prefix in unit display.
     */
    private static final String ATK_LABEL = "ATK: ";
    /**
     * DEF label prefix in unit display.
     */
    private static final String DEF_LABEL = "DEF: ";
    /**
     * Board dimension (number of columns and rows).
     */
    private static final int BOARD_SIZE = 7;
    /**
     * Starting index for board iteration.
     */
    private static final int BOARD_START = 0;
    /**
     * Zero threshold for damage and LP checks.
     */
    private static final int ZERO_THRESHOLD = 0;
    /**
     * Suffix for life-points-dropped-to-zero message.
     */
    private static final String LP_ZERO_SUFFIX = "'s life points dropped to 0!";
    /**
     * Suffix for win message.
     */
    private static final String WIN_SUFFIX = " wins!";

    /**
     * Private constructor to prevent instantiation.
     */
    private GameUtils() {
    }

    /**
     * Gets the display name of a unit.
     *
     * @param unit the unit
     * @return the display name
     */
    public static String unitName(Unit unit) {
        String qual = unit.qualifier();
        String role = unit.role();
        if (KING_QUALIFIER.equals(qual) && KING_ROLE.equals(role)) {
            return KING_DISPLAY;
        }
        return qual + SPACE + role;
    }

    /**
     * Gets the name of the team.
     *
     * @param state the game state
     * @param team the team ID
     * @return the team name
     */
    public static String teamName(GameState state, int team) {
        return team == TEAM_1 ? state.team1Name() : state.team2Name();
    }

    /**
     * Pads a line with spaces between left and right text.
     *
     * @param left the left text
     * @param right the right text
     * @return the padded line
     */
    public static String padLine(String left, String right) {
        int innerTotal = PAD_INNER_WIDTH; // 31 total minus 2 for the forced indentation
        int spaces = innerTotal - left.length() - right.length();
        if (spaces < MIN_PAD_SPACES) {
            spaces = MIN_PAD_SPACES;
        }
        return PAD_INDENT + left + SPACE.repeat(spaces) + right;
    }

    /**
     * Checks if two positions are adjacent or the same.
     *
     * @param a the first position
     * @param b the second position
     * @return true if adjacent or same
     */
    public static boolean isAdjacentOrSame(Position a, Position b) {
        int dc = Math.abs(a.col() - b.col());
        int dr = Math.abs(a.row() - b.row());
        return dc <= ADJ_DELTA && dr <= ADJ_DELTA;
    }

    /**
     * Checks if two positions are orthogonal steps or the same.
     *
     * @param a the first position
     * @param b the second position
     * @return true if orthogonal step or same
     */
    public static boolean isOrthogonalStepOrSame(Position a, Position b) {
        int dc = Math.abs(a.col() - b.col());
        int dr = Math.abs(a.row() - b.row());
        return (dc == ORTHO_ZERO && dr == ORTHO_ZERO) || (dc + dr == ORTHO_STEP);
    }

    /**
     * Prints the details of the selected piece.
     *
     * @param state the game state
     * @param errorIfNone whether to print an error if no piece is selected
     */
    public static void printShow(GameState state, boolean errorIfNone) {
        if (state.selected() == null) {
            if (errorIfNone) {
                Output.error(ERR_NO_FIELD);
            }
            return;
        }

        Piece piece = state.board().getPiece(state.selected());
        if (piece == null) {
            Output.printLine(LABEL_NO_UNIT);
            return;
        }

        if (piece.isKing()) {
            String teamName = piece.team() == TEAM_1 ? state.team1Name() : state.team2Name();
            Output.printLine(teamName + KING_TEAM_SUFFIX);
            return;
        }

        if (piece.team() != state.currentTeam() && !piece.isRevealed()) {
            Output.printLine(UNKNOWN_TEAM_PREFIX + state.otherTeamName() + CLOSE_BRACKET);
            Output.printLine(UNKNOWN_ATK);
            Output.printLine(UNKNOWN_DEF);
            return;
        }

        Unit u = piece.unit();
        String unitTeamName = piece.team() == TEAM_1 ? state.team1Name() : state.team2Name();
        Output.printLine(u.qualifier() + SPACE + u.role() + TEAM_LABEL_OPEN + unitTeamName + CLOSE_BRACKET);
        Output.printLine(ATK_LABEL + u.atk());
        Output.printLine(DEF_LABEL + u.def());
    }

    /**
     * Resets the moved flag for all pieces on the board.
     *
     * @param state the game state
     */
    public static void resetMovedFlags(GameState state) {
        for (int c = BOARD_START; c < BOARD_SIZE; c++) {
            for (int r = BOARD_START; r < BOARD_SIZE; r++) {
                Piece piece = state.board().getPiece(new Position(c, r));
                if (piece != null) {
                    piece.setMovedThisTurn(false);
                }
            }
        }
    }

    /**
     * Applies damage from a duel to the respective teams.
     *
     * @param state the game state
     * @param duel the duel result
     * @param attackerTeam the attacker's team ID
     * @param defenderTeam the defender's team ID
     */
    public static void applyDuelDamage(GameState state, DuelResolver.DuelResult duel, int attackerTeam, int defenderTeam) {
        if (duel.damageToDefenderTeam() > ZERO_THRESHOLD) {
            if (defenderTeam == TEAM_1) {
                state.setTeam1Lp(state.team1Lp() - duel.damageToDefenderTeam());
            } else {
                state.setTeam2Lp(state.team2Lp() - duel.damageToDefenderTeam());
            }
        }
        if (duel.damageToAttackerTeam() > ZERO_THRESHOLD) {
            if (attackerTeam == TEAM_1) {
                state.setTeam1Lp(state.team1Lp() - duel.damageToAttackerTeam());
            } else {
                state.setTeam2Lp(state.team2Lp() - duel.damageToAttackerTeam());
            }
        }
    }

    /**
     * Checks if any team has lost due to zero life points.
     *
     * @param state the game state
     */
    public static void checkLifePoints(GameState state) {
        if (state.team1Lp() <= ZERO_THRESHOLD) {
            Output.printLine(state.team1Name() + LP_ZERO_SUFFIX);
            Output.printLine(state.team2Name() + WIN_SUFFIX);
            state.stop();
            return;
        }
        if (state.team2Lp() <= ZERO_THRESHOLD) {
            Output.printLine(state.team2Name() + LP_ZERO_SUFFIX);
            Output.printLine(state.team1Name() + WIN_SUFFIX);
            state.stop();
        }
    }
}