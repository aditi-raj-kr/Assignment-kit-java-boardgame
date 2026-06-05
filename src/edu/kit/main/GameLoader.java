package edu.kit.main;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import edu.kit.exception.InputException;
import edu.kit.io.FileLoader;
import edu.kit.model.Unit;

/**
 * Handles the loading of game resources such as the board, units, and decks.
 *
 * @author uiumq
 */
public final class GameLoader {

    /**
     * Expected length of board symbols string.
     */
    private static final int BOARD_SYMS_LEN = 29;
    /**
     * Maximum number of unit definitions.
     */
    private static final int MAX_UNITS = 80;
    /**
     * Required total deck count.
     */
    private static final int DECK_TOTAL = 40;
    /**
     * Zero constant for comparisons and indexing.
     */
    private static final int ZERO = 0;
    /**
     * Label for single deck.
     */
    private static final String DECK_LABEL = "deck";
    /**
     * Label for team 1 deck.
     */
    private static final String DECK1_LABEL = "deck1";
    /**
     * Label for team 2 deck.
     */
    private static final String DECK2_LABEL = "deck2";
    /**
     * Compact verbosity mode name.
     */
    private static final String VERBOSITY_COMPACT = "compact";
    /**
     * Error: board file is empty.
     */
    private static final String ERR_BOARD_EMPTY = "Board file is empty.";
    /**
     * Error: board file has wrong number of characters.
     */
    private static final String ERR_BOARD_LEN = "Board file must contain exactly 29 characters.";
    /**
     * Error: too many units defined.
     */
    private static final String ERR_MAX_UNITS = "Too many units defined. Maximum is 80.";
    /**
     * Error prefix for invalid deck.
     */
    private static final String ERR_DECK_PREFIX = "Invalid ";
    /**
     * Error connector for expected line count.
     */
    private static final String ERR_DECK_EXPECTED = ": expected ";
    /**
     * Error connector for actual line count.
     */
    private static final String ERR_DECK_GOT = " lines but got ";
    /**
     * Error suffix for negative count.
     */
    private static final String ERR_DECK_NEG = ": negative count";
    /**
     * Error connector for wrong total.
     */
    private static final String ERR_DECK_TOTAL = ": total count must be 40 but was ";

    private GameLoader() {
    }

    /**
     * Loads the game configuration based on the parsed arguments.
     *
     * @param parsed the parsed command-line arguments
     * @return the result containing loaded game data
     * @throws IOException if an I/O error occurs during loading
     * @throws InputException if the input data is invalid
     */
    public static LoadResult load(ArgsParser.Args parsed) throws IOException {
// 1. Process Board FIRST (Strict Table A.1 Order)
        String customBoardSymbols = null;
        if (parsed.boardPath() != null) {
            List<String> lines = Files.readAllLines(Path.of(parsed.boardPath()),
                    java.nio.charset.StandardCharsets.UTF_8);
            for (String l : lines) {
                System.out.println(l);
            }

            if (lines.isEmpty()) {
                throw new InputException(ERR_BOARD_EMPTY);
            }

            customBoardSymbols = lines.get(ZERO).trim();
            if (customBoardSymbols.length() != BOARD_SYMS_LEN) {
                throw new InputException(ERR_BOARD_LEN);
            }
        }

// 2. Process Units SECOND
        List<Unit> units = FileLoader.loadUnits(parsed.unitsPath());
        int unitCount = units.size();

        if (unitCount > MAX_UNITS) {
            throw new InputException(ERR_MAX_UNITS);
        }

// 3. Process Decks THIRD
        List<Integer> counts1;
        List<Integer> counts2;

        if (parsed.deckPath() != null) {
            List<Integer> counts = FileLoader.loadDeck(parsed.deckPath());
            validateDeck(counts, unitCount, DECK_LABEL);
            counts1 = counts;
            counts2 = counts;
        } else {
            counts1 = FileLoader.loadDeck(parsed.deck1Path());
            validateDeck(counts1, unitCount, DECK1_LABEL);

            counts2 = FileLoader.loadDeck(parsed.deck2Path());
            validateDeck(counts2, unitCount, DECK2_LABEL);
        }

        boolean compactMode = VERBOSITY_COMPACT.equals(parsed.verbosity());
        return new LoadResult(units, counts1, counts2, customBoardSymbols, compactMode);
    }

    private static void validateDeck(List<Integer> counts, int unitCount, String deckLabel) throws InputException {
        if (counts.size() != unitCount) {
            throw new InputException(
                    ERR_DECK_PREFIX + deckLabel + ERR_DECK_EXPECTED + unitCount + ERR_DECK_GOT + counts.size());
        }

        int total = ZERO;
        for (Integer c : counts) {
            if (c == null || c < ZERO) {
                throw new InputException(ERR_DECK_PREFIX + deckLabel + ERR_DECK_NEG);
            }
            total += c;
        }

        if (total != DECK_TOTAL) {
            throw new InputException(
                    ERR_DECK_PREFIX + deckLabel + ERR_DECK_TOTAL + total);
        }
    }

    /**
     * Record to hold the result of the game loading process.
     *
     * @param units the list of available units
     * @param deckCounts1 the deck configuration for team 1
     * @param deckCounts2 the deck configuration for team 2
     * @param customBoardSymbols the custom symbols for the board (if any)
     * @param compactMode whether compact output mode is enabled
     */
    public record LoadResult(
            List<Unit> units,
            List<Integer> deckCounts1,
            List<Integer> deckCounts2,
            String customBoardSymbols,
            boolean compactMode) {
    }
}