package game.item;
 
import game.character.GameCharacter;
 
public class HealthPotion extends Item {
    public static final int HEAL_AMOUNT = 30;

    public HealthPotion() {
        super("Health Potion");
    }
 
    @Override
    public boolean canUse(GameCharacter target) {
        // character should be alive and not at full health
        return target.isAlive() && !target.isAtFullHealth();
    }
 
    @Override
    public String use(GameCharacter target) {
        if (!canUse(target)) {
            return target.getName() + " cannot use a Health Potion right now.";
        }
     
        int healed = target.restoreHealth(HEAL_AMOUNT);
        return target.getName() + " drinks a Health Potion and recovers " + healed + " HP";
    }
}
 
