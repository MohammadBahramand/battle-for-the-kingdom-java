package game;

import game.character.GameCharacter;

import java.util.ArrayList;
import java.util.List;

// Battlefield: the 8x8 board. Each square is empty, has an obstacle (X), or has one character.
//
// What this class does:
//  - creates the board and puts obstacles at (2, 3) and (4, 4)
//  - puts the characters on their starting squares
//  - says whether a square is empty, blocked by an obstacle, or taken by a character
//  - moves characters and removes eliminated ones
//  - prints the board
//
// What it does NOT do: decide if a move is legal for that character (movement range,
// a clear path around obstacles) or if an attack line is clear. Those checks belong to
// the move/attack-line code, which uses isInBounds(), isObstacle(), isOccupied(),
// isEmpty() and getCharacterAt() from this class.
//
// The starting layout from the assignment:
//     0 1 2 3 4 5 6 7
//   0 W A M . . . . .
//   1 . . . . . . . .
//   2 . . . X . . . .
//   3 . . . . . . . .
//   4 . . . . X . . .
//   5 . . . . . . . .
//   6 . . . . . . . .
//   7 . . . . . w a m
public class Battlefield
{
    // ---------- Constants ----------
    public static final int SIZE = 8;   // 8 rows and 8 columns, numbered 0 to 7

    // Obstacle squares, each written as {row, col}
    private static final int[][] OBSTACLES = { {2, 3}, {4, 4} };

    // Starting squares. Columns are in the order Warrior, Archer, Mage.
    private static final int PLAYER_1_ROW = 0;
    private static final int PLAYER_2_ROW = SIZE - 1;            // row 7
    private static final int[] PLAYER_1_COLS = { 0, 1, 2 };      // W A M . . . . .
    private static final int[] PLAYER_2_COLS = { 5, 6, 7 };      // . . . . . w a m

    // ---------- Fields ----------
    // The board, as two 8x8 grids, both used as [row][col].
    // characters[r][c] = the character standing there, or null if nobody is.
    // obstacles[r][c]  = true if that square has an obstacle.
    // Both are private, so the only way to change the board is through the
    // methods below, which always keep it valid (encapsulation).
    private final GameCharacter[][] characters;
    private final boolean[][] obstacles;

    // ---------- Constructor ----------
    // A new board starts with no characters, only the two obstacles.
    public Battlefield()
    {
        characters = new GameCharacter[SIZE][SIZE];   // Java fills it with null = no characters yet
        obstacles = new boolean[SIZE][SIZE];          // Java fills it with false = no obstacles yet

        for (int[] square : OBSTACLES)
        {
            obstacles[square[0]][square[1]] = true;
        }
    }

    // ---------- Checking squares ----------
    // These never crash on a square that's off the board; they just return false (or null).

    // True if (row, col) is on the 8x8 board
    public boolean isInBounds(int row, int col)
    {
        return row >= 0 && row < SIZE && col >= 0 && col < SIZE;
    }

    // True if there's an obstacle on that square
    public boolean isObstacle(int row, int col)
    {
        return isInBounds(row, col) && obstacles[row][col];
    }

    // True if a character is standing on that square
    public boolean isOccupied(int row, int col)
    {
        return isInBounds(row, col) && characters[row][col] != null;
    }

    // True if the square is on the board, has no obstacle, and has no character.
    // Only empty squares can be walked through or moved onto,
    // and only empty squares let a ranged attack pass through.
    public boolean isEmpty(int row, int col)
    {
        return isInBounds(row, col) && !obstacles[row][col] && characters[row][col] == null;
    }

    // The character on that square, or null if there's nobody there (or it's off the board)
    public GameCharacter getCharacterAt(int row, int col)
    {
        if (!isInBounds(row, col))
        {
            return null;
        }
        return characters[row][col];
    }

    // True if this character is on the board right now.
    // Checks that the board really has this character at the square the character thinks it's on.
    public boolean isOnBoard(GameCharacter c)
    {
        return c != null
            && isInBounds(c.getRow(), c.getCol())
            && characters[c.getRow()][c.getCol()] == c;
    }

    // ---------- Placing characters (game setup) ----------

    // Puts a character on an empty square and tells the character where it is.
    // Only used during setup, so a problem here is a bug in the code, not a player mistake.
    // That's why it throws IllegalArgumentException and not InvalidMoveException.
    public void placeCharacter(GameCharacter c, int row, int col)
    {
        if (c == null)
        {
            throw new IllegalArgumentException("No character to place.");
        }
        if (!c.isAlive())
        {
            throw new IllegalArgumentException("An eliminated character can't be placed on the board.");
        }
        if (isOnBoard(c))
        {
            throw new IllegalArgumentException(c.getName() + " is already on the board. Use moveCharacter() instead.");
        }
        if (!isInBounds(row, col))
        {
            throw new IllegalArgumentException(squareName(row, col) + " is off the board.");
        }
        if (obstacles[row][col])
        {
            throw new IllegalArgumentException(squareName(row, col) + " has an obstacle.");
        }
        if (characters[row][col] != null)
        {
            throw new IllegalArgumentException(squareName(row, col) + " already has a character on it.");
        }

        characters[row][col] = c;
        c.setPosition(row, col);    // the character keeps its own copy of where it is
    }

