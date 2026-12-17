import game.board.Position;
import game.board.Battlefield;

// Tests the Position record, including coordinates,
// equality, hash codes, display, and board boundaries.

public class PositionTests
{
    private static int passed = 0;
    private static int failed = 0;

    // Records the result of each test.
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

    public static void main(String[] args)
    {
        // ---------- Constructor and accessors ----------
        {
            Position p = new Position(2, 3);

            check(p.row() == 2, "Correct row");

            check(p.col() == 3, "Correct column");
        }

        // ---------- Board boundaries ----------
        {
            Battlefield board = new Battlefield();

            check(board.isInBounds(new Position(0, 0)),
                  "First square");

            check(board.isInBounds(new Position(7, 7)),
                  "Last square");

            check(!board.isInBounds(new Position(-1, 0)),
                  "Negative row");

            check(!board.isInBounds(new Position(0, -1)),
                  "Negative column");

            check(!board.isInBounds(new Position(8, 0)),
                  "Row outside board");

            check(!board.isInBounds(new Position(0, 8)),
                  "Column outside board");

            check(!board.isInBounds(null),
                  "Null position");

            check(!new Position(2, 3).equals(new Position(2, 4)),
                  "Different columns");
        }

        // ---------- Equality ----------
        {
            Position p1 = new Position(2, 3);
            Position p2 = new Position(2, 3);
            Position p3 = new Position(3, 2);

            check(p1.equals(p2),
                  "Equal coordinates");

            check(!p1.equals(p3),
                  "Different coordinates");

            check(p1.equals(p1),
                  "Same object");

            check(!p1.equals(null),
                  "Null comparison");

            check(!p1.equals("Position"),
                  "Different object type");

            check(p1.hashCode() == p2.hashCode(),
                  "Equal positions have equal hash codes");
        }

        // ---------- Display ----------
        {
            Position p = new Position(2, 3);

            check(p.toString().equals("Position[row=2, col=3]"),
                  "Correct position format");
        }

        // ---------- Test results ----------
        System.out.println(passed + " passed, "
                           + failed + " failed");

        if (failed > 0)
        {
            System.exit(1);
        }
    }
}