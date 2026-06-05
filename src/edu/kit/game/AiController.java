package edu.kit.game;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import edu.kit.handler.CommandHandler;
import edu.kit.main.GameContext;
import edu.kit.model.Piece;
import edu.kit.model.Position;
import edu.kit.model.Unit;

/**
 * Controls the AI opponent logic.
 *
 * @author uiumq
 */
public class AiController {
    private final GameState state;
    private final CommandHandler handler;
    /**
     * Constructs a new AiController.
     *
     * @param state the game state
     * @param handler the command handler
     */
    public AiController(GameState state, CommandHandler handler) {
        this.state = state;
        this.handler = handler;
    }
    /**
     * Executes the AI's turn.
     */
    public void runTurn() {
        if (!state.running() || state.currentTeam() != AiConstants.AI_TEAM) {
            return;
        }
        moveFarmerKing();
        if (!state.running()) {
            return;
        }
        placeUnit();
        if (!state.running()) {
            return;
        }
        moveUnits();
        if (!state.running()) {
            return;
        }
        discardIfNeeded();
        if (state.running()) {
            handler.aiYield(null);
        }
    }
    private void moveFarmerKing() {
        Position kingPos = state.farmerKingPosition(AiConstants.AI_TEAM);
        if (kingPos == null) {
            return;
        }
        List<MoveCandidate> candidates = new ArrayList<>();
        candidates.add(candidate(kingPos,
                new Position(kingPos.col(), kingPos.row() + AiConstants.STEP_DIST), AiConstants.DIR_UP));
        candidates.add(candidate(kingPos,
                new Position(kingPos.col() + AiConstants.STEP_DIST, kingPos.row()), AiConstants.DIR_RIGHT));
        candidates.add(candidate(kingPos,
                new Position(kingPos.col(), kingPos.row() - AiConstants.STEP_DIST), AiConstants.DIR_DOWN));
        candidates.add(candidate(kingPos,
                new Position(kingPos.col() - AiConstants.STEP_DIST, kingPos.row()), AiConstants.DIR_LEFT));
        candidates.add(candidate(kingPos, kingPos, AiConstants.DIR_EN_PLACE));

        int bestScore = Integer.MIN_VALUE;
        for (MoveCandidate c : candidates) {
            if (c.valid) {
                bestScore = Math.max(bestScore, c.score);
            }
        }
        executeKingMove(kingPos, candidates, bestScore);
    }
    private void executeKingMove(Position kingPos, List<MoveCandidate> candidates, int bestScore) {
        List<Integer> weights = new ArrayList<>();
        List<Position> bestPositions = new ArrayList<>();
        for (MoveCandidate c : candidates) {
            if (c.valid && c.score == bestScore) {
                bestPositions.add(c.to);
                weights.add(AiConstants.UNIFORM_WEIGHT);
            }
        }
        if (!bestPositions.isEmpty()) {
            int idx = AiConstants.IDX_UP;
            if (bestPositions.size() > AiConstants.UNIFORM_WEIGHT) {
                idx = Math.max(AiConstants.IDX_UP, weightedRandomIndex(weights));
            }
            handler.aiMove(kingPos, bestPositions.get(idx));
        }
    }
    private MoveCandidate candidate(Position from, Position to, String dir) {
        if (!state.board().isValid(to)) {
            return new MoveCandidate(to, false, Integer.MIN_VALUE);
        }
        Piece target = state.board().getPiece(to);
        if (target != null && target.team() != state.currentTeam()) {
            return new MoveCandidate(to, false, Integer.MIN_VALUE);
        }
        int distance = from.equals(to) ? AiConstants.STAY_DIST : AiConstants.STEP_DIST;
        int enemies = countAdjacent(to, AiConstants.DIRS_8, AiConstants.OPPONENT_BASE - state.currentTeam(), false);
        int fellows = countAdjacent(to, AiConstants.DIRS_8, state.currentTeam(), false);
        int fellowPresent = (target != null && target.team() == state.currentTeam()
                && !target.isKing()) ? AiConstants.STEP_DIST : AiConstants.STAY_DIST;
        int score = fellows - AiConstants.KING_ENEMY_WEIGHT * enemies
                - distance - AiConstants.KING_FELLOW_PENALTY * fellowPresent;
        return new MoveCandidate(to, true, score);
    }

