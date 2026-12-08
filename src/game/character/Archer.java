package game.character;

// Archer: a long-range GameCharacter with the Power Shot special ability.
// Stats: 70 health, 20 attack, moves 3, attacks up to 3 squares away in a straight line.
//
// Power Shot:
//  - Deals 35 damage to an enemy up to 3 squares away (straight line, nothing in the way).
//  - Uses the action. Can't target allies.
//  - After using it, the Archer must go two full turns without it,
//    and it's available again on the turn after that.
//    Example: used on turn 1 -> not on turns 2 and 3 -> available on turn 4.
public class Archer extends GameCharacter
{
    // "static final" = one shared constant for all Archers, can't be changed
    public static final int POWER_SHOT_DAMAGE = 35;
    public static final int POWER_SHOT_RANGE = 3;

    // 3, not 2: endTurn() also counts down at the end of the SAME turn Power Shot
    // is used, so 3 leaves two full turns without it (timeline above endTurn()).
    private static final int POWER_SHOT_COOLDOWN = 3;

    // How many more end-of-turns must pass before Power Shot is ready. 0 = ready.
    private int powerShotCooldown;

    //   name, type, owner, maxHealth, attack, moveRange, attackRange
    // Power Shot starts ready (cooldown 0).
    public Archer(int owner)
    {
        super("Archer", "Archer", owner, 70, 20, 3, 3);
        powerShotCooldown = 0;
    }

    // Turns left before Power Shot is ready (0 = ready)
    public int getPowerShotCooldown()
    {
        return powerShotCooldown;
    }

    // endTurn (override)
    // The Game calls this at the END of every one of this player's turns,
    // for all of that player's characters (not just the one that acted).
    //
    // Why the cooldown starts at 3 and not 2:
    //   Turn 1: use Power Shot -> cooldown = 3 -> end of turn 1 -> 2
    //   Turn 2: can't use (2)                  -> end of turn 2 -> 1
    //   Turn 3: can't use (1)                  -> end of turn 3 -> 0
    //   Turn 4: ready (0)
    // That matches the rule: two full turns without it, ready on the next one.
    @Override
    public void endTurn()
    {
        super.endTurn();
        if (powerShotCooldown > 0)
        {
            powerShotCooldown--;
        }
    }

    // ---------- Special ability ----------
    @Override
    public String getSpecialName()
    {
        return "Power Shot";
    }

    @Override
    public SpecialTarget getSpecialTarget()
    {
        return SpecialTarget.ENEMY;
    }

    @Override
    public int getSpecialRange()
    {
        return POWER_SHOT_RANGE;    // the Game checks range and line of sight with the Battlefield
    }

    @Override
    public boolean canUseSpecial()
    {
        return isAlive() && powerShotCooldown == 0;
    }

    // useSpecial
    // The Game must first check range and line of sight with the Battlefield.
    // This method checks the rules that only need the characters themselves:
    // cooldown, friendly fire, and that the target is still alive.
    // Damage goes through target.takeDamage(), so the enemy's Shield or Defend
    // still reduces it.
    @Override
    public String useSpecial(GameCharacter target)
    {
        if (!isAlive())
        {
            throw new ActionNotAllowedException("This Archer is eliminated and can't use Power Shot.");
        }
        if (powerShotCooldown > 0)
        {
            throw new ActionNotAllowedException("Power Shot is on cooldown for "
                                                + powerShotCooldown + " more turn(s).");
        }
        if (target == null)
        {
            throw new ActionNotAllowedException("Pick an enemy to target with Power Shot.");
        }
        if (!isEnemyOf(target))
        {
            throw new ActionNotAllowedException("Power Shot can't target your own characters.");
        }
        if (!target.isAlive())
        {
            throw new ActionNotAllowedException("That character is already eliminated.");
        }

        int damageDone = target.takeDamage(POWER_SHOT_DAMAGE);
        powerShotCooldown = POWER_SHOT_COOLDOWN;   // only set after the shot actually happens
        return "Player " + getOwner() + "'s Archer hits Player " + target.getOwner() + "'s "
             + target.getName() + " with Power Shot for " + damageDone + " damage.";
    }

    // toString (override): adds the Power Shot status
    @Override
    public String toString()
    {
        String text = super.toString();
        if (powerShotCooldown == 0)
        {
            text += " [Power Shot ready]";
        }
        else
        {
            text += " [Power Shot in " + powerShotCooldown + " turn(s)]";
        }
        return text;
    }
}
