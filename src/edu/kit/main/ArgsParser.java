package edu.kit.main;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import edu.kit.exception.ArgsException;

/**
 * Parses command-line arguments for the game configuration.
 *
 * @author uiumq
 */
public final class ArgsParser {

    private static final Set<String> ALLOWED_KEYS = new HashSet<>(Set.of(
            "seed", "board", "units", "deck", "deck1", "deck2", "team1", "team2", "verbosity"));
    /**
     * Key for seed argument.
     */
    private static final String KEY_SEED = "seed";
    /**
     * Key for units argument.
     */
    private static final String KEY_UNITS = "units";
    /**
     * Key for board argument.
     */
    private static final String KEY_BOARD = "board";
    /**
     * Key for deck argument.
     */
    private static final String KEY_DECK = "deck";
    /**
     * Key for deck1 argument.
     */
    private static final String KEY_DECK1 = "deck1";
    /**
     * Key for deck2 argument.
     */
    private static final String KEY_DECK2 = "deck2";
    /**
     * Key for team1 argument.
     */
    private static final String KEY_TEAM1 = "team1";
    /**
     * Key for team2 argument.
     */
    private static final String KEY_TEAM2 = "team2";
    /**
     * Key for verbosity argument.
     */
    private static final String KEY_VERBOSITY = "verbosity";
    /**
     * Default verbosity mode.
     */
    private static final String DEFAULT_VERBOSITY = "all";
    /**
     * Default name for team 1.
     */
    private static final String DEFAULT_TEAM1 = "Player";
    /**
     * Default name for team 2.
     */
    private static final String DEFAULT_TEAM2 = "Enemy";
    /**
     * Separator between key and value in arguments.
     */
    private static final String KV_SEP = "=";
    /**
     * Split limit for key-value parsing.
     */
    private static final int KV_PARTS = 2;
    /**
     * Index of key in split result.
     */
    private static final int KEY_IDX = 0;
    /**
     * Index of value in split result.
     */
    private static final int VAL_IDX = 1;
    /**
     * Error: seed or units missing.
     */
    private static final String ERR_MISSING = "Missing required arguments: seed and units are required.";
    /**
     * Error: both deck and deck1/2 specified.
     */
    private static final String ERR_DECK_CONFLICT = "Use either deck or deck1+deck2, not both.";
    /**
     * Error: no deck specification provided.
     */
    private static final String ERR_DECK_REQUIRED = "You must specify deck or both deck1 and deck2.";
    /**
     * Error: invalid seed format.
     */
    private static final String ERR_INVALID_SEED = "Invalid seed. Must be an integer.";
    /**
     * Error: invalid argument format.
     */
    private static final String ERR_INVALID_FORMAT = "Invalid argument format. Expected key=value.";
    /**
     * Error prefix for unknown argument.
     */
    private static final String ERR_UNKNOWN_KEY = "Unknown argument: ";
    /**
     * Error prefix for duplicate argument.
     */
    private static final String ERR_DUPLICATE = "Duplicate argument: ";

    /**
     * Private constructor to prevent instantiation.
     */
    private ArgsParser() {
    }

    /**
     * Parses the provided command-line arguments into an Args record.
     *
     * @param args the command-line arguments
     * @return the parsed arguments
     * @throws ArgsException if required arguments are missing or invalid
     */
    public static Args parse(String[] args) throws ArgsException {
        Map<String, String> kv = parseArgs(args);

        if (!kv.containsKey(KEY_SEED) || !kv.containsKey(KEY_UNITS)) {
            throw new ArgsException(ERR_MISSING);
        }

        boolean hasDeck = kv.containsKey(KEY_DECK);
        boolean hasDeck1 = kv.containsKey(KEY_DECK1);
        boolean hasDeck2 = kv.containsKey(KEY_DECK2);
        if (hasDeck && (hasDeck1 || hasDeck2)) {
            throw new ArgsException(ERR_DECK_CONFLICT);
        }
        if (!hasDeck && !(hasDeck1 && hasDeck2)) {
            throw new ArgsException(ERR_DECK_REQUIRED);
        }

        String verbosity = kv.getOrDefault(KEY_VERBOSITY, DEFAULT_VERBOSITY).toLowerCase();

        long seed;
        try {
            seed = Long.parseLong(kv.get(KEY_SEED));
        } catch (NumberFormatException e) {
            throw new ArgsException(ERR_INVALID_SEED);
        }

        String team1 = kv.getOrDefault(KEY_TEAM1, DEFAULT_TEAM1);
        String team2 = kv.getOrDefault(KEY_TEAM2, DEFAULT_TEAM2);

        return new Args(
                seed,
                kv.get(KEY_UNITS),
                kv.get(KEY_BOARD),
                kv.get(KEY_DECK),
                kv.get(KEY_DECK1),
                kv.get(KEY_DECK2),
                team1,
                team2,
                verbosity);
    }

    /**
     * Parses the raw string array into a key-value map.
     *
     * @param args the raw arguments
     * @return a map of keys to values
     * @throws ArgsException if the format is invalid
     */
    private static Map<String, String> parseArgs(String[] args) throws ArgsException {
        Map<String, String> map = new HashMap<>();
        for (String arg : args) {
            if (arg == null || !arg.contains(KV_SEP)) {
                throw new ArgsException(ERR_INVALID_FORMAT);
            }
            String[] parts = arg.split(KV_SEP, KV_PARTS);
            if (parts.length != KV_PARTS || parts[KEY_IDX].isEmpty()) {
                throw new ArgsException(ERR_INVALID_FORMAT);
            }
            String key = parts[KEY_IDX].toLowerCase();
            String value = parts[VAL_IDX];

            if (!ALLOWED_KEYS.contains(key)) {
                throw new ArgsException(ERR_UNKNOWN_KEY + key);
            }
            if (map.containsKey(key)) {
                throw new ArgsException(ERR_DUPLICATE + key);
            }
            map.put(key, value);
        }
        return map;
    }

    /**
     * Record to hold the parsed arguments.
     *
     * @param seed the random seed
     * @param unitsPath path to units file
     * @param boardPath path to board file (optional)
     * @param deckPath path to single deck file
     * @param deck1Path path to deck 1 file
     * @param deck2Path path to deck 2 file
     * @param team1 name of team 1
     * @param team2 name of team 2
     * @param verbosity output verbosity
     */
    public record Args(
            long seed,
            String unitsPath,
            String boardPath,
            String deckPath,
            String deck1Path,
            String deck2Path,
            String team1,
            String team2,
            String verbosity) {
    }
}