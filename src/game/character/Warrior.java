package game.character;

// Warrior: a GameCharacter with high health and the Shield special ability.
// Stats: 100 health, 25 attack, moves 2, attacks adjacent squares (range 1).
//
// Shield:
//  - Uses the action. The next successful enemy hit does 50% less damage (rounded down).
//  - Ends when the Warrior takes damage OR at the start of the Warrior's next turn.
//  - Can be used again later, but not while it's already up.
//  - Can't be combined with Defend.
public class Warrior extends GameCharacter    // "extends" = a Warrior IS-A GameCharacter
{
    private boolean shieldActive;   // true while Shield is up

    // Only the owner is needed. A Warrior's stats are always the same.
    // super(...) calls the GameCharacter constructor:
    //   name, type, owner, maxHealth, attack, moveRange, attackRange
    public Warrior(int owner)
    {
        super("Warrior", "Warrior", owner, 100, 25, 2, 1);
        shieldActive = false;
    }

    // Lets the menu show whether the Shield is up
    public boolean isShieldActive()
    {
        return shieldActive;
    }

    // reduceDamage (override)
    // Shield: 50% less damage, rounded down. Example: 25 -> 25 * 50 / 100 = 12.
    // The Shield is used up by this hit.
    // If there's no Shield, call GameCharacter's version so Defend still works.
    @Override
    protected int reduceDamage(int damage)
    {
        if (shieldActive)
        {
            shieldActive = false;              // Shield expires once damage is received
            return damage * 50 / 100;
        }
        return super.reduceDamage(damage);     // no Shield: normal Defend rules
    }

    // startTurn (override)
    // First do everything GameCharacter.startTurn() does (end Defend),
    // then also drop the Shield.
    @Override
    public void startTurn()
    {
        super.startTurn();
        shieldActive = false;
    }

    // defend (override)
    // Defend can't be combined with Shield, so block it while Shield is up.
    @Override
    public void defend()
    {
        if (shieldActive)
        {
            throw new ActionNotAllowedException("Defend can't be combined with Shield.");
        }
        super.defend();
    }

    // ---------- Special ability (fills in GameCharacter's abstract methods) ----------
    @Override
    public String getSpecialName()
    {
        return "Shield";
    }

    @Override
    public SpecialTarget getSpecialTarget()
    {
        return SpecialTarget.SELF;    // Shield only affects the Warrior itself
    }

    @Override
    public int getSpecialRange()
    {
        return 0;                     // no target square needed
    }

    // Not allowed if eliminated, if the Shield is already up,
    // or if the Warrior is Defending (Shield and Defend can't be combined).
    @Override
    public boolean canUseSpecial()
    {
        return isAlive() && !shieldActive && !isDefending();
    }

    // useSpecial
    // The target parameter isn't used because Shield targets the Warrior itself
    // (the Game can pass the Warrior or null). It's still in the parameter list
    // because the override must have the same signature as the abstract method.
    // Separate checks so the player sees the real reason it failed.
    @Override
    public String useSpecial(GameCharacter target)
    {
        if (!isAlive())
        {
            throw new ActionNotAllowedException("This Warrior is eliminated and can't use Shield.");
        }
        if (shieldActive)
        {
            throw new ActionNotAllowedException("Shield is already up.");
        }
        if (isDefending())
        {
            throw new ActionNotAllowedException("Shield can't be combined with Defend.");
        }

        shieldActive = true;
        return "Player " + getOwner() + "'s Warrior raises a Shield. The next hit does 50% less damage.";
    }

    // toString (override): the normal line from GameCharacter, plus the Shield status
    @Override
    public String toString()
    {
        String text = super.toString();
        if (shieldActive)
        {
            text += " [Shield up]";
        }
        return text;
    }
}
