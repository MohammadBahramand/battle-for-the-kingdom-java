// Tests for Battlefield: board size, obstacles, starting positions,
// empty / occupied / blocked squares, moving, removing eliminated characters,
// and printing the board.
//
// Compile and run (from the repo folder). The character folder is included
// because the board holds GameCharacters:
//   javac -d out -sourcepath src tests/BattlefieldTests.java
//   java -cp out BattlefieldTests

import game.board.Battlefield;
import game.board.Position;
import game.InvalidMoveException;
import game.character.*;
import java.util.List;

public class BattlefieldTests
{
    private static int passed = 0;
    private static int failed = 0;

    // The board right after setup, exactly like the layout in the assignment
    private static final String START_BOARD =
          "  0 1 2 3 4 5 6 7\n"
        + "0 W A M . . . . .\n"
        + "1 . . . . . . . .\n"
        + "2 . . . X . . . .\n"
        + "3 . . . . . . . .\n"
        + "4 . . . . X . . .\n"
        + "5 . . . . . . . .\n"
        + "6 . . . . . . . .\n"
        + "7 . . . . . w a m\n";

    // Records one test result and prints the name only if it fails
    private static void check(boolean ok, String name)
    {
        if (ok)
        {
            passed++;
        }
        else
        {
            failed++;
            System.out.println("FAIL: " + name);
        }
    }

    // Returns the error message if the code throws InvalidMoveException, or null if it didn't throw.
    // (Runnable lets us pass a block of code as a lambda.)
    private static String moveError(Runnable code)
    {
        try
        {
            code.run();
        }
        catch (InvalidMoveException e)
        {
            return e.getMessage();
        }
        return null;
    }

    // Same idea for setup mistakes, which throw IllegalArgumentException
    private static boolean setupFails(Runnable code)
    {
        try
        {
            code.run();
        }
        catch (IllegalArgumentException e)
        {
            return true;
        }
        return false;
    }

    // A board with all six characters on their starting squares.
    // Order in the array: P1 Warrior, Archer, Mage, then P2 Warrior, Archer, Mage.
    private static GameCharacter[] placeEveryone(Battlefield board)
    {
        GameCharacter[] all = {
            new Warrior(1), new Archer(1), new Mage(1),
            new Warrior(2), new Archer(2), new Mage(2)
        };
        board.placeAtStartingPositions(List.of(all));
        return all;
    }

