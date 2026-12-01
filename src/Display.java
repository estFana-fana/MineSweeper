/**
 * PART 4 - DRAWING ON SCREEN
 *
 * Everything the player sees: clearing the screen, the coloured grid, the
 * emoji, the title, the list of commands and the best-times table.
 *
 * This file only reads the board (Board.java) - it never changes it.
 */
public class Display {

    // ----- emoji drawn on screen in place of F and * -----
    // An emoji is 2 columns wide, so " " + emoji fills the same 3 columns
    // as a normal square like " 2 ".
    static final String MINE_EMOJI = "💣";
    static final String FLAG_EMOJI = "🚩";
    static final String HIT_EMOJI = "💥";    // the mine you stepped on

    // ANSI colour codes. Every square is drawn as a coloured block.
    static final String HIGHLIGHT = "\u001B[43;30;1m";   // last chosen: yellow, black text
    static final String HIDDEN_BLOCK = "\u001B[100;97m"; // '?': grey, white text
    static final String NUMBER_BLOCK = "\u001B[42;30;1m"; // numbers: green, black text
    static final String EMPTY_BLOCK = "\u001B[47;90m";   // '.': light grey
    static final String FLAG_BLOCK = "\u001B[44;97;1m";  // flag: blue
    static final String MINE_BLOCK = "\u001B[41;97;1m";  // mine: red
    static final String RESET = "\u001B[0m";

    // move the cursor to the top-left, clear the screen and the scrollback
    static final String CLEAR_SCREEN = "\u001B[H\u001B[2J\u001B[3J";

    /**
     * Wipes the last screen so only the newest board is visible.
     * Works in a real terminal. IntelliJ's Run window ignores it.
     */
    static void clearScreen() {
        System.out.print(CLEAR_SCREEN);
        System.out.flush();
    }

    static void printTitle(int level) {
        System.out.println("============ MINESWEEPER " + MINE_EMOJI + " ============");
        System.out.println("Level: " + Minesweeper.levelNames[level] + " (" + Board.rows
                + "x" + Board.cols + ", " + Board.mineCount + " mines)");
    }

    static void printHelp() {
        System.out.println("Commands:  <row> <col>    reveal a square, e.g. 4 5");
        System.out.println("           f <row> <col>  place / remove a flag " + FLAG_EMOJI + ", e.g. f 4 5");
        System.out.println("           h              peek at the hidden grid");
        System.out.println("           q              give up");
        System.out.println("           Ctrl + d       quit the game entirely");
    }

    // ------------------------------------------------------------------
    // The grid
    // ------------------------------------------------------------------

    /** Prints the grid the player sees, with the last chosen square highlighted. */
    static void printVisible() {
        System.out.println();
        printColumnHeader();
        for (int r = 0; r < Board.rows; r++) {
            System.out.printf("%3d |", r + 1);
            for (int c = 0; c < Board.cols; c++) {
                char symbol = Board.visible[r][c];
                if (r == Board.lastRow && c == Board.lastCol) {
                    System.out.print(" " + highlightedBlock(symbol));
                } else {
                    System.out.print(" " + block(symbol));
                }
            }
            System.out.println();
        }
    }

    /** "Start here": print the HIDDEN grid so you can see the truth. */
    static void printHidden() {
        System.out.println();
        System.out.println("Hidden grid (" + MINE_EMOJI + " = mine, number = neighbours):");
        printColumnHeader();
        for (int r = 0; r < Board.rows; r++) {
            System.out.printf("%3d |", r + 1);
            for (int c = 0; c < Board.cols; c++) {
                if (Board.mine[r][c]) {
                    System.out.print(" " + block(Board.MINE));
                } else {
                    int n = Board.countNeighbours(r, c);
                    char symbol = (n == 0) ? Board.EMPTY : (char) ('0' + n);
                    System.out.print(" " + block(symbol));
                }
            }
            System.out.println();
        }
    }

    static void printColumnHeader() {
        System.out.print("     ");
        for (int c = 0; c < Board.cols; c++) {
            System.out.printf("%3d ", c + 1);
        }
        System.out.println();
        System.out.print("    +");
        for (int c = 0; c < Board.cols; c++) {
            System.out.print("----");
        }
        System.out.println();
    }

    /** Draws one square as a 3-wide coloured block, e.g. " 2 " on green. */
    static String block(char symbol) {
        String bg;
        String text = " " + symbol + " ";
        if (symbol >= '1' && symbol <= '8') {
            bg = NUMBER_BLOCK;
        } else if (symbol == Board.MINE) {
            bg = MINE_BLOCK;
            text = " " + MINE_EMOJI;
        } else if (symbol == Board.FLAG) {
            bg = FLAG_BLOCK;
            text = " " + FLAG_EMOJI;
        } else if (symbol == Board.UNKNOWN) {
            bg = HIDDEN_BLOCK;
        } else {
            bg = EMPTY_BLOCK;
        }
        return bg + text + RESET;
    }

    /**
     * The square chosen last. Letters and numbers get brackets, like [2], on
     * yellow. Emoji are already 2 wide, so they keep one space and just get the
     * coloured background. The mine you stepped on is shown as an explosion.
     */
    static String highlightedBlock(char symbol) {
        if (symbol == Board.MINE && Board.steppedOnMine) {
            return MINE_BLOCK + " " + HIT_EMOJI + RESET;
        } else if (symbol == Board.MINE) {
            return HIGHLIGHT + " " + MINE_EMOJI + RESET;
        } else if (symbol == Board.FLAG) {
            return HIGHLIGHT + " " + FLAG_EMOJI + RESET;
        }
        return HIGHLIGHT + "[" + symbol + "]" + RESET;
    }

    // ------------------------------------------------------------------
    // Times
    // ------------------------------------------------------------------

    static void printBestTimes() {
        System.out.println();
        System.out.println("---- Best times this session ----");
        for (int i = 0; i < Minesweeper.levelNames.length; i++) {
            long best = Minesweeper.bestTimes[i];
            String time = (best == 0) ? "-" : formatTime(best);
            System.out.printf("  %-7s %s%n", Minesweeper.levelNames[i], time);
        }
    }

    /** Turns milliseconds into text like "12.3 s". */
    static String formatTime(long ms) {
        long seconds = ms / 1000;
        long tenths = (ms % 1000) / 100;
        return seconds + "." + tenths + " s";
    }
}
