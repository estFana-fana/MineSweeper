# Minesweeper

A Minesweeper game made for ITM201, played in the terminal.

Some squares hide a mine. Every safe square tells you how many mines are next
to it. Use the numbers to work out where the mines are, mark them with flags,
and reveal every safe square to win.

## How to run

**Terminal (recommended):**

```
javac -d out src/*.java
java -cp out Minesweeper
```

**IntelliJ IDEA:** open IntelliJ's built-in Terminal (**⌥F12** on Mac,
**Alt+F12** on Windows, or **View → Tool Windows → Terminal**) and type the
terminal commands above. The screen really clears after every move there.

Don't use the ▶ next to `main` in `Minesweeper.java`. That runs the game in
IntelliJ's Run window, which can't clear the screen, so every old move stays
on screen.

If IntelliJ doesn't recognise the code after you open the project,
right-click the `src` folder and choose **Mark Directory as → Sources Root**.

Any recent version of Java works (Java 18 or newer).

The screen is redrawn after every command, so the board, the last message and
the list of commands always stay in the same place. You never need to scroll.

## Code structure

The code is split into 4 files in `src/`, one for each team member:

| File | Part | What it does |
|------|------|--------------|
| `Minesweeper.java` | 1 - Menu | Starts the program (`main`), shows the difficulty menu, keeps best times, reads what the player types |
| `Game.java` | 2 - One round | Runs one round: reads each command, decides win or lose, shows the end screen |
| `Board.java` | 3 - Rules | Holds the grids and the rules: placing mines, counting neighbours, revealing, auto-reveal, flags, checking for a win |
| `Display.java` | 4 - Drawing | Draws everything on screen: clearing it, the coloured grid, emoji, title, command list, best times |

How they work together: `Minesweeper` calls `Game.playRound`. `Game` asks
`Board` to change the grid and asks `Display` to draw it. `Board` never
prints anything, and `Display` never changes the grid.

## Difficulty levels

| Level  | Grid  | Mines |
|--------|-------|-------|
| Easy   | 9×9   | 10    |
| Medium | 12×12 | 25    |
| Hard   | 16×16 | 40    |

Type `1`, `2` or `3` at the menu to pick a level, or `0` to quit.

## Commands

Rows and columns start at 1. Rows go down the left side and columns go across
the top.

| Command         | What it does                                   |
|-----------------|------------------------------------------------|
| `<row> <col>`   | Reveal a square, e.g. `3 5` or `3,5`           |
| `f <row> <col>` | Place or remove a flag, e.g. `f 2 7`           |
| `h`             | Peek at the hidden grid (for testing)          |
| `q`             | Give up this round                             |
| `Ctrl + d`      | Quit the game entirely                         |

On Windows, use `Ctrl + Z` then Enter instead of `Ctrl + d`.

## Rules

- A number from 1 to 8 tells you how many mines touch that square, counting
  all 8 neighbours (sideways and diagonally).
- A `.` means no mines touch it. The game then opens all its neighbours for
  you automatically and keeps spreading.
- Reveal a mine and the game ends.
- Your first move is always safe. Mines are placed only after you start.
- You have one flag for each mine. "Flags left" shows how many remain.
- You win when every safe square is revealed. You don't need to place flags
  to win.

## Reading the board

Each square is a coloured block:

| Symbol | Colour     | Meaning                         |
|--------|------------|---------------------------------|
| `?`    | Grey       | Not revealed yet                |
| `1`–`8`| Green      | Number of mines nearby          |
| `.`    | Light grey | Safe, no mines nearby           |
| 🚩     | Blue       | Flag                            |
| 💣     | Red        | Mine (shown when the game ends) |
| `[x]`  | Yellow     | The square you chose last       |
| 💥     | Red        | The mine you stepped on         |

## Timer and best times

The timer starts when the round begins and the time is shown when it ends.
After each round the game prints the best winning time for each level in
this session.

## Tips

- Start in the middle of the board. A `.` opens a large area at once.
- If a `1` touches only one hidden square, that square is a mine. Put a flag
  on it.
- If a number already has that many flags around it, every other hidden
  square next to it is safe.