    private void placeUnit() {
        if (state.placedThisTurn()) {
            return;
        }
        Position kingPos = state.farmerKingPosition(state.currentTeam());
        if (kingPos == null) {
            return;
        }
        List<Position> order = adjacentClockwise(kingPos);
        List<Position> targets = new ArrayList<>();
        List<Integer> scores = new ArrayList<>();
        Position enemyKing = state.farmerKingPosition(AiConstants.OPPONENT_BASE - state.currentTeam());
        for (Position p : order) {
            if (!state.board().isValid(p)) {
                continue;
            }
            Piece t = state.board().getPiece(p);
            if (t == null || (t.team() == state.currentTeam() && !t.isKing())) {
                int steps = manhattan(p, enemyKing);
                int enemies = countAdjacent(p, AiConstants.DIRS_4,
                        AiConstants.OPPONENT_BASE - state.currentTeam(), true);
                int fellows = countAdjacent(p, AiConstants.DIRS_4, state.currentTeam(), true);
                int score = -steps + AiConstants.PLACE_ENEMY_WEIGHT * enemies - fellows;
                targets.add(p);
                scores.add(score);
            }
        }
        finalizePlacement(targets, scores);
    }

    private void finalizePlacement(List<Position> targets, List<Integer> scores) {
        if (targets.isEmpty() || state.currentHand().isEmpty()) {
            return;
        }
        int best = Integer.MIN_VALUE;
        for (int s : scores) {
            best = Math.max(best, s);
        }
        List<Integer> weights = new ArrayList<>();
        List<Position> bestTargets = new ArrayList<>();
        for (int i = AiConstants.MIN_SCORE; i < targets.size(); i++) {
            if (scores.get(i) == best) {
                bestTargets.add(targets.get(i));
                weights.add(AiConstants.UNIFORM_WEIGHT);
            }
        }
        int fieldIdx = AiConstants.IDX_UP;
        if (bestTargets.size() > AiConstants.UNIFORM_WEIGHT) {
            fieldIdx = Math.max(AiConstants.IDX_UP, weightedRandomIndex(weights));
        }
        Position target = bestTargets.get(fieldIdx);
        List<Integer> atkWeights = atkWeights(state.currentHand());
        int handIndex = Math.max(AiConstants.IDX_UP, weightedRandomIndex(atkWeights));
        handler.aiPlace(target, handIndex + AiConstants.UNIFORM_WEIGHT);
    }

    private void moveUnits() {
        while (state.running()) {
            List<UnitMover> movers = collectMovers();
            if (movers.isEmpty()) {
                return;
            }
            movers.sort(Comparator.comparingInt((UnitMover m) -> m.totalScore).reversed());
            UnitMover chosen = movers.get(AiConstants.IDX_UP);
            if (!chosen.hasPositiveMove) {
                handler.aiBlock(chosen.position);
                continue;
            }
            executeUnitMove(chosen);
        }
    }

    private void executeUnitMove(UnitMover chosen) {
        int moveIdx = weightedRandomIndex(chosen.moveWeights());
        if (moveIdx < AiConstants.MIN_SCORE) {
            handler.aiBlock(chosen.position);
            return;
        }
        switch (moveIdx) {
            case AiConstants.IDX_UP ->
                handler.aiMove(chosen.position, chosen.up);
            case AiConstants.IDX_RIGHT ->
                handler.aiMove(chosen.position, chosen.right);
            case AiConstants.IDX_DOWN ->
                handler.aiMove(chosen.position, chosen.down);
            case AiConstants.IDX_LEFT ->
                handler.aiMove(chosen.position, chosen.left);
            case AiConstants.IDX_BLOCK ->
                handler.aiBlock(chosen.position);
            case AiConstants.IDX_STAY ->
                handler.aiMove(chosen.position, chosen.position);
            default ->
                handler.aiBlock(chosen.position);
        }
    }

    private List<UnitMover> collectMovers() {
        List<UnitMover> movers = new ArrayList<>();
        Position enemyKing = state.farmerKingPosition(AiConstants.OPPONENT_BASE - state.currentTeam());
        for (int c = AiConstants.BOARD_START; c < AiConstants.BOARD_SIZE; c++) {
            for (int r = AiConstants.BOARD_START; r < AiConstants.BOARD_SIZE; r++) {
                Position pos = new Position(c, r);
                Piece piece = state.board().getPiece(pos);
                if (piece != null && !piece.isKing() && piece.team() == state.currentTeam()
                        && !piece.hasMovedThisTurn()) {
                    movers.add(buildMover(piece, pos, enemyKing));
                }
            }
        }
        return movers;
    }

