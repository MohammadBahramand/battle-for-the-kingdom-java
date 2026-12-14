package game;

// Position: represents a square on the battlefield.
// Each position contains a row and a column.

public class Position
{
    // ---------- Fields ----------
    private final int row;
    private final int col;

    // ---------- Constructor ----------
    public Position(int row, int col)
    {
        this.row = row;
        this.col = col;
    }

    // ---------- Getters ----------
    public int getRow()
    {
        return row;
    }

    public int getCol()
    {
        return col;
    }

    // ---------- Distance ----------

    // Calculates the Manhattan distance between two positions.
    public int distanceTo(Position other)
    {
        return Math.abs(row - other.row)
             + Math.abs(col - other.col);
    }

    // Checks whether two positions are in the same row or column.
    public boolean isInStraightLine(Position other)
    {
        return row == other.row || col == other.col;
    }

    // ---------- Comparing positions ----------

    @Override
    public boolean equals(Object obj)
    {
        if (this == obj)
        {
            return true;
        }

        if (!(obj instanceof Position))
        {
            return false;
        }

        Position other = (Position) obj;

        return row == other.row && col == other.col;
    }

    // Generates a hash code based on the coordinates.
    @Override
    public int hashCode()
    {
        return 31 * row + col;
    }

    // ---------- Display ----------

    @Override
    public String toString()
    {
        return "(" + row + ", " + col + ")";
    }
}