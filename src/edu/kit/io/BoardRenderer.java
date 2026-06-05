package edu.kit.io;

import edu.kit.model.Board;
import edu.kit.model.Piece;
import edu.kit.model.Position;

/**
 * Renders the game board to the console.
 *
 * @author uiumq
 */
public class BoardRenderer {
    private static final String STD_SYMBOLS = "++" + "++" + "+++" + "+" + "-" + "|" + "+"
            + "####" + "##" + "##" + "##" + "##" + "=" + "N" + "####";
    private static final String TWO_SPACE = "  ";
    private static final String THREE_SPACE = "   ";
    private static final char SPACE_CH = ' ';
    private static final int SYMBOLS_LEN = 29;
    private static final int MAX_ROW_IDX = 6;
    private static final int MIN_IDX = 0;
    private static final int BOARD_SIZE = 7;
    private static final int OFFSET = 1;
    private static final String ROW_SEP = " ";
    private static final String COL_HEADER = "    A   B   C   D   E   F   G";
    private static final int TEAM_1 = 1;
    private static final char SYM_T1_KING = 'X';
    private static final char SYM_T2_KING = 'Y';
    private static final char SYM_T1_UNIT = 'x';
    private static final char SYM_T2_UNIT = 'y';
    private static final char SYM_ACTIVE = '*';
    private static final char SYM_BLOCKING = 'b';
    private static final int SYM_CORNER_TL = 0;
    private static final int SYM_CORNER_TR = 1;
    private static final int SYM_CORNER_BL = 2;
    private static final int SYM_CORNER_BR = 3;
    private static final int SYM_TEE_TOP = 4;
    private static final int SYM_TEE_RIGHT = 5;
    private static final int SYM_TEE_BOT = 6;
    private static final int SYM_TEE_LEFT = 7;
    private static final int SYM_HLINE = 8;
    private static final int SYM_VLINE = 9;
    private static final int SYM_CROSS = 10;
    private static final int SYM_SEL_CORNER_TL = 11;
    private static final int SYM_SEL_CORNER_TR = 12;
    private static final int SYM_SEL_CORNER_BL = 13;
    private static final int SYM_SEL_CORNER_BR = 14;
    private static final int SYM_SEL_TEE_TOP_BL = 15;
    private static final int SYM_SEL_TEE_TOP_BR = 16;
    private static final int SYM_SEL_TEE_RIGHT_TL = 17;
    private static final int SYM_SEL_TEE_RIGHT_BL = 18;
    private static final int SYM_SEL_TEE_BOT_TL = 19;
    private static final int SYM_SEL_TEE_BOT_TR = 20;
    private static final int SYM_SEL_TEE_LEFT_TR = 21;
    private static final int SYM_SEL_TEE_LEFT_BR = 22;
    private static final int SYM_SEL_HLINE = 23;
    private static final int SYM_SEL_VLINE = 24;
    private static final int SYM_SEL_CROSS_TL = 25;
    private static final int SYM_SEL_CROSS_TR = 26;
    private static final int SYM_SEL_CROSS_BL = 27;
    private static final int SYM_SEL_CROSS_BR = 28;

    private final String symbols;
    private final boolean compactMode;

    /**
     * Constructs a new BoardRenderer.
     *
     * @param customSymbols custom symbols string (optional)
     * @param compactMode whether to use compact mode
     */
    public BoardRenderer(String customSymbols, boolean compactMode) {
        this.compactMode = compactMode;
        this.symbols = (customSymbols != null && customSymbols.length() == SYMBOLS_LEN)
                ? customSymbols
                : STD_SYMBOLS;
    }

    /**
     * Gets the symbol at the specified index.
     *
     * @param index the index
     * @return the symbol character
     */
    private char getSym(int index) {
        return symbols.charAt(index);
    }

    /**
     * Prints the board state.
     *
     * @param board the game board
     * @param selected the currently selected position
     * @param currentTeam the current team ID
     */
    public void printBoard(Board board, Position selected, int currentTeam) {
        for (int r = MAX_ROW_IDX; r >= MIN_IDX; r--) {
            if (!shouldSkipLine(r + OFFSET, selected)) {
                printSeparatorLine(r + OFFSET, selected);
            }
            printContentLine(r, board, selected, currentTeam);
        }
        if (!shouldSkipLine(MIN_IDX, selected)) {
            printSeparatorLine(MIN_IDX, selected);
        }
        System.out.println(COL_HEADER);
    }

    /**
     * Checks if a line should be skipped in compact mode.
     *
     * @param rowAboveIndex the row index above
     * @param sel the selected position
     * @return true if the line should be skipped
     */
    private boolean shouldSkipLine(int rowAboveIndex, Position sel) {
        if (compactMode) {
            return true;
        }
        return false;
    }

    /**
     * Prints a separator line.
     *
     * @param r the row index
     * @param sel the selected position
     */
    private void printSeparatorLine(int r, Position sel) {
        System.out.print(TWO_SPACE);
        for (int c = MIN_IDX; c <= BOARD_SIZE; c++) {
            System.out.print(getCornerSymbol(c, r, sel));

            if (c < BOARD_SIZE) {
// Horizontal line is selected if the field ABOVE (r) or BELOW (r-1) is selected
                boolean isTopBorderOfSel = (sel != null && sel.col() == c && sel.row() == r - OFFSET);
                boolean isBotBorderOfSel = (sel != null && sel.col() == c && sel.row() == r);
                char hSym = (isTopBorderOfSel || isBotBorderOfSel) ? getSym(SYM_SEL_HLINE) : getSym(SYM_HLINE);
                System.out.print("" + hSym + hSym + hSym);
            }
        }
        System.out.println();
    }

