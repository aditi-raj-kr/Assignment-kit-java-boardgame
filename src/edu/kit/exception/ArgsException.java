package edu.kit.exception;

/**
 * Thrown when the command-line arguments provided to the application are invalid or missing.
 *
 * @author uiumq
 */
public class ArgsException extends Exception {

    /**
     * Constructs a new ArgsException with the specified detail message.
     *
     * @param message the detail message explaining why the arguments are invalid
     */
    public ArgsException(String message) {
        super(message);
    }
}