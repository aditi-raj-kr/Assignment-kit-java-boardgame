package edu.kit.game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import edu.kit.main.ArgsParser;
import edu.kit.main.GameContext;
import edu.kit.main.GameLoader;
import edu.kit.model.Piece;
import edu.kit.model.Position;
import edu.kit.model.Unit;

/**
 * Handles the initial setup of the game state.
 *
 * @author uiumq
 */
public final class GameSetup {

    /**
     * Number of cards drawn to each hand at game start.
     */
    private static final int INITIAL_HAND = 4;
    /**
     * Number of cards drawn at the start of each turn.
     */
    private static final int TURN_DRAW = 1;
    /**
     * Team 1 identifier.
     */
    private static final int TEAM_1 = 1;
    /**
     * Team 2 identifier.
     */
    private static final int TEAM_2 = 2;
    /**
     * Qualifier of the Farmer King unit.
     */
    private static final String KING_QUALIFIER = "Farmer";
    /**
     * Role of the Farmer King unit.
     */
    private static final String KING_ROLE = "King";
    /**
     * Attack value of the Farmer King.
     */
    private static final int KING_ATK = 0;
    /**
     * Defense value of the Farmer King.
     */
    private static final int KING_DEF = 0;
    /**
     * Column of team 1's starting king position (D1).
     */
    private static final int KING1_COL = 3;
    /**
     * Row of team 1's starting king position (D1).
     */
    private static final int KING1_ROW = 0;
    /**
     * Column of team 2's starting king position (D7).
     */
    private static final int KING2_COL = 3;
    /**
     * Row of team 2's starting king position (D7).
     */
    private static final int KING2_ROW = 6;
    /**
     * Starting loop index.
     */
    private static final int LOOP_START = 0;
    /**
     * Index for removing from the front of the deck.
     */
    private static final int DECK_FRONT = 0;

    /**
     * Private constructor to prevent instantiation.
     */
    private GameSetup() {
    }

    /**
     * Sets up the game state with the provided arguments and loaded data.
     *
     * @param state the game state to populate
     * @param args the parsed command-line arguments
     * @param loaded the loaded game data
     */
    public static void setup(GameState state, ArgsParser.Args args, GameLoader.LoadResult loaded) {
        state.setTeamNames(args.team1(), args.team2());

        List<Unit> deck1 = buildDeck(loaded.units(), loaded.deckCounts1());
        List<Unit> deck2 = buildDeck(loaded.units(), loaded.deckCounts2());

        Collections.shuffle(deck1, GameContext.random());
        Collections.shuffle(deck2, GameContext.random());

        state.team1Deck().addAll(deck1);
        state.team2Deck().addAll(deck2);

        drawToHand(state.team1Deck(), state.team1Hand(), INITIAL_HAND);
        drawToHand(state.team2Deck(), state.team2Hand(), INITIAL_HAND);

        placeFarmerKings(state);
        state.setCurrentTeam(TEAM_1);

        drawToHand(state.team1Deck(), state.team1Hand(), TURN_DRAW);
        drawToHand(state.team2Deck(), state.team2Hand(), TURN_DRAW);
    }

    private static List<Unit> buildDeck(List<Unit> units, List<Integer> counts) {
        List<Unit> deck = new ArrayList<>();
        for (int i = LOOP_START; i < units.size(); i++) {
            int count = counts.get(i);
            for (int c = LOOP_START; c < count; c++) {
                deck.add(units.get(i));
            }
        }
        return deck;
    }

    private static void drawToHand(List<Unit> deck, List<Unit> hand, int n) {
        for (int i = LOOP_START; i < n && !deck.isEmpty(); i++) {
            hand.add(deck.remove(DECK_FRONT));
        }
    }

    private static void placeFarmerKings(GameState state) {
        Unit farmerKing = new Unit(KING_QUALIFIER, KING_ROLE, KING_ATK, KING_DEF);
        state.board().placePiece(new Position(KING1_COL, KING1_ROW), new Piece(farmerKing, TEAM_1, true, true, false, false)); // D1
        state.board().placePiece(new Position(KING2_COL, KING2_ROW), new Piece(farmerKing, TEAM_2, true, true, false, false)); // D7
    }
}