    // Puts a character on its starting square from the assignment layout,
    // based on its owner (1 or 2) and type ("Warrior", "Archer", or "Mage").
    // Example: Player 2's Archer goes to (7, 6).
    public void placeAtStartingPosition(GameCharacter c)
    {
        if (c == null)
        {
            throw new IllegalArgumentException("No character to place.");
        }

        int index;   // 0 = Warrior, 1 = Archer, 2 = Mage
        switch (c.getType())
        {
            case "Warrior": index = 0; break;
            case "Archer":  index = 1; break;
            case "Mage":    index = 2; break;
            default:
                throw new IllegalArgumentException("No starting square for type: " + c.getType());
        }

        if (c.getOwner() == 1)
        {
            placeCharacter(c, PLAYER_1_ROW, PLAYER_1_COLS[index]);
        }
        else
        {
            placeCharacter(c, PLAYER_2_ROW, PLAYER_2_COLS[index]);
        }
    }

    // Places a whole team on their starting squares (for example a player's 3 characters)
    public void placeAtStartingPositions(List<GameCharacter> team)
    {
        for (GameCharacter c : team)
        {
            placeAtStartingPosition(c);
        }
    }

    // ---------- Moving ----------

    // Moves a character that's on the board to a new square, and updates the character's position.
    // The Game must check the movement rules FIRST (range, and a path that doesn't cross
    // obstacles or characters). This method only checks the destination square itself.
    // Moving to the square it's already on means "don't move", which the rules allow.
    // Throws InvalidMoveException so the menu can show the error and let the player try again.
    public void moveCharacter(GameCharacter c, int newRow, int newCol)
    {
        if (c == null)
        {
            throw new InvalidMoveException("Pick a character to move.");
        }
        if (!c.isAlive())
        {
            throw new InvalidMoveException(c.getName() + " is eliminated and can't move.");
        }
        if (!isOnBoard(c))
        {
            throw new InvalidMoveException(c.getName() + " isn't on the board.");
        }
        if (c.getRow() == newRow && c.getCol() == newCol)
        {
            return;    // staying in place is allowed
        }
        if (!isInBounds(newRow, newCol))
        {
            throw new InvalidMoveException(squareName(newRow, newCol)
                                           + " is off the board. Rows and columns go from 0 to " + (SIZE - 1) + ".");
        }
        if (obstacles[newRow][newCol])
        {
            throw new InvalidMoveException(squareName(newRow, newCol) + " has an obstacle.");
        }
        if (characters[newRow][newCol] != null)
        {
            throw new InvalidMoveException(squareName(newRow, newCol) + " already has a character on it.");
        }

        characters[c.getRow()][c.getCol()] = null;   // leave the old square
        characters[newRow][newCol] = c;              // stand on the new one
        c.setPosition(newRow, newCol);
    }

    // ---------- Removing ----------

    // Takes one character off the board.
    // Returns true if it was on the board, false if it wasn't (nothing happens then).
    public boolean removeCharacter(GameCharacter c)
    {
        if (!isOnBoard(c))
        {
            return false;
        }
        characters[c.getRow()][c.getCol()] = null;
        c.setPosition(-1, -1);    // -1 = not on the board, same as a brand-new character
        return true;
    }

    // Finds every eliminated character still on the board and takes it off.
    // The Game calls this after each action. It returns the characters it removed,
    // so the Game can announce each elimination. (Empty list = nobody was eliminated.)
    public List<GameCharacter> removeEliminated()
    {
        List<GameCharacter> removed = new ArrayList<>();
        for (int row = 0; row < SIZE; row++)
        {
            for (int col = 0; col < SIZE; col++)
            {
                GameCharacter c = characters[row][col];
                if (c != null && !c.isAlive())
                {
                    removeCharacter(c);
                    removed.add(c);
                }
            }
        }
        return removed;
    }

    // ---------- Display ----------

    // The board as text, in the same layout as the assignment.
    // Overrides Object.toString(), so  System.out.println(battlefield)  prints the board.
    // StringBuilder = a String you can keep adding to (faster than += inside loops).
    @Override
    public String toString()
    {
        StringBuilder text = new StringBuilder();

        // Column numbers across the top
        text.append(" ");
        for (int col = 0; col < SIZE; col++)
        {
            text.append(" ").append(col);
        }
        text.append("\n");

        // One line per row: the row number, then each square
        for (int row = 0; row < SIZE; row++)
        {
            text.append(row);
            for (int col = 0; col < SIZE; col++)
            {
                text.append(" ").append(symbolAt(row, col));
            }
            text.append("\n");
        }
        return text.toString();
    }

    // Prints the board with a legend underneath
    public void display()
    {
        System.out.print(toString());
        System.out.println("W/A/M = Player 1   w/a/m = Player 2   X = obstacle   . = empty");
    }

    // ---------- Private helpers ----------

    // The letter for one square: X, the character's letter (W/A/M or w/a/m), or .
    private char symbolAt(int row, int col)
    {
        if (obstacles[row][col])
        {
            return 'X';
        }
        if (characters[row][col] != null)
        {
            return characters[row][col].getSymbol();
        }
        return '.';
    }

    // "(2, 3)" for error messages
    private String squareName(int row, int col)
    {
        return "(" + row + ", " + col + ")";
    }
}
