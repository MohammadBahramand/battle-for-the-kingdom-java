package game;

// Custom exception: thrown when a move breaks a board rule
// (off the board, onto an obstacle, onto another character, ...).
//
// The menu catches it, prints getMessage(), and lets the player try again
// WITHOUT using up the turn (the assignment requires this).
//
// It extends RuntimeException (an "unchecked" exception), so methods don't need
// "throws" in their headers.
public class InvalidMoveException extends RuntimeException
{
    // Exceptions are Serializable in Java; this version number just stops a compiler warning.
    private static final long serialVersionUID = 1L;

    public InvalidMoveException(String message)
    {
        super(message);   // the message the player will see
    }
}