    private UnitMover buildMover(Piece piece, Position pos, Position enemyKing) {
        int atkA = piece.unit().atk();
        int defA = piece.unit().def();
        int atkStar = maxAlignedEnemyAttack(pos);
        Position up = new Position(pos.col(), pos.row() + AiConstants.STEP_DIST);
        Position right = new Position(pos.col() + AiConstants.STEP_DIST, pos.row());
        Position down = new Position(pos.col(), pos.row() - AiConstants.STEP_DIST);
        Position left = new Position(pos.col() - AiConstants.STEP_DIST, pos.row());
        int sUp = moveScore(piece, up, enemyKing, atkA, defA);
        int sRight = moveScore(piece, right, enemyKing, atkA, defA);
        int sDown = moveScore(piece, down, enemyKing, atkA, defA);
        int sLeft = moveScore(piece, left, enemyKing, atkA, defA);
        int sBlock = Math.max(AiConstants.MIN_BLOCK, (defA - atkStar) / AiConstants.STAT_DIV);
        int sStay = Math.max(AiConstants.MIN_SCORE, (atkA - atkStar) / AiConstants.STAT_DIV);
        int total = Math.max(AiConstants.MIN_SCORE, sUp) + Math.max(AiConstants.MIN_SCORE, sRight)
                + Math.max(AiConstants.MIN_SCORE, sDown) + Math.max(AiConstants.MIN_SCORE, sLeft)
                + Math.max(AiConstants.MIN_SCORE, sBlock) + Math.max(AiConstants.MIN_SCORE, sStay);
        return new UnitMover(pos, up, right, down, left, sUp, sRight, sDown, sLeft,
                sBlock, sStay, total, total > AiConstants.MIN_SCORE);
    }

    private int moveScore(Piece piece, Position target, Position enemyKing, int atkA, int defA) {
        if (!state.board().isValid(target)) {
            return AiConstants.MIN_SCORE;
        }
        Piece targetPiece = state.board().getPiece(target);
        if (targetPiece != null && targetPiece.team() == state.currentTeam()) {
            if (targetPiece.isKing()) {
                return AiConstants.MIN_SCORE;
            }
            MergeResolver.MergeResult merge = MergeResolver.merge(piece, targetPiece);
            if (merge.merged()) {
                return merge.piece().unit().atk() + merge.piece().unit().def() - atkA - defA;
            } else {
                return -targetPiece.unit().atk() - targetPiece.unit().def();
            }
        }
        if (targetPiece == null) {
            return AiConstants.MOVE_MULT * manhattan(target, enemyKing)
                    - countAdjacent(target, AiConstants.DIRS_4,
                            AiConstants.OPPONENT_BASE - state.currentTeam(), false);
        }
        if (targetPiece.isKing()) {
            return atkA;
        }
        if (!targetPiece.isRevealed()) {
            return atkA - AiConstants.UNREVEALED_PENALTY;
        }
        return targetPiece.isBlocking()
                ? atkA - targetPiece.unit().def()
                : AiConstants.ATK_MULT * (atkA - targetPiece.unit().atk());
    }

    private void discardIfNeeded() {
        if (state.currentHand().size() >= AiConstants.HAND_LIMIT) {
            List<Integer> weights = inverseWeights(state.currentHand());
            int idx = weightedRandomIndex(weights);
            handler.aiYield(idx < AiConstants.MIN_SCORE
                    ? AiConstants.UNIFORM_WEIGHT : idx + AiConstants.UNIFORM_WEIGHT);
        }
    }

    private int manhattan(Position a, Position b) {
        return Math.abs(a.col() - b.col()) + Math.abs(a.row() - b.row());
    }

    private int countAdjacent(Position p, int directions, int team, boolean includeKing) {
        int count = AiConstants.MIN_SCORE;
        int[][] deltas = directions == AiConstants.DIRS_8
                ? new int[][]{
                    {AiConstants.DELTA_ZERO, AiConstants.DELTA_PLUS}, {AiConstants.DELTA_PLUS, AiConstants.DELTA_PLUS},
                    {AiConstants.DELTA_PLUS, AiConstants.DELTA_ZERO}, {AiConstants.DELTA_PLUS, -AiConstants.DELTA_PLUS},
                    {AiConstants.DELTA_ZERO, -AiConstants.DELTA_PLUS}, {-AiConstants.DELTA_PLUS, -AiConstants.DELTA_PLUS},
                    {-AiConstants.DELTA_PLUS, AiConstants.DELTA_ZERO}, {-AiConstants.DELTA_PLUS, AiConstants.DELTA_PLUS}}
                : new int[][]{
                    {AiConstants.DELTA_ZERO, AiConstants.DELTA_PLUS}, {AiConstants.DELTA_PLUS, AiConstants.DELTA_ZERO},
                    {AiConstants.DELTA_ZERO, -AiConstants.DELTA_PLUS}, {-AiConstants.DELTA_PLUS, AiConstants.DELTA_ZERO}};
        for (int[] d : deltas) {
            Position n = new Position(p.col() + d[AiConstants.DELTA_ZERO], p.row() + d[AiConstants.DELTA_PLUS]);
            if (state.board().isValid(n)) {
                Piece pce = state.board().getPiece(n);
                if (pce != null && pce.team() == team && (includeKing || !pce.isKing())) {
                    count++;
                }
            }
        }
        return count;
    }

