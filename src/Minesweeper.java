import java.util.Scanner;

/**
 * MINESWEEPER - played in the terminal.
 *
 * Some squares hide a mine. Each safe square tells you how many mines are
 * next to it. Mark the dangerous squares with a flag and reveal every safe
 * square to win. The screen is redrawn after every command, so the board and
 * the list of commands always stay in the same place.
 *
 * The code is split into 4 files, one per team member:
 *   Minesweeper.java  Part 1 - start of the program, difficulty menu,
 *                              best times, reading what the player types
 *   Game.java         Part 2 - one round: commands, win / lose, end screen
 *   Board.java        Part 3 - the grids and the rules
 *   Display.java      Part 4 - drawing everything on screen
 *
 * PART 1 - THE MENU (this file). Run this file to start the game.
 */
public class Minesweeper {

    // the three difficulty levels
    static String[] levelNames = {"Easy", "Medium", "Hard"};
    static int[] levelSizes = {9, 12, 16};
    static int[] levelMines = {10, 25, 40};

    // best time (in ms) for each difficulty this session; 0 = no win yet
    static long[] bestTimes = new long[3];

    static Scanner in = new Scanner(System.in);

    public static void main(String[] args) {
        boolean keepPlaying = true;
        while (keepPlaying) {
            int level = chooseLevel();
            if (level == -1) {
                keepPlaying = false;
            } else {
                Game.playRound(level);
            }
        }
        System.out.println("Thanks for playing. Goodbye!");
    }

    /** Shows the menu until the player picks a level. Returns 0-2, or -1 to quit. */
    static int chooseLevel() {
        String error = "";
        while (true) {
            Display.clearScreen();
            System.out.println("=====================================");
            System.out.println("     WELCOME TO MINESWEEPER " + Display.MINE_EMOJI);
            System.out.println("=====================================");
            System.out.println("Reveal every safe square without");
            System.out.println("stepping on a mine!");
            Display.printBestTimes();
            System.out.println();
            System.out.println("Choose a difficulty:");
            for (int i = 0; i < levelNames.length; i++) {
                System.out.printf("  %d) %-7s %2dx%-2d with %d mines%n", i + 1,
                        levelNames[i], levelSizes[i], levelSizes[i], levelMines[i]);
            }
            System.out.println("  0) Quit");
            System.out.println(error);
            System.out.print("> ");
            String line = readLine().trim();
            if (line.equals("0") || line.equalsIgnoreCase("q")) {
                return -1;
            }
            if (line.equals("1") || line.equals("2") || line.equals("3")) {
                return Integer.parseInt(line) - 1;
            }
            error = "Please type 1, 2, 3 or 0.";
        }
    }

    /** Saves the time if it beats the best for this level. Returns true if it did. */
    static boolean recordTime(int level, long elapsed) {
        if (bestTimes[level] == 0 || elapsed < bestTimes[level]) {
            bestTimes[level] = elapsed;
            return true;
        }
        return false;
    }

    /** Reads one line. If the input has ended (Ctrl-D), acts as if "q" was typed. */
    static String readLine() {
        if (!in.hasNextLine()) {
            return "q";
        }
        return in.nextLine();
    }
}
