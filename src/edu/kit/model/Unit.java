package edu.kit.model;

/**
 * Represents a unit definition with stats.
 *
 * @param qualifier the unit qualifier (e.g., "Farmer")
 * @param role the unit role (e.g., "King")
 * @param atk attack points
 * @param def defense points
 * @author uiumq
 */
public record Unit(String qualifier, String role, int atk, int def) {

    /**
     * Space separator between qualifier and role.
     */
    private static final String SPACE = " ";
    /**
     * Opening bracket and space for stat display.
     */
    private static final String STAT_OPEN = " (";
    /**
     * Separator between ATK and DEF values.
     */
    private static final String STAT_SEP = "/";
    /**
     * Closing bracket for stat display.
     */
    private static final String STAT_CLOSE = ")";

    @Override
    public String toString() {
        return qualifier + SPACE + role + STAT_OPEN + atk + STAT_SEP + def + STAT_CLOSE;
    }
}