    private int maxAlignedEnemyAttack(Position pos) {
        int max = AiConstants.MIN_SCORE;
        int[][] dirs = new int[][]{
            {AiConstants.DELTA_ZERO, AiConstants.DELTA_PLUS}, {AiConstants.DELTA_PLUS, AiConstants.DELTA_ZERO},
            {AiConstants.DELTA_ZERO, -AiConstants.DELTA_PLUS}, {-AiConstants.DELTA_PLUS, AiConstants.DELTA_ZERO}};
        for (int[] d : dirs) {
            Position n = new Position(pos.col() + d[AiConstants.DELTA_ZERO],
                    pos.row() + d[AiConstants.DELTA_PLUS]);
            if (state.board().isValid(n)) {
                Piece p = state.board().getPiece(n);
                if (p != null && p.team() != state.currentTeam()) {
                    max = Math.max(max, p.unit().atk());
                }
            }
        }
        return max;
    }

    private List<Integer> atkWeights(List<Unit> hand) {
        List<Integer> weights = new ArrayList<>();
        for (Unit u : hand) {
            weights.add(Math.max(AiConstants.MIN_SCORE, u.atk()));
        }
        return weights;
    }

    private List<Integer> inverseWeights(List<Unit> hand) {
        int max = AiConstants.MIN_SCORE;
        for (Unit u : hand) {
            max = Math.max(max, u.atk() + u.def());
        }
        List<Integer> weights = new ArrayList<>();
        for (Unit u : hand) {
            weights.add(Math.max(AiConstants.MIN_SCORE, max - (u.atk() + u.def())));
        }
        return weights;
    }

    private int weightedRandomIndex(List<Integer> weights) {
        int total = AiConstants.MIN_SCORE;
        for (int w : weights) {
            total += Math.max(AiConstants.MIN_SCORE, w);
        }
        if (total <= AiConstants.MIN_SCORE) {
            return -AiConstants.UNIFORM_WEIGHT;
        }
        int r = GameContext.random().nextInt(AiConstants.UNIFORM_WEIGHT, total + AiConstants.UNIFORM_WEIGHT);
        int acc = AiConstants.MIN_SCORE;
        for (int i = AiConstants.MIN_SCORE; i < weights.size(); i++) {
            acc += Math.max(AiConstants.MIN_SCORE, weights.get(i));
            if (r <= acc) {
                return i;
            }
        }
        return -AiConstants.UNIFORM_WEIGHT;
    }

    private List<Position> adjacentClockwise(Position kp) {
        return List.of(
                new Position(kp.col(), kp.row() + AiConstants.STEP_DIST),
                new Position(kp.col() + AiConstants.STEP_DIST, kp.row() + AiConstants.STEP_DIST),
                new Position(kp.col() + AiConstants.STEP_DIST, kp.row()),
                new Position(kp.col() + AiConstants.STEP_DIST, kp.row() - AiConstants.STEP_DIST),
                new Position(kp.col(), kp.row() - AiConstants.STEP_DIST),
                new Position(kp.col() - AiConstants.STEP_DIST, kp.row() - AiConstants.STEP_DIST),
                new Position(kp.col() - AiConstants.STEP_DIST, kp.row()),
                new Position(kp.col() - AiConstants.STEP_DIST, kp.row() + AiConstants.STEP_DIST));
    }

    private record MoveCandidate(Position to, boolean valid, int score) {
    }

    private record UnitMover(Position position, Position up, Position right, Position down, Position left,
            int upScore, int rightScore, int downScore, int leftScore, int blockScore, int stayScore,
            int totalScore, boolean hasPositiveMove) {
        List<Integer> moveWeights() {
            return List.of(
                    Math.max(AiConstants.MIN_SCORE, upScore), Math.max(AiConstants.MIN_SCORE, rightScore),
                    Math.max(AiConstants.MIN_SCORE, downScore), Math.max(AiConstants.MIN_SCORE, leftScore),
                    Math.max(AiConstants.MIN_SCORE, blockScore), Math.max(AiConstants.MIN_SCORE, stayScore));
        }
    }
}