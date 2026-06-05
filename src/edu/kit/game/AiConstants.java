package edu.kit.game;

/**
 * Shared constants for the AI controller logic.
 *
 * @author uiumq
 */
final class AiConstants {

    /**
     * The AI's team ID.
     */
    static final int AI_TEAM = 2;
    /**
     * Base for computing opponent's team: opponent = OPPONENT_BASE -
     * currentTeam.
     */
    static final int OPPONENT_BASE = 3;
    /**
     * Board dimension (width and height).
     */
    static final int BOARD_SIZE = 7;
    /**
     * First index for board iteration.
     */
    static final int BOARD_START = 0;
    /**
     * Number of orthogonal (4-directional) neighbours.
     */
    static final int DIRS_4 = 4;
    /**
     * Number of all-direction (8-directional) neighbours.
     */
    static final int DIRS_8 = 8;
    /**
     * Maximum hand size before a discard is required.
     */
    static final int HAND_LIMIT = 5;
    /**
     * Uniform weight of 1 for tie-breaking.
     */
    static final int UNIFORM_WEIGHT = 1;
    /**
     * Minimum score/weight floor (used with Math.max).
     */
    static final int MIN_SCORE = 0;
    /**
     * Distance when king stays in place (EN PLACE).
     */
    static final int STAY_DIST = 0;
    /**
     * Distance for a single king step.
     */
    static final int STEP_DIST = 1;
    /**
     * Weight of enemy adjacency in king-move score.
     */
    static final int KING_ENEMY_WEIGHT = 2;
    /**
     * Penalty for moving to a cell already occupied by a fellow.
     */
    static final int KING_FELLOW_PENALTY = 3;
    /**
     * Weight of enemy adjacency in placement score.
     */
    static final int PLACE_ENEMY_WEIGHT = 2;
    /**
     * Multiplier for Manhattan distance in unit-move score.
     */
    static final int MOVE_MULT = 10;
    /**
     * Score penalty for attacking an unrevealed unit.
     */
    static final int UNREVEALED_PENALTY = 500;
    /**
     * Multiplier for a clean (non-blocking) attack score.
     */
    static final int ATK_MULT = 2;
    /**
     * Divisor converting raw ATK/DEF to score units.
     */
    static final int STAT_DIV = 100;
    /**
     * Minimum block score (guarantees a positive result).
     */
    static final int MIN_BLOCK = 1;
    /**
     * Switch index for the UP move.
     */
    static final int IDX_UP = 0;
    /**
     * Switch index for the RIGHT move.
     */
    static final int IDX_RIGHT = 1;
    /**
     * Switch index for the DOWN move.
     */
    static final int IDX_DOWN = 2;
    /**
     * Switch index for the LEFT move.
     */
    static final int IDX_LEFT = 3;
    /**
     * Switch index for the BLOCK action.
     */
    static final int IDX_BLOCK = 4;
    /**
     * Switch index for the STAY (EN PLACE) action.
     */
    static final int IDX_STAY = 5;
    /**
     * Direction label: upward.
     */
    static final String DIR_UP = "UP";
    /**
     * Direction label: rightward.
     */
    static final String DIR_RIGHT = "RIGHT";
    /**
     * Direction label: downward.
     */
    static final String DIR_DOWN = "DOWN";
    /**
     * Direction label: leftward.
     */
    static final String DIR_LEFT = "LEFT";
    /**
     * Direction label: stay in place.
     */
    static final String DIR_EN_PLACE = "EN PLACE";
    /**
     * Zero component in a direction delta vector.
     */
    static final int DELTA_ZERO = 0;
    /**
     * Positive (+1) component in a direction delta vector.
     */
    static final int DELTA_PLUS = 1;

    private AiConstants() {
    }
}
