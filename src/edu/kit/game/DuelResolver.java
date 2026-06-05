package edu.kit.game;

import edu.kit.model.Piece;

/**
 * Resolves duels between two pieces.
 *
 * @author uiumq
 */
public final class DuelResolver {

    /**
     * Private constructor to prevent instantiation.
     */
    private DuelResolver() {
    }

    /**
     * Resolves a duel between an attacker and a defender.
     *
     * @param attacker the attacking piece
     * @param defender the defending piece
     * @return the result of the duel
     */
    public static DuelResult resolve(Piece attacker, Piece defender) {
        if (defender.isKing()) {
            int damage = attacker.unit().atk();
            return DuelResult.attackOnKing(damage);
        }

        int atkA = attacker.unit().atk();
        int atkB = defender.unit().atk();
        int defB = defender.unit().def();

        if (defender.isBlocking()) {
            if (atkA > defB) {
                return DuelResult.attackerWins();
            }
            if (atkA < defB) {
                return DuelResult.attackerTakesDamage(defB - atkA);
            }
            return DuelResult.noEffect();
        }

        if (atkA > atkB) {
            return DuelResult.attackerWinsWithDamage(atkA - atkB);
        }
        if (atkA < atkB) {
            return DuelResult.defenderWinsWithDamage(atkB - atkA);
        }
        return DuelResult.bothRemoved();
    }

    /**
     * Represents the outcome of a duel.
     */
    public enum Outcome {
        /**
         * The attacker wins.
         */
        ATTACKER_WINS,
        /**
         * The defender wins.
         */
        DEFENDER_WINS,
        /**
         * Both units are removed.
         */
        BOTH_REMOVED,
        /**
         * Attack on the King.
         */
        ATTACK_KING,
        /**
         * No effect (e.g. blocking).
         */
        NO_EFFECT
    }

    /**
     * Record to hold the detailed result of a duel.
     *
     * @param outcome the outcome type
     * @param damageToDefenderTeam damage dealt to the defender's team
     * @param damageToAttackerTeam damage dealt to the attacker's team
     */
    public record DuelResult(Outcome outcome, int damageToDefenderTeam, int damageToAttackerTeam) {

        /**
         * Damage value indicating no damage is dealt to a team.
         */
        private static final int NO_DAMAGE = 0;

        /**
         * Creates a result where the attacker wins with no damage to teams.
         *
         * @return the duel result
         */
        public static DuelResult attackerWins() {
            return new DuelResult(Outcome.ATTACKER_WINS, NO_DAMAGE, NO_DAMAGE);
        }

        /**
         * Creates a result where the attacker wins and deals damage.
         *
         * @param damage the damage dealt to the defender's team
         * @return the duel result
         */
        public static DuelResult attackerWinsWithDamage(int damage) {
            return new DuelResult(Outcome.ATTACKER_WINS, damage, NO_DAMAGE);
        }

        /**
         * Creates a result where the defender wins and deals damage.
         *
         * @param damage the damage dealt to the attacker's team
         * @return the duel result
         */
        public static DuelResult defenderWinsWithDamage(int damage) {
            return new DuelResult(Outcome.DEFENDER_WINS, NO_DAMAGE, damage);
        }

        /**
         * Creates a result where the attacker takes damage but no unit is
         * removed (blocked).
         *
         * @param damage the damage dealt to the attacker's team
         * @return the duel result
         */
        public static DuelResult attackerTakesDamage(int damage) {
            return new DuelResult(Outcome.NO_EFFECT, NO_DAMAGE, damage);
        }

        /**
         * Creates a result for an attack on a King.
         *
         * @param damage the damage dealt to the King's team
         * @return the duel result
         */
        public static DuelResult attackOnKing(int damage) {
            return new DuelResult(Outcome.ATTACK_KING, damage, NO_DAMAGE);
        }

        /**
         * Creates a result where both units are removed.
         *
         * @return the duel result
         */
        public static DuelResult bothRemoved() {
            return new DuelResult(Outcome.BOTH_REMOVED, NO_DAMAGE, NO_DAMAGE);
        }

        /**
         * Creates a result with no effect.
         *
         * @return the duel result
         */
        public static DuelResult noEffect() {
            return new DuelResult(Outcome.NO_EFFECT, NO_DAMAGE, NO_DAMAGE);
        }
    }
}