    /**
     * Prints a content line with pieces.
     *
     * @param r the row index
     * @param board the game board
     * @param sel the selected position
     * @param currentTeam the current team ID
     */
    private void printContentLine(int r, Board board, Position sel, int currentTeam) {
        System.out.print((r + OFFSET) + ROW_SEP);
        for (int c = MIN_IDX; c <= BOARD_SIZE; c++) {
            boolean isLeftBorderOfSel = (sel != null && sel.col() == c && sel.row() == r);
            boolean isRightBorderOfSel = (sel != null && sel.col() == c - OFFSET && sel.row() == r);
            char vSym = (isLeftBorderOfSel || isRightBorderOfSel) ? getSym(SYM_SEL_VLINE) : getSym(SYM_VLINE);
            System.out.print(vSym);

            if (c < BOARD_SIZE) {
                Piece piece = board.getPiece(new Position(c, r));
                if (piece == null) {
                    System.out.print(THREE_SPACE);
                } else {
                    char symbol;
                    if (piece.isKing()) {
                        symbol = piece.team() == TEAM_1 ? SYM_T1_KING : SYM_T2_KING;
                    } else {
                        symbol = piece.team() == TEAM_1 ? SYM_T1_UNIT : SYM_T2_UNIT;
                    }

                    char left = (piece.team() == currentTeam && !piece.hasMovedThisTurn()) ? SYM_ACTIVE : SPACE_CH;
                    char right = piece.isBlocking() ? SYM_BLOCKING : SPACE_CH;
                    System.out.print("" + left + symbol + right);
                }
            }
        }
        System.out.println();
    }

    /**
     * Gets the corner symbol for a specific intersection.
     *
     * @param c the column index
     * @param r the row index
     * @param sel the selected position
     * @return the corner symbol
     */
    private char getCornerSymbol(int c, int r, Position sel) {
        boolean tl = isSel(c - OFFSET, r, sel);
        boolean tr = isSel(c, r, sel);
        boolean bl = isSel(c - OFFSET, r - OFFSET, sel);
        boolean br = isSel(c, r - OFFSET, sel);

        boolean isLeftEdge = (c == MIN_IDX);
        boolean isRightEdge = (c == BOARD_SIZE);
        boolean isTopEdge = (r == BOARD_SIZE);
        boolean isBotEdge = (r == MIN_IDX);

        if (isTopEdge && isLeftEdge) {
            return br ? getSym(SYM_SEL_CORNER_TL) : getSym(SYM_CORNER_TL);
        }
        if (isTopEdge && isRightEdge) {
            return bl ? getSym(SYM_SEL_CORNER_TR) : getSym(SYM_CORNER_TR);
        }
        if (isBotEdge && isLeftEdge) {
            return tr ? getSym(SYM_SEL_CORNER_BL) : getSym(SYM_CORNER_BL);
        }
        if (isBotEdge && isRightEdge) {
            return tl ? getSym(SYM_SEL_CORNER_BR) : getSym(SYM_CORNER_BR);
        }
        if (isTopEdge || isBotEdge || isLeftEdge || isRightEdge) {
            return getEdgeTeeSymbol(c, r, tl, tr, bl, br);
        }
        if (tl) {
            return getSym(SYM_SEL_CROSS_TL);
        }
        if (tr) {
            return getSym(SYM_SEL_CROSS_TR);
        }
        if (bl) {
            return getSym(SYM_SEL_CROSS_BL);
        }
        if (br) {
            return getSym(SYM_SEL_CROSS_BR);
        }
        return getSym(SYM_CROSS);
    }

    /**
     * Helper to get symbols for Edge T-Junctions.
     */
    private char getEdgeTeeSymbol(int c, int r, boolean tl, boolean tr, boolean bl, boolean br) {
        if (r == BOARD_SIZE) { 
            if (bl) {
                return getSym(SYM_SEL_TEE_TOP_BL);
            }
            if (br) {
                return getSym(SYM_SEL_TEE_TOP_BR);
            }
            return getSym(SYM_TEE_TOP);
        }
        if (r == MIN_IDX) {
            if (tl) {
                return getSym(SYM_SEL_TEE_BOT_TL);
            }
            if (tr) {
                return getSym(SYM_SEL_TEE_BOT_TR);
            }
            return getSym(SYM_TEE_BOT);
        }
        if (c == MIN_IDX) {
            if (tr) {
                return getSym(SYM_SEL_TEE_LEFT_TR);
            }
            if (br) {
                return getSym(SYM_SEL_TEE_LEFT_BR);
            }
            return getSym(SYM_TEE_LEFT);
        }
        if (c == BOARD_SIZE) {
            if (tl) {
                return getSym(SYM_SEL_TEE_RIGHT_TL);
            }
            if (bl) {
                return getSym(SYM_SEL_TEE_RIGHT_BL);
            }
            return getSym(SYM_TEE_RIGHT);
        }
        return SPACE_CH;
    }

    /**
     * Checks if a position is the selected one.
     *
     * @param c the column index
     * @param r the row index
     * @param sel the selected position
     * @return true if the position matches the selection
     */
    private boolean isSel(int c, int r, Position sel) {
        if (sel == null) {
            return false;
        }
        return sel.col() == c && sel.row() == r;
    }
}