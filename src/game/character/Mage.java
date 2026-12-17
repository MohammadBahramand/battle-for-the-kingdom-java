package game.character;

public class Mage extends GameCharacter
{

    private final int HEAL_AMOUNT = 20;
    private final int HEAL_RANGE = 2;
    private int healsRemaining = 2;


    public Mage(int owner)
    {
        super("Mage", "Mage", owner, 60, 30, 2, 1);
    }
    


    @Override
    public String getSpecialName()
    {
        return "Heal";
    }

    @Override
    public SpecialTarget getSpecialTarget()
    {
        return SpecialTarget.ALLY;
    }

    @Override
    public int getSpecialRange()
    {
        return HEAL_RANGE;
    }

    @Override
    public boolean canUseSpecial()
    {
        return isAlive() && healsRemaining > 0;
    }

    
    @Override
    public String useSpecial(GameCharacter target)
    {
        if (!isAlive())
        {
            throw new ActionNotAllowedException("This Mage is eliminated and can't use Heal.");
        }
        if (healsRemaining <= 0)
        {
            throw new ActionNotAllowedException("Heal is not available.");
        }
        if (isEnemyOf(target))
        {
            throw new ActionNotAllowedException("Heal can't target enemy characters.");
        }
        if (target == null || !target.isAlive())
        {
            throw new ActionNotAllowedException("Heal can't revive eliminated characters.");
        }


        int healAmount = target.restoreHealth(HEAL_AMOUNT);
        healsRemaining--;
        if (target == this) {
            return "Player " + getOwner() + "'s Mage heals themselves for " + healAmount + " health.";
        } else {
            return "Player " + getOwner() + "'s Mage heals their "+ target.getName() + " for " + healAmount + " health.";
        }
    }

    
    @Override
    public String toString()
    {
        String text = super.toString();
        if (healsRemaining == 0)
        {
            text += " [Heal unavailable]";
        }
        else
        {
            text += " [Heal(s) remaining: " + healsRemaining + "]";
        }
        return text;
    }

}
