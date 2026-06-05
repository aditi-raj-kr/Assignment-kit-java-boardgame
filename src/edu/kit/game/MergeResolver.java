package edu.kit.game;

import edu.kit.model.Piece;
import edu.kit.model.Unit;

/**
 * Resolves the merging of two units into a stronger unit.
 *
 * @author uiumq
 */
public final class MergeResolver {

    /**
     * Separator between unit qualifier and role in display names.
     */
    private static final String NAME_SEP = " ";
    /**
     * Base unit for stat scaling (stats are multiples of this).
     */
    private static final int STAT_BASE = 100;
    /**
     * Zero remainder for divisibility and GCD termination checks.
     */
    private static final int ZERO_REMAINDER = 0;
    /**
     * Minimum value to qualify as a prime number.
     */
    private static final int PRIME_MIN = 2;
    /**
     * Even divisor used in the prime even-check.
     */
    private static final int EVEN_DIVISOR = 2;
    /**
     * Starting odd number for the prime iteration.
     */
    private static final int ODD_START = 3;
    /**
     * Step size (skip evens) in the prime iteration.
     */
    private static final int PRIME_STEP = 2;

    /**
     * Private constructor to prevent instantiation.
     */
    private MergeResolver() {
    }

    /**
     * Attempts to merge two pieces on the board.
     *
     * @param a the first piece
     * @param b the second piece
     * @return the result of the merge attempt
     */
    public static MergeResult merge(Piece a, Piece b) {
        if (a.isKing() || b.isKing()) {
            return MergeResult.incompatible();
        }

        Unit ua = a.unit();
        Unit ub = b.unit();

        String nameA = ua.qualifier() + NAME_SEP + ua.role();
        String nameB = ub.qualifier() + NAME_SEP + ub.role();
        if (nameA.equals(nameB)) {
            return MergeResult.incompatible();
        }

        Unit mergedUnit = resolveMergedUnit(ua, ub);
        if (mergedUnit == null) {
            return MergeResult.incompatible();
        }

        boolean revealed = a.isRevealed() && b.isRevealed();
        Piece mergedPiece = new Piece(mergedUnit, a.team(), false, revealed, false, false);
        return MergeResult.merged(mergedPiece);
    }

    /**
     * Determines the resulting unit if two units were to merge.
     *
     * @param a the first unit
     * @param b the second unit
     * @return the merged unit, or null if incompatible
     */
    public static Unit compatibleMergedUnit(Unit a, Unit b) {
        return resolveMergedUnit(a, b);
    }

    private static Unit resolveMergedUnit(Unit a, Unit b) {
        int atkA = a.atk();
        int defA = a.def();
        int atkB = b.atk();
        int defB = b.def();

        // Symbiosis: choose A and B such that ATK_A > ATK_B, then check cross-equality
        if (atkA > atkB && atkA == defB && atkB == defA) {
            return new Unit(mergedQualifier(a, b), b.role(), atkA, defB);
        }
        if (atkB > atkA && atkB == defA && atkA == defB) {
        // B is the "high-ATK" side in the spec's terminology
            return new Unit(mergedQualifier(a, b), b.role(), atkB, defA);
        }

        int gAtk = gcd(atkA, atkB);
        int gDef = gcd(defA, defB);
        int g3t = Math.max(gAtk, gDef);

        // Like-mindedness
        if (g3t > STAT_BASE) {
            return new Unit(mergedQualifier(a, b), b.role(), atkA + atkB - g3t, defA + defB - g3t);
        }

        // Prime compatibility
        if (g3t == STAT_BASE) {
            boolean atkPrime = isPrime(atkA / STAT_BASE) && isPrime(atkB / STAT_BASE);
            boolean defPrime = isPrime(defA / STAT_BASE) && isPrime(defB / STAT_BASE);
            if (atkPrime || defPrime) {
                return new Unit(mergedQualifier(a, b), b.role(), atkA + atkB, defA + defB);
            }
        }

        return null;
    }

    private static String mergedQualifier(Unit a, Unit b) {
        return b.qualifier() + NAME_SEP + a.qualifier();
    }

    private static int gcd(int x, int y) {
        int a = Math.abs(x);
        int b = Math.abs(y);
        while (b != ZERO_REMAINDER) {
            int t = a % b;
            a = b;
            b = t;
        }
        return a;
    }

    private static boolean isPrime(int n) {
        if (n < PRIME_MIN) {
            return false;
        }
        if (n % EVEN_DIVISOR == ZERO_REMAINDER) {
            return n == PRIME_MIN;
        }
        for (int i = ODD_START; i * i <= n; i += PRIME_STEP) {
            if (n % i == ZERO_REMAINDER) {
                return false;
            }
        }
        return true;
    }

    /**
     * Record to hold the result of a merge attempt.
     *
     * @param merged whether the merge was successful
     * @param piece the resulting piece, or null if not merged
     */
    public record MergeResult(boolean merged, Piece piece) {

        /**
         * Creates a successful merge result.
         *
         * @param piece the merged piece
         * @return the merge result
         */
        public static MergeResult merged(Piece piece) {
            return new MergeResult(true, piece);
        }

        /**
         * Creates a failed merge result (incompatible).
         *
         * @return the merge result
         */
        public static MergeResult incompatible() {
            return new MergeResult(false, null);
        }
    }
}