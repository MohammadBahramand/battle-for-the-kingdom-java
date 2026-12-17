import game.BattlefieldValidator;
import game.board.Battlefield;
import game.board.Position;
import game.character.*;

// Tests movement validation, BFS, attack range,
// obstacles, occupied squares, and line of sight.

public class BattlefieldValidatorTests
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
        // ---------- Basic movement ----------
        {
            Battlefield board = new Battlefield();

            BattlefieldValidator validator =
                new BattlefieldValidator(board);

            Warrior w = new Warrior(1);

            board.placeCharacter(w, new Position(0, 0));

            check(validator.isValidMove(w, new Position(0, 1)),
                  "Valid horizontal movement");

            check(validator.isValidMove(w, new Position(1, 0)),
                  "Valid vertical movement");

            check(validator.isValidMove(w, new Position(0, 2)),
                  "Movement at maximum range");

            check(!validator.isValidMove(w, new Position(0, 3)),
                  "Movement exceeds range");

            check(validator.isValidMove(w, new Position(0, 0)),
                  "Staying in the same position");

            check(validator.isValidMove(w, new Position(1, 1)),
                  "Movement using two perpendicular steps");

            check(w.getRow() == 0 && w.getCol() == 0,
                  "Validation does not move the character");

            check(board.getCharacterAt(new Position(0, 0)) == w,
                  "Validation does not change the board");
        }

        // ---------- Battlefield boundaries ----------
        {
            Battlefield board = new Battlefield();

            BattlefieldValidator validator =
                new BattlefieldValidator(board);

            Warrior w = new Warrior(1);

            board.placeCharacter(w, new Position(0, 0));

            check(!validator.isValidMove(w, new Position(-1, 0)),
                  "Negative row");

            check(!validator.isValidMove(w, new Position(0, -1)),
                  "Negative column");

            check(!validator.isValidMove(w, new Position(8, 0)),
                  "Row outside battlefield");

            check(!validator.isValidMove(w, new Position(0, 8)),
                  "Column outside battlefield");
        }

        // ---------- Obstacles and BFS ----------
        {
            Battlefield board = new Battlefield();

            BattlefieldValidator validator =
                new BattlefieldValidator(board);

            Archer a = new Archer(1);

            board.placeCharacter(a, new Position(2, 2));

            check(!validator.isValidMove(a, new Position(2, 3)),
                  "Cannot move onto an obstacle");

            check(!validator.isValidMove(a, new Position(2, 4)),
                  "Path around obstacle exceeds range");

            check(validator.isValidMove(a, new Position(3, 4)),
                  "Valid alternative path around obstacle");

            check(validator.isValidMove(a, new Position(1, 4)),
                  "BFS finds another valid path");
        }

        // ---------- Occupied squares ----------
        {
            Battlefield board = new Battlefield();

            BattlefieldValidator validator =
                new BattlefieldValidator(board);

            Archer a = new Archer(1);
            Warrior ally = new Warrior(1);
            Warrior enemy = new Warrior(2);

            board.placeCharacter(a, new Position(0, 0));
            board.placeCharacter(ally, new Position(0, 1));
            board.placeCharacter(enemy, new Position(1, 0));

            check(!validator.isValidMove(a, new Position(0, 1)),
                  "Cannot move onto an ally");

            check(!validator.isValidMove(a, new Position(1, 0)),
                  "Cannot move onto an enemy");

            check(!validator.isValidMove(a, new Position(0, 2)),
                  "Cannot pass through occupied squares");

            check(!validator.isValidMove(a, new Position(1, 1)),
                  "Character has no available path");
        }

        // ---------- Invalid characters ----------
        {
            Battlefield board = new Battlefield();

            BattlefieldValidator validator =
                new BattlefieldValidator(board);

            Warrior w = new Warrior(1);

            check(!validator.isValidMove(null, new Position(0, 1)),
                  "Null character cannot move");

            check(!validator.isValidMove(w, new Position(0, 1)),
                  "Character must be on battlefield");

            board.placeCharacter(w, new Position(0, 0));

            check(!validator.isValidMove(w, null),
                  "Null destination is invalid");

            w.takeDamage(100);

            check(!validator.isValidMove(w, new Position(0, 1)),
                  "Eliminated character cannot move");
        }

        // ---------- Warrior attack range ----------
        {
            Battlefield board = new Battlefield();

            BattlefieldValidator validator =
                new BattlefieldValidator(board);

            Warrior w = new Warrior(1);
            Warrior enemy = new Warrior(2);

            board.placeCharacter(w, new Position(0, 0));
            board.placeCharacter(enemy, new Position(0, 1));

            check(validator.isValidAttack(w, enemy),
                  "Valid adjacent attack");

            board.moveCharacter(enemy, new Position(0, 2));

            check(!validator.isValidAttack(w, enemy),
                  "Warrior attack exceeds range");

            board.moveCharacter(enemy, new Position(1, 1));

            check(!validator.isValidAttack(w, enemy),
                  "Diagonal attack is invalid");
        }

        // ---------- Archer attack range ----------
        {
            Battlefield board = new Battlefield();

            BattlefieldValidator validator =
                new BattlefieldValidator(board);

            Archer a = new Archer(1);
            Warrior enemy = new Warrior(2);

            board.placeCharacter(a, new Position(0, 0));
            board.placeCharacter(enemy, new Position(0, 3));

            check(validator.isValidAttack(a, enemy),
                  "Archer horizontal attack");

            check(validator.isInAttackRange(a, enemy, 3),
                  "Power Shot within range");

            board.moveCharacter(enemy, new Position(3, 0));

            check(validator.isValidAttack(a, enemy),
                  "Archer vertical attack");

            board.moveCharacter(enemy, new Position(0, 4));

            check(!validator.isValidAttack(a, enemy),
                  "Archer attack exceeds range");

            board.moveCharacter(enemy, new Position(1, 1));

            check(!validator.isValidAttack(a, enemy),
                  "Archer cannot attack diagonally");
        }

        // ---------- Attack blocked by obstacle ----------
        {
            Battlefield board = new Battlefield();

            BattlefieldValidator validator =
                new BattlefieldValidator(board);

            Archer a = new Archer(1);
            Warrior enemy = new Warrior(2);

            board.placeCharacter(a, new Position(2, 2));
            board.placeCharacter(enemy, new Position(2, 4));

            check(!validator.isValidAttack(a, enemy),
                  "Obstacle blocks ranged attack");

            check(!validator.isInAttackRange(a, enemy, 3),
                  "Obstacle blocks Power Shot");
        }

        // ---------- Attack blocked by character ----------
        {
            Battlefield board = new Battlefield();

            BattlefieldValidator validator =
                new BattlefieldValidator(board);

            Archer a = new Archer(1);
            Warrior ally = new Warrior(1);
            Warrior enemy = new Warrior(2);

            board.placeCharacter(a, new Position(0, 0));
            board.placeCharacter(ally, new Position(0, 1));
            board.placeCharacter(enemy, new Position(0, 3));

            check(!validator.isValidAttack(a, enemy),
                  "Character blocks ranged attack");

            board.removeCharacter(ally);

            check(validator.isValidAttack(a, enemy),
                  "Attack becomes valid after removing blocker");
        }

        // ---------- Invalid attack targets ----------
        {
            Battlefield board = new Battlefield();

            BattlefieldValidator validator =
                new BattlefieldValidator(board);

            Warrior w = new Warrior(1);
            Archer ally = new Archer(1);
            Warrior enemy = new Warrior(2);

            board.placeCharacter(w, new Position(0, 0));
            board.placeCharacter(ally, new Position(0, 1));
            board.placeCharacter(enemy, new Position(1, 0));

            check(!validator.isValidAttack(w, ally),
                  "Friendly fire is invalid");

            check(!validator.isValidAttack(w, w),
                  "Cannot attack yourself");

            check(!validator.isValidAttack(w, null),
                  "Null attack target");

            enemy.takeDamage(100);

            check(!validator.isValidAttack(w, enemy),
                  "Cannot attack eliminated character");

            w.takeDamage(100);

            check(!validator.isValidAttack(w, ally),
                  "Eliminated character cannot attack");
        }

        // ---------- Line of sight ----------
        {
            Battlefield board = new Battlefield();

            BattlefieldValidator validator =
                new BattlefieldValidator(board);

            check(validator.hasClearLineOfSight(
                      new Position(0, 0),
                      new Position(0, 3)),
                  "Clear horizontal line");

            check(validator.hasClearLineOfSight(
                      new Position(3, 0),
                      new Position(0, 0)),
                  "Clear vertical line in reverse direction");

            check(!validator.hasClearLineOfSight(
                      new Position(0, 0),
                      new Position(2, 2)),
                  "Diagonal line is invalid");

            check(!validator.hasClearLineOfSight(
                      new Position(2, 2),
                      new Position(2, 4)),
                  "Obstacle blocks line of sight");

            check(!validator.hasClearLineOfSight(
                      null, new Position(0, 1)),
                  "Null line start is invalid");

            check(!validator.hasClearLineOfSight(
                      new Position(0, 0),
                      new Position(8, 0)),
                  "Off-board line end is invalid");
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