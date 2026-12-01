/**
 * PART 2 - ONE ROUND OF THE GAME
 *
 * Runs a single round: redraws the screen, reads the player's command,
 * passes it to the board, and decides when the round is won or lost.
 * At the end it shows the final board and the time.
 *
 * Commands (rows and columns start at 1):
 *   <row> <col>     reveal a square, e.g. "4 5" (or "4,5")
 *   f <row> <col>   place / remove a flag
 *   h               peek at the hidden grid (for testing)
 *   q               give up this round
 */
public class Game {

    // what to show under the board on the next redraw
    static String message = "";
    static boolean showHidden = false;

    static void playRound(int level) {
        int size = Minesweeper.levelSizes[level];
        Board.setUp(size, size, Minesweeper.levelMines[level]);
        long startTime = System.currentTimeMillis();
        boolean playing = true;
        boolean won = false;
        showHidden = false;
        message = "Your first move is always safe. Good luck!";

        while (playing) {
            drawGame(level, startTime);

            // split on spaces and/or commas, so "4 5", "4,5" and "4, 5" all work
            String[] parts = Minesweeper.readLine().trim().split("[\\s,]+");
            // just two numbers means "reveal this square", same as "r 4 5"
            if (parts.length == 2 && parseNumber(parts[0]) != -1) {
                parts = new String[] {"r", parts[0], parts[1]};
            }
            String cmd = parts[0].toLowerCase();
            message = "";
            showHidden = false;

            if (cmd.equals("q")) {
                message = "You gave up this round.";
                playing = false;
            } else if (cmd.equals("h")) {
                if (Board.minesPlaced) {
                    showHidden = true;
                } else {
                    message = "No mines yet - they are placed after your first move.";
                }
            } else if ((cmd.equals("r") || cmd.equals("f")) && parts.length == 3) {
                int r = parseNumber(parts[1]) - 1;
                int c = parseNumber(parts[2]) - 1;
                if (!Board.inBounds(r, c)) {
                    message = "That square is outside the grid. Rows 1-" + Board.rows
                            + ", columns 1-" + Board.cols + ".";
                } else if (cmd.equals("f")) {
                    Board.lastRow = r;
                    Board.lastCol = c;
                    Board.toggleFlag(r, c);
                } else {
                    Board.lastRow = r;
                    Board.lastCol = c;
                    boolean safe = Board.reveal(r, c);
                    if (!safe) {
                        playing = false;
                    } else if (Board.hasWon()) {
                        won = true;
                        playing = false;
                    }
                }
            } else if (cmd.isEmpty()) {
                message = "Type one of the commands below.";
            } else {
                message = "I don't understand that. Use one of the commands below.";
            }
        }

        long elapsed = System.currentTimeMillis() - startTime;
        showEndScreen(level, won, elapsed);
    }

    /** Clears the screen and draws the board, status, last message and commands. */
    static void drawGame(int level, long startTime) {
        Display.clearScreen();
        Display.printTitle(level);
        Display.printVisible();
        System.out.println("Flags left: " + (Board.mineCount - Board.flagsPlaced)
                + "    Time: " + Display.formatTime(System.currentTimeMillis() - startTime));
        if (showHidden) {
            Display.printHidden();
        }
        System.out.println();
        System.out.println(message);
        Display.printHelp();
        System.out.print("Command> ");
    }

    /** Shows every mine, the result and the time, then waits for Enter. */
    static void showEndScreen(int level, boolean won, long elapsed) {
        Board.showAllMines();
        Display.clearScreen();
        Display.printTitle(level);
        Display.printVisible();
        System.out.println();
        if (!message.isEmpty()) {
            System.out.println(message);
        }
        if (won) {
            System.out.println("*** YOU WIN! Every safe square is cleared! ***");
            System.out.println("Time: " + Display.formatTime(elapsed));
            if (Minesweeper.recordTime(level, elapsed)) {
                System.out.println("New best time for " + Minesweeper.levelNames[level] + "!");
            }
        } else {
            System.out.println("Game over. Time played: " + Display.formatTime(elapsed));
        }
        Display.printBestTimes();
        System.out.println();
        System.out.print("Press Enter to go back to the menu...");
        Minesweeper.readLine();
    }

    /** Turns text into a number, or -1 if it is not a number. */
    static int parseNumber(String text) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
