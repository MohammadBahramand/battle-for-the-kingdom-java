package game;

import game.character.GameCharacter;
import java.util.Queue;
import java.util.LinkedList;

// BattlefieldValidator: validates movement and attack rules.
// This class checks the rules without changing the battlefield.

public class BattlefieldValidator
{
    // ---------- Fields ----------
    private final Battlefield battlefield;

    // Four possible movement directions:
    // Up, Down, Left, Right
    private static final int[][] DIRECTIONS =
    {
        {-1, 0},
        {1, 0},
        {0, -1},
        {0, 1}
    };

    // ---------- Constructor ----------
    public BattlefieldValidator(Battlefield battlefield)
    {
        if (battlefield == null)
        {
            throw new IllegalArgumentException(
                "Battlefield cannot be null.");
        }

        this.battlefield = battlefield;
    }

    // ---------- Movement Validation ----------

    // Checks whether a character can legally move
    // to the requested destination.
    public boolean isValidMove(GameCharacter character,
                               int newRow, int newCol)
    {
        // The character must exist and be alive.
        if (character == null || !character.isAlive())
        {
            return false;
        }

        // The character must be on the battlefield.
        if (!battlefield.isOnBoard(character))
        {
            return false;
        }

        // The destination must be inside the board.
        if (!battlefield.isInBounds(newRow, newCol))
        {
            return false;
        }

        Position start = new Position(character.getRow(),
                                      character.getCol());

        Position destination = new Position(newRow, newCol);

        // Staying in the same position is allowed.
        if (start.equals(destination))
        {
            return true;
        }

        // The destination must be empty.
        if (!battlefield.isEmpty(newRow, newCol))
        {
            return false;
        }

        // Check the minimum possible movement distance.
        if (start.distanceTo(destination) >
            character.getMoveRange())
        {
            return false;
        }

        // Check if a valid path exists.
        return hasValidPath(start, destination,
                            character.getMoveRange());
    }

    // ---------- BFS Path Validation ----------

    // Uses Breadth-First Search to find a valid path
    // within the character's movement range.
    private boolean hasValidPath(Position start,
                                 Position destination,
                                 int maxSteps)
    {
        boolean[][] visited =
            new boolean[Battlefield.SIZE][Battlefield.SIZE];

        int[][] distance =
            new int[Battlefield.SIZE][Battlefield.SIZE];

        Queue<Position> queue = new LinkedList<>();

        // Add the starting position to the queue.
        queue.add(start);
        visited[start.getRow()][start.getCol()] = true;

        while (!queue.isEmpty())
        {
            Position current = queue.remove();

            int row = current.getRow();
            int col = current.getCol();

            // The destination has been reached.
            if (current.equals(destination))
            {
                return true;
            }

            // Do not exceed the movement limit.
            if (distance[row][col] >= maxSteps)
            {
                continue;
            }

            // Explore all four possible directions.
            for (int[] direction : DIRECTIONS)
            {
                int nextRow = row + direction[0];
                int nextCol = col + direction[1];

                // Skip positions outside the board.
                if (!battlefield.isInBounds(nextRow,
                                            nextCol))
                {
                    continue;
                }

                // Skip positions already visited.
                if (visited[nextRow][nextCol])
                {
                    continue;
                }

                // Skip obstacles and occupied squares.
                if (!battlefield.isEmpty(nextRow, nextCol))
                {
                    continue;
                }

                // Mark the position as visited.
                visited[nextRow][nextCol] = true;

                // Record the number of steps.
                distance[nextRow][nextCol] =
                    distance[row][col] + 1;

                // Add the new position to the queue.
                queue.add(new Position(nextRow, nextCol));
            }
        }

        // No valid path was found.
        return false;
    }

    // ---------- Attack Validation ----------

    // Checks whether a normal attack is valid.
    public boolean isValidAttack(GameCharacter attacker,
                                 GameCharacter target)
    {
        // Both characters must exist and be alive.
        if (attacker == null || target == null)
        {
            return false;
        }

        if (!attacker.isAlive() || !target.isAlive())
        {
            return false;
        }

        // Both characters must be on the board.
        if (!battlefield.isOnBoard(attacker)
            || !battlefield.isOnBoard(target))
        {
            return false;
        }

        // Friendly fire is not allowed.
        if (!attacker.isEnemyOf(target))
        {
            return false;
        }

        // Check attack range and line of sight.
        return isInAttackRange(attacker, target,
                               attacker.getAttackRange());
    }

    // Checks distance, direction, and line of sight.
    // Also supports special attacks such as Power Shot.
    public boolean isInAttackRange(GameCharacter attacker,
                                   GameCharacter target,
                                   int range)
    {
        if (attacker == null || target == null)
        {
            return false;
        }

        if (!attacker.isAlive() || !target.isAlive())
        {
            return false;
        }

        if (!battlefield.isOnBoard(attacker)
            || !battlefield.isOnBoard(target))
        {
            return false;
        }

        Position start = new Position(attacker.getRow(),
                                      attacker.getCol());

        Position end = new Position(target.getRow(),
                                    target.getCol());

        // Attacking the same square is not allowed.
        if (start.equals(end))
        {
            return false;
        }

        // Diagonal attacks are not allowed.
        if (!start.isInStraightLine(end))
        {
            return false;
        }

        // Check the maximum attack distance.
        if (start.distanceTo(end) > range)
        {
            return false;
        }

        return hasClearLineOfSight(start, end);
    }

    // ---------- Line of Sight ----------

    // Checks for obstacles or characters between
    // the attacker and the target.
    public boolean hasClearLineOfSight(Position start,
                                       Position end)
    {
        if (start == null || end == null)
        {
            return false;
        }

        if (!battlefield.isInBounds(start.getRow(),
                                    start.getCol())
            || !battlefield.isInBounds(end.getRow(),
                                       end.getCol()))
        {
            return false;
        }

        // Only horizontal and vertical lines are allowed.
        if (start.equals(end)
            || !start.isInStraightLine(end))
        {
            return false;
        }

        // Determine the direction of the attack.
        int rowStep = Integer.compare(end.getRow(),
                                      start.getRow());

        int colStep = Integer.compare(end.getCol(),
                                      start.getCol());

        // Begin with the square after the attacker.
        int row = start.getRow() + rowStep;
        int col = start.getCol() + colStep;

        // Check every square between start and end.
        while (row != end.getRow()
               || col != end.getCol())
        {
            if (!battlefield.isEmpty(row, col))
            {
                return false;
            }

            row += rowStep;
            col += colStep;
        }

        // No obstacles or characters block the attack.
        return true;
    }
}