    public static void main(String[] args)
    {
        // ---------- Size and bounds ----------
        {
            Battlefield board = new Battlefield();
            check(Battlefield.SIZE == 8, "Board is 8x8");
            check(board.isInBounds(new Position(0, 0)) && board.isInBounds(new Position(7, 7)) && board.isInBounds(new Position(3, 6)),
                  "Corners and middle are on the board");
            check(!board.isInBounds(new Position(-1, 0)) && !board.isInBounds(new Position(0, -1))
                  && !board.isInBounds(new Position(8, 0)) && !board.isInBounds(new Position(0, 8)), "Row/col -1 and 8 are off the board");
            check(!board.isEmpty(new Position(8, 8)) && !board.isObstacle(new Position(-1, 3)) && !board.isOccupied(new Position(9, 0))
                  && board.getCharacterAt(new Position(8, 0)) == null, "Off-board squares don't crash");
        }

        // ---------- Obstacles and empty squares at the start ----------
        {
            Battlefield board = new Battlefield();
            check(board.isObstacle(new Position(2, 3)) && board.isObstacle(new Position(4, 4)), "Obstacles at (2,3) and (4,4)");
            check(!board.isEmpty(new Position(2, 3)) && !board.isEmpty(new Position(4, 4)), "Obstacle squares aren't empty");

            int obstacleCount = 0;
            int emptyCount = 0;
            for (int row = 0; row < Battlefield.SIZE; row++)
            {
                for (int col = 0; col < Battlefield.SIZE; col++)
                {
                    if (board.isObstacle(new Position(row, col)))
                    {
                        obstacleCount++;
                    }
                    if (board.isEmpty(new Position(row, col)))
                    {
                        emptyCount++;
                    }
                }
            }
            check(obstacleCount == 2, "Exactly 2 obstacles");
            check(emptyCount == 62, "New board: the other 62 squares are empty");
        }

        // ---------- Starting positions ----------
        {
            Battlefield board = new Battlefield();
            GameCharacter[] all = placeEveryone(board);

            int[][] expected = { {0, 0}, {0, 1}, {0, 2}, {7, 5}, {7, 6}, {7, 7} };
            boolean allCorrect = true;
            for (int i = 0; i < all.length; i++)
            {
                int row = expected[i][0];
                int col = expected[i][1];
                if (board.getCharacterAt(new Position(row, col)) != all[i]
                    || all[i].getRow() != row || all[i].getCol() != col)
                {
                    allCorrect = false;
                    System.out.println("  wrong start for " + all[i]);
                }
            }
            check(allCorrect, "All 6 characters start on the right squares");
            check(board.isOccupied(new Position(0, 0)) && !board.isEmpty(new Position(7, 7)), "Character squares are occupied");
            check(board.isEmpty(new Position(0, 3)) && board.isEmpty(new Position(7, 4)), "Squares next to the teams are empty");
            check(board.toString().equals(START_BOARD), "Printed start board matches the assignment");
        }

        // ---------- Setup mistakes are caught ----------
        {
            Battlefield board = new Battlefield();
            Warrior w = new Warrior(1);
            Warrior other = new Warrior(2);
            Archer dead = new Archer(1);
            dead.takeDamage(100);

            check(setupFails(() -> board.placeCharacter(w, new Position(2, 3))), "Can't place on an obstacle");
            check(setupFails(() -> board.placeCharacter(w, new Position(8, 0))), "Can't place off the board");
            check(setupFails(() -> board.placeCharacter(dead, new Position(5, 5))), "Can't place an eliminated character");
            check(setupFails(() -> board.placeCharacter(null, new Position(5, 5))), "Can't place nothing");

            board.placeCharacter(w, new Position(5, 5));
            check(setupFails(() -> board.placeCharacter(other, new Position(5, 5))), "Can't place on a taken square");
            check(setupFails(() -> board.placeCharacter(w, new Position(6, 6))), "Can't place the same character twice");
            check(board.getCharacterAt(new Position(5, 5)) == w && board.isEmpty(new Position(6, 6)), "Failed placements change nothing");
        }

        // Custom obstacles and board ownership
        {
            Battlefield board = new Battlefield();
            Battlefield other = new Battlefield();
            Position start = new Position(1, 2);
            Position wall = new Position(1, 3);
            Warrior w = new Warrior(1);
            Archer a = new Archer(2);
            board.placeCharacter(w, start);
            other.placeCharacter(a, start);
            board.addObstacle(wall);
            check(board.isObstacle(wall) && !board.isWalkable(wall) && !board.isOccupied(wall),
                  "Custom obstacle blocks movement but is not a character");
            for (Position blocked : List.of(start, wall))
            {
                try
                {
                    board.addObstacle(blocked);
                    check(false, "Cannot overwrite " + blocked);
                }
                catch (IllegalStateException expected)
                {
                    check(board.getCharacterAt(start) == w && board.isObstacle(wall),
                          "Rejected obstacle preserves the board");
                }
            }
            check(setupFails(() -> board.addObstacle(null)), "Reject null obstacle position");
            check(moveError(() -> board.moveCharacter(w, null)) != null, "Reject missing destination");
            check(!board.removeCharacter(a) && !board.isOnBoard(a) && other.isOnBoard(a),
                  "Same coordinates on another board do not establish ownership");
            check(moveError(() -> board.moveCharacter(a, new Position(1, 1))) != null
                  && board.isOnBoard(w) && other.isOnBoard(a), "Wrong-board move preserves both boards");
            check(board.removeCharacter(w) && w.getRow() == -1 && w.getCol() == -1
                  && board.isWalkable(start), "Removal clears coordinates and releases the cell");
            board.placeCharacter(w, new Position(6, 5));
            check(board.isOnBoard(w) && w.getRow() == 6 && w.getCol() == 5, "Can place again after removal");
        }

        // ---------- Moving ----------
        {
            Battlefield board = new Battlefield();
            GameCharacter[] all = placeEveryone(board);
            GameCharacter warrior = all[0];    // at (0, 0)
            GameCharacter archer = all[1];     // at (0, 1)

            board.moveCharacter(warrior, new Position(1, 0));
            check(board.isEmpty(new Position(0, 0)), "Old square is empty after moving");
            check(board.getCharacterAt(new Position(1, 0)) == warrior, "New square has the character");
            check(warrior.getRow() == 1 && warrior.getCol() == 0, "Character's own position is updated");

            board.moveCharacter(warrior, new Position(1, 0));
            check(board.getCharacterAt(new Position(1, 0)) == warrior, "Moving to the same square (not moving) is allowed");

            board.moveCharacter(warrior, new Position(2, 2));    // next to the obstacle at (2, 3)
            check(moveError(() -> board.moveCharacter(warrior, new Position(2, 3))) != null, "Can't move onto an obstacle");
            check(moveError(() -> board.moveCharacter(warrior, new Position(0, 1))) != null, "Can't move onto another character");
            check(moveError(() -> board.moveCharacter(warrior, new Position(-1, 2))) != null, "Can't move off the top");
            check(moveError(() -> board.moveCharacter(warrior, new Position(2, 8))) != null, "Can't move off the side");
            check(warrior.getRow() == 2 && warrior.getCol() == 2 && board.getCharacterAt(new Position(2, 2)) == warrior,
                  "Failed moves don't change anything");
            check(board.getCharacterAt(new Position(0, 1)) == archer, "The character in the way didn't move either");

            Warrior notPlaced = new Warrior(1);
            check(moveError(() -> board.moveCharacter(notPlaced, new Position(3, 3))) != null, "Can't move a character that isn't on the board");
            check(moveError(() -> board.moveCharacter(null, new Position(3, 3))) != null, "Can't move nothing");

            String message = moveError(() -> board.moveCharacter(warrior, new Position(2, 3)));
            check(message != null && message.contains("obstacle"), "Error message says why");
        }

        // ---------- Removing eliminated characters ----------
        {
            Battlefield board = new Battlefield();
            GameCharacter[] all = placeEveryone(board);
            GameCharacter archer2 = all[4];    // Player 2's Archer at (7, 6)
            GameCharacter mage2 = all[5];      // Player 2's Mage at (7, 7)

            check(board.removeEliminated().isEmpty(), "Nobody removed while everyone is alive");

            archer2.takeDamage(100);
            check(moveError(() -> board.moveCharacter(archer2, new Position(6, 6))) != null, "Eliminated character can't move");

            List<GameCharacter> removed = board.removeEliminated();
            check(removed.size() == 1 && removed.get(0) == archer2, "removeEliminated returns the eliminated Archer");
            check(board.isEmpty(new Position(7, 6)) && !board.isOnBoard(archer2), "Eliminated Archer's square is empty");
            check(archer2.getRow() == -1 && archer2.getCol() == -1, "Removed character is marked off the board");
            check(board.getCharacterAt(new Position(7, 7)) == mage2, "Living characters stay");
            check(board.removeEliminated().isEmpty(), "Removing twice doesn't remove anyone again");

            board.moveCharacter(mage2, new Position(7, 6));
            check(board.getCharacterAt(new Position(7, 6)) == mage2, "Freed square can be used again");

            check(board.removeCharacter(mage2) && board.isEmpty(new Position(7, 6)), "removeCharacter takes a character off");
            check(!board.removeCharacter(mage2), "removeCharacter on a character not on the board returns false");
        }

        // ---------- Printing after changes ----------
        {
            Battlefield board = new Battlefield();
            GameCharacter[] all = placeEveryone(board);
            board.moveCharacter(all[0], new Position(1, 0));    // P1 Warrior down one
            all[5].takeDamage(100);               // P2 Mage eliminated
            board.removeEliminated();

            String expected =
                  "  0 1 2 3 4 5 6 7\n"
                + "0 . A M . . . . .\n"
                + "1 W . . . . . . .\n"
                + "2 . . . X . . . .\n"
                + "3 . . . . . . . .\n"
                + "4 . . . . X . . .\n"
                + "5 . . . . . . . .\n"
                + "6 . . . . . . . .\n"
                + "7 . . . . . w a .\n";
            check(board.toString().equals(expected), "Printed board shows the move and the removal");
        }

        System.out.println(passed + " passed, " + failed + " failed");
        if (failed > 0)
        {
            System.exit(1);
        }
    }
}
