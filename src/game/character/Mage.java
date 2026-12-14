package game.character;

// Mage: a GameCharacter with the strongest normal attack and the Heal special ability.
// Stats: 60 health, 30 attack, moves 2, attacks adjacent squares (range 1).
//
// Heal:
//  - Restores 20 health to a friendly character within 2 squares. The Mage can heal itself.
//  - Uses the action. Can't go above max health, and can't revive an eliminated character.
//  - Can only be used 2 times per game.
public class Mage extends GameCharacter
{
    // "static final" = one shared constant for all Mages, can't be changed
    public static final int HEAL_AMOUNT = 20;
    public static final int HEAL_RANGE = 2;
    public static final int MAX_HEALS = 2;

    // How many Heals this Mage has left (starts at 2, never goes below 0)
    private int healsRemaining;

    //   name, type, owner, maxHealth, attack, moveRange, attackRange
    // A new Mage starts with both Heals.
    public Mage(int owner)
    {
        super("Mage", "Mage", owner, 60, 30, 2, 1);
        healsRemaining = MAX_HEALS;
    }

    // Lets the menu show how many Heals are left
    public int getHealsRemaining()
    {
        return healsRemaining;
    }

    // ---------- Special ability ----------
    @Override
    public String getSpecialName()
    {
        return "Heal";
    }

    @Override
    public SpecialTarget getSpecialTarget()
    {
        return SpecialTarget.ALLY;    // a friendly character, including the Mage itself
    }

    @Override
    public int getSpecialRange()
    {
        return HEAL_RANGE;
    }

    // Not allowed if eliminated or if both Heals are used up
    @Override
    public boolean canUseSpecial()
    {
        return isAlive() && healsRemaining > 0;
    }

    // useSpecial
    // Heal doesn't need a clear line (only ranged ATTACKS do), just distance,
    // and both positions are stored in GameCharacter. So this method can check
    // the range itself, unlike Power Shot which needs the Battlefield.
    // Separate checks so the player sees the real reason it failed.
    // A Heal only gets used up after the healing actually happens.
    @Override
    public String useSpecial(GameCharacter target)
    {
        if (!isAlive())
        {
            throw new ActionNotAllowedException("This Mage is eliminated and can't use Heal.");
        }
        if (healsRemaining == 0)
        {
            throw new ActionNotAllowedException("Heal can only be used " + MAX_HEALS
                                                + " times per game, and both are used up.");
        }
        if (target == null)
        {
            throw new ActionNotAllowedException("Pick a friendly character to heal.");
        }
        if (isEnemyOf(target))
        {
            throw new ActionNotAllowedException("Heal can't target enemy characters.");
        }
        if (!target.isAlive())
        {
            throw new ActionNotAllowedException("Heal can't revive an eliminated character.");
        }
        // Our choice: don't let the player waste one of only two Heals on nothing.
        // (Same idea as the potion rule: a character at max health can't use a potion.)
        if (target.isFullHealth())
        {
            throw new ActionNotAllowedException("That " + target.getName() + " is already at full health.");
        }
        if (distanceTo(target) > HEAL_RANGE)
        {
            throw new ActionNotAllowedException("That " + target.getName() + " is too far away. Heal reaches "
                                                + HEAL_RANGE + " squares.");
        }

        int healed = target.restoreHealth(HEAL_AMOUNT);   // restoreHealth stops at max health
        healsRemaining--;

        String who = (target == this) ? "itself" : "Player " + target.getOwner() + "'s " + target.getName();
        return "Player " + getOwner() + "'s Mage heals " + who + " for " + healed
             + " health. Heals left: " + healsRemaining + ".";
    }

    // Distance counted the same way as movement: up/down/left/right steps only.
    // Example: (0, 2) to (1, 3) = 1 row + 1 column = 2 squares.
    private int distanceTo(GameCharacter other)
    {
        return Math.abs(getRow() - other.getRow()) + Math.abs(getCol() - other.getCol());
    }

    // toString (override): adds how many Heals are left
    @Override
    public String toString()
    {
        return super.toString() + " [Heals left: " + healsRemaining + "]";
    }
}