package edu.kit.io;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import edu.kit.exception.InputException;
import edu.kit.model.Unit;

/**
 * Utility class for loading game data from files.
 *
 * @author uiumq
 */
public final class FileLoader {

    /**
     * Error: units file is empty.
     */
    private static final String ERR_UNITS_EMPTY = "Units file is empty.";
    /**
     * Separator character between unit fields.
     */
    private static final String UNIT_SEP = ";";
    /**
     * Expected number of fields per unit entry.
     */
    private static final int UNIT_PARTS = 4;
    /**
     * Field index for unit qualifier.
     */
    private static final int IDX_QUAL = 0;
    /**
     * Field index for unit role.
     */
    private static final int IDX_ROLE = 1;
    /**
     * Field index for unit attack stat.
     */
    private static final int IDX_ATK = 2;
    /**
     * Field index for unit defense stat.
     */
    private static final int IDX_DEF = 3;
    /**
     * Error prefix for invalid unit format.
     */
    private static final String ERR_UNIT_FORMAT = "Invalid unit format: ";
    /**
     * Error: non-numeric unit stats.
     */
    private static final String ERR_UNIT_STATS = "Invalid number in unit stats.";
    /**
     * Error prefix for invalid deck number.
     */
    private static final String ERR_DECK_NUMBER = "Invalid deck number: ";

    private FileLoader() {
    }

    /**
     * Loads units from a file.
     *
     * @param path the file path
     * @return a list of loaded units
     * @throws IOException if an I/O error occurs
     * @throws InputException if the unit format is invalid
     */
    public static List<Unit> loadUnits(String path) throws IOException {
        List<String> lines = readAndPrint(path);
        if (lines.isEmpty()) {
            throw new InputException(ERR_UNITS_EMPTY);
        }
        List<Unit> units = new ArrayList<>();

        for (String line : lines) {
            if (line.isBlank()) {
                continue;
            }
// Format: Qualifier;Role;ATK;DEF
            String[] parts = line.split(UNIT_SEP);
            if (parts.length != UNIT_PARTS) {
                throw new InputException(ERR_UNIT_FORMAT + line);
            }

            String qual = parts[IDX_QUAL];
            String role = parts[IDX_ROLE];
            int atk;
            int def;
            try {
                atk = Integer.parseInt(parts[IDX_ATK]);
                def = Integer.parseInt(parts[IDX_DEF]);
            } catch (NumberFormatException e) {
                throw new InputException(ERR_UNIT_STATS);
            }

            units.add(new Unit(qual, role, atk, def));
        }
        return units;
    }

    /**
     * Loads a deck from a file.
     *
     * @param path the file path
     * @return a list of unit indices
     * @throws IOException if an I/O error occurs
     * @throws InputException if the deck format is invalid
     */
    public static List<Integer> loadDeck(String path) throws IOException {
        List<String> lines = readAndPrint(path);
        List<Integer> counts = new ArrayList<>();

        for (String line : lines) {
            if (line.isBlank()) {
                continue;
            }
            try {
                counts.add(Integer.parseInt(line.trim()));
            } catch (NumberFormatException e) {
                throw new InputException(ERR_DECK_NUMBER + line);
            }
        }
        return counts;
    }

    /**
     * Helper method to read a file and print its content.
     *
     * @param path the file path
     * @return the lines of the file
     * @throws IOException if an I/O error occurs
     */
    private static List<String> readAndPrint(String path) throws IOException {
        List<String> lines = Files.readAllLines(Path.of(path));
        for (String line : lines) {
            System.out.println(line);
        }
        return lines;
    }
}
