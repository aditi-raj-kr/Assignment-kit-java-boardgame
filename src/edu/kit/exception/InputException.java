package edu.kit.exception;

import java.io.IOException;

/**
 * Thrown when there is an error reading or parsing input files (such as unit definitions or deck files).
 *
 * @author uiumq
 */
public class InputException extends IOException {
    /**
     * Constructs a new InputException with the specified detail message.
     *
     * @param message the detail message explaining the input error
     */
    public InputException(String message) {
        super(message);
    }
}
