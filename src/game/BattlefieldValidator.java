package game;

import game.board.Battlefield;
import game.board.Position;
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
                               Position destination)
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
        if (!battlefield.isInBounds(destination))
        {
            return false;
        }

        Position start = new Position(character.getRow(),
                                      character.getCol());

        // Staying in the same position is allowed.
        if (start.equals(destination))
        {
            return true;
        }

        // The destination must be empty.
        if (!battlefield.isEmpty(destination))
        {
            return false;
        }

        // Check the minimum possible movement distance.
        if (distance(start, destination) >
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
        visited[start.row()][start.col()] = true;

        while (!queue.isEmpty())
        {
            Position current = queue.remove();

            int row = current.row();
            int col = current.col();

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

                Position next = new Position(nextRow, nextCol);

                // Skip positions outside the board.
                if (!battlefield.isInBounds(next))
                {
                    continue;
                }

                // Skip positions already visited.
                if (visited[nextRow][nextCol])
                {
                    continue;
                }

                // Skip obstacles and occupied squares.
                if (!battlefield.isEmpty(next))
                {
                    continue;
                }

                // Mark the position as visited.
                visited[nextRow][nextCol] = true;

                // Record the number of steps.
                distance[nextRow][nextCol] =
                    distance[row][col] + 1;

                // Add the new position to the queue.
                queue.add(next);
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
        if (!isInStraightLine(start, end))
        {
            return false;
        }

        // Check the maximum attack distance.
        if (distance(start, end) > range)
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

        if (!battlefield.isInBounds(start)
            || !battlefield.isInBounds(end))
        {
            return false;
        }

        // Only horizontal and vertical lines are allowed.
        if (start.equals(end)
            || !isInStraightLine(start, end))
        {
            return false;
        }

        // Determine the direction of the attack.
        int rowStep = Integer.compare(end.row(),
                                      start.row());

        int colStep = Integer.compare(end.col(),
                                      start.col());

        // Begin with the square after the attacker.
        int row = start.row() + rowStep;
        int col = start.col() + colStep;

        // Check every square between start and end.
        while (row != end.row()
               || col != end.col())
        {
            if (!battlefield.isEmpty(new Position(row, col)))
            {
                return false;
            }

            row += rowStep;
            col += colStep;
        }

        // No obstacles or characters block the attack.
        return true;
    }

    // ---------- Position Helpers ----------

    // Calculates the Manhattan distance between two positions.
    private int distance(Position first, Position second)
    {
        return Math.abs(first.row() - second.row())
             + Math.abs(first.col() - second.col());
    }

    // Checks whether two positions share a row or column.
    private boolean isInStraightLine(Position first,
                                     Position second)
    {
        return first.row() == second.row()
            || first.col() == second.col();
    }
}