package edu.kit.exception;

/**
 * Thrown when the game is in an invalid state.
 *
 * @author uiumq
 */
public class GameStateException extends IllegalStateException {
    /**
     * Constructs a new GameStateException with the specified detail message.
     *
     * @param message the detail message explaining the state error
     */
    public GameStateException(String message) {
        super(message);
    }
}
