package edu.kit.io;

/**
 * Utility class for handling console output.
 *
 * @author uiumq
 */
public final class Output {

    /**
     * Prefix for error messages.
     */
    private static final String ERR_PREFIX = "ERROR: ";
    /**
     * Help command listing text.
     */
    private static final String HELP_MSG = 
        "Use one of the following commands: select, board, move, flip, block, hand, place, show, yield, state, quit.";

    /**
     * Private constructor to prevent instantiation.
     */
    private Output() {
    }

    /**
     * Prints an error message to the console.
     *
     * @param message the error message
     */
    public static void error(String message) {
        System.out.println(ERR_PREFIX + message);
    }

    /**
     * Prints the help message listing available commands.
     */
    public static void printHelp() {
        System.out.println(HELP_MSG);
    }

    /**
     * Prints a line of text to the console.
     *
     * @param msg the message to print
     */
    public static void printLine(String msg) {
        System.out.println(msg);
    }
}