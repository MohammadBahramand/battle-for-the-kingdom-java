package game.character;

// Custom exception: thrown when a character is asked to do something the rules don't allow
// (Shield already up, Power Shot on cooldown, friendly fire, acting while eliminated, ...).
//
// The menu catches it, prints getMessage(), and lets the player pick again
// WITHOUT using up the turn (the assignment requires this).
//
// It extends RuntimeException (an "unchecked" exception), so methods don't need
// "throws" in their headers. If the team makes a shared base exception
// (for example GameException), change "extends RuntimeException" to extend that instead.
public class ActionNotAllowedException extends RuntimeException
{
    // Exceptions are Serializable in Java; this version number just stops a compiler warning.
    private static final long serialVersionUID = 1L;

    public ActionNotAllowedException(String message)
    {
        super(message);   // the message the player will see
    }
}
