import game.Position;

// Tests the Position class, including coordinates,
// distance, straight lines, equality, and display.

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
        // ---------- Constructor and getters ----------
        {
            Position p = new Position(2, 3);

            check(p.getRow() == 2, "Correct row");
            check(p.getCol() == 3, "Correct column");
        }

        // ---------- Manhattan distance ----------
        {
            Position p1 = new Position(0, 0);
            Position p2 = new Position(2, 3);

            check(p1.distanceTo(p2) == 5,
                  "Manhattan distance");

            check(p2.distanceTo(p1) == 5,
                  "Distance in reverse direction");

            check(p1.distanceTo(p1) == 0,
                  "Distance to the same position");

            check(p1.distanceTo(new Position(0, 3)) == 3,
                  "Horizontal distance");

            check(p1.distanceTo(new Position(3, 0)) == 3,
                  "Vertical distance");
        }

        // ---------- Straight line ----------
        {
            Position p = new Position(2, 2);

            check(p.isInStraightLine(new Position(2, 5)),
                  "Same row");

            check(p.isInStraightLine(new Position(5, 2)),
                  "Same column");

            check(!p.isInStraightLine(new Position(3, 3)),
                  "Diagonal positions");
        }

        // ---------- Equality ----------
        {
            Position p1 = new Position(2, 3);
            Position p2 = new Position(2, 3);
            Position p3 = new Position(3, 2);

            check(p1.equals(p2), "Equal coordinates");

            check(!p1.equals(p3), "Different coordinates");

            check(p1.equals(p1), "Same object");

            check(!p1.equals(null), "Null comparison");

            check(!p1.equals("Position"),
                  "Different object type");

            check(p1.hashCode() == p2.hashCode(),
                  "Equal positions have equal hash codes");
        }

        // ---------- Display ----------
        {
            Position p = new Position(2, 3);

            check(p.toString().equals("(2, 3)"),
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