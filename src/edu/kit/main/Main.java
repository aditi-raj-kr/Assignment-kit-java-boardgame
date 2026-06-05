package edu.kit.main;

import java.io.IOException;
import java.util.Scanner;

import edu.kit.exception.ArgsException;
import edu.kit.game.GameSetup;
import edu.kit.game.GameState;
import edu.kit.handler.CommandHandler;
import edu.kit.io.BoardRenderer;
import edu.kit.io.Output;

/**
 * Main entry point for the application.
 *
 * @author uiumq
 */
public final class Main {

    /**
     * Maximum allowed length for a team name.
     */
    private static final int MAX_TEAM_NAME_LEN = 14;
    /**
     * Error: team name too long.
     */
    private static final String ERR_TEAM_NAME = "Team name cannot exceed 14 characters.";
    /**
     * Verbosity mode: all output.
     */
    private static final String VERBOSITY_ALL = "all";
    /**
     * Verbosity mode: compact output.
     */
    private static final String VERBOSITY_COMPACT = "compact";
    /**
     * Error: invalid verbosity value.
     */
    private static final String ERR_VERBOSITY = "Invalid verbosity. Use 'all' or 'compact'.";

    /**
     * Private constructor to prevent instantiation.
     */
    private Main() {
    }

    /**
     * Main method to start the game.
     *
     * @param args command line arguments
     */
    public static void main(String[] args) {
        ArgsParser.Args parsed;
        try {
            parsed = ArgsParser.parse(args);
        } catch (ArgsException e) {
            Output.error(e.getMessage());
            return;
        }

        GameContext.initialize(parsed.seed());

        try {
            GameLoader.LoadResult loaded = GameLoader.load(parsed);

            if (parsed.team1().length() > MAX_TEAM_NAME_LEN || parsed.team2().length() > MAX_TEAM_NAME_LEN) {
                Output.error(ERR_TEAM_NAME);
                return;
            }
            if (!parsed.verbosity().equals(VERBOSITY_ALL) && !parsed.verbosity().equals(VERBOSITY_COMPACT)) {
                Output.error(ERR_VERBOSITY);
                return;
            }

            Output.printHelp();

            BoardRenderer renderer = new BoardRenderer(loaded.customBoardSymbols(), loaded.compactMode());

            GameState state = new GameState();
            GameSetup.setup(state, parsed, loaded);
            CommandHandler handler = new CommandHandler(renderer, state);

            try (Scanner scanner = new Scanner(System.in)) {
                while (state.running() && scanner.hasNextLine()) {
                    String input = scanner.nextLine();
                    if (input.trim().isEmpty()) {
                        continue;
                    }
                    handler.handle(input);
                }
            }

        } catch (IOException e) {
            Output.error(e.getMessage());
        }
    }
}