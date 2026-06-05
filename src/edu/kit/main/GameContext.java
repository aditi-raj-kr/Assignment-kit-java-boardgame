package edu.kit.main;

import java.util.Random;

import edu.kit.exception.GameStateException;

/**
 * Manages the global game context, specifically the random number generator.
 *
 * @author uiumq
 */
public final class GameContext {

    /**
     * Error message when the context has not been initialized.
     */
    private static final String ERR_NOT_INIT = "GameContext not initialized!";
    private static Random randomInstance;

    /**
     * Private constructor to prevent instantiation.
     */
    private GameContext() {
    }

    /**
     * Initializes the random number generator with the specified seed.
     *
     * @param seed the seed for the random number generator
     */
    public static void initialize(long seed) {
        randomInstance = new Random(seed);
    }

    /**
     * Returns the shared random number generator instance.
     *
     * @return the random instance
     * @throws GameStateException if the context has not been initialized
     */
    public static Random random() {
        if (randomInstance == null) {
            throw new GameStateException(ERR_NOT_INIT);
        }
        return randomInstance;
    }
}