import java.util.Random;

/**
 * PART 3 - THE BOARD AND THE RULES
 *
 * Holds the two grids and everything about how Minesweeper works:
 * placing mines, counting neighbours, revealing squares (with auto-reveal),
 * placing flags and checking for a win.
 *
 * This file prints nothing. Messages for the player go into Game.message,
 * and Display.java draws the grids.
 */
public class Board {

    // ----- symbols stored in the visible grid -----
    static final char UNKNOWN = '?';
    static final char FLAG = 'F';
    static final char MINE = '*';     // shown when the game ends
    static final char EMPTY = '.';    // revealed square with 0 neighbours

    // ----- the two grids -----
    static boolean[][] mine;     // hidden truth: true = mine here
    static char[][] visible;     // what the player sees

    static int rows;
    static int cols;
    static int mineCount;
    static int flagsPlaced;
    static boolean minesPlaced;    // mines are placed after the first reveal
    static boolean steppedOnMine;  // true once the player hits a mine

    // the square the player chose last, highlighted on the grid (-1 = none yet)
    static int lastRow = -1;
    static int lastCol = -1;

    static Random random = new Random();

    // ------------------------------------------------------------------
    // Setting up
    // ------------------------------------------------------------------

    /** Makes a fresh board where every square is hidden and no mines are placed yet. */
    static void setUp(int numRows, int numCols, int numMines) {
        rows = numRows;
        cols = numCols;
        mineCount = numMines;
        flagsPlaced = 0;
        lastRow = -1;
        lastCol = -1;
        minesPlaced = false;
        steppedOnMine = false;

        mine = new boolean[rows][cols];
        visible = new char[rows][cols];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                visible[r][c] = UNKNOWN;
            }
        }
    }

    /**
     * Places the mines at random, never two in the same square, and never
     * on the square (safeRow, safeCol) - so the first move is always safe.
     */
    static void placeMines(int safeRow, int safeCol) {
        int placed = 0;
        while (placed < mineCount) {
            int r = random.nextInt(rows);
            int c = random.nextInt(cols);
            boolean isFirstSquare = (r == safeRow && c == safeCol);
            if (!mine[r][c] && !isFirstSquare) {
                mine[r][c] = true;
                placed++;
            }
        }
        minesPlaced = true;
    }

    // ------------------------------------------------------------------
    // Rules
    // ------------------------------------------------------------------

    static boolean inBounds(int r, int c) {
        return r >= 0 && r < rows && c >= 0 && c < cols;
    }

    /** Counts mines touching (i, j). Math.max / Math.min keep us on the grid. */
    static int countNeighbours(int i, int j) {
        int count = 0;
        for (int r = Math.max(0, i - 1); r <= Math.min(rows - 1, i + 1); r++) {
            for (int c = Math.max(0, j - 1); c <= Math.min(cols - 1, j + 1); c++) {
                if (!(r == i && c == j) && mine[r][c]) {
                    count++;
                }
            }
        }
        return count;
    }

    /** Puts the count for a safe square onto the visible grid. */
    static void showCount(int r, int c) {
        int n = countNeighbours(r, c);
        if (n == 0) {
            visible[r][c] = EMPTY;
        } else {
            visible[r][c] = (char) ('0' + n);
        }
    }

    /** Reveals a square. Returns false if the player stepped on a mine. */
    static boolean reveal(int r, int c) {
        if (visible[r][c] == FLAG) {
            Game.message = "There is a flag there. Remove it first with f "
                    + (r + 1) + " " + (c + 1) + ".";
            return true;
        }
        if (visible[r][c] != UNKNOWN) {
            Game.message = "That square is already revealed.";
            return true;
        }

        // Bonus: mines are only placed on the first move, avoiding that square.
        if (!minesPlaced) {
            placeMines(r, c);
        }

        if (mine[r][c]) {
            visible[r][c] = MINE;
            steppedOnMine = true;
            Game.message = "BOOM! You stepped on a mine at row "
                    + (r + 1) + ", column " + (c + 1) + ".";
            return false;
        }

        showCount(r, c);
        if (visible[r][c] == EMPTY) {
            autoReveal();
        }
        return true;
    }

    /**
     * Auto-reveal WITHOUT recursion: sweep the whole grid again and again.
     * Every revealed empty square uncovers its hidden neighbours. Stop when a
     * full sweep changes nothing.
     */
    static void autoReveal() {
        boolean changed = true;
        while (changed) {
            changed = false;
            for (int i = 0; i < rows; i++) {
                for (int j = 0; j < cols; j++) {
                    if (visible[i][j] == EMPTY) {
                        for (int r = Math.max(0, i - 1); r <= Math.min(rows - 1, i + 1); r++) {
                            for (int c = Math.max(0, j - 1); c <= Math.min(cols - 1, j + 1); c++) {
                                if (visible[r][c] == UNKNOWN && !mine[r][c]) {
                                    showCount(r, c);
                                    changed = true;
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    /** Places a flag on a hidden square, or removes one that is already there. */
    static void toggleFlag(int r, int c) {
        if (visible[r][c] == FLAG) {
            visible[r][c] = UNKNOWN;
            flagsPlaced--;
        } else if (visible[r][c] == UNKNOWN) {
            if (flagsPlaced >= mineCount) {
                Game.message = "You have no flags left! Remove one first.";
            } else {
                visible[r][c] = FLAG;
                flagsPlaced++;
            }
        } else {
            Game.message = "That square is already revealed - no need for a flag.";
        }
    }

    /** You win when every safe square is revealed. */
    static boolean hasWon() {
        int revealed = 0;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (!mine[r][c] && visible[r][c] != UNKNOWN && visible[r][c] != FLAG) {
                    revealed++;
                }
            }
        }
        return revealed == rows * cols - mineCount;
    }

    /** At the end of a round, show where every mine was. */
    static void showAllMines() {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (mine[r][c] && visible[r][c] != FLAG) {
                    visible[r][c] = MINE;
                }
            }
        }
    }
}
