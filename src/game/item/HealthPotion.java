package game.item;
 
import game.character.GameCharacter;
 
public class HealthPotion implements Item {
 
    public static final int HEAL_AMOUNT = 30;
 
    @Override
    public String getName() {
        return "Health Potion";
    }
 
    @Override
    public boolean canUse(GameCharacter user) {
        // character should be alive and not at full health
        return user.isAlive() && !user.isAtFullHealth();
    }
 
    @Override
    public String use(GameCharacter user) {
        int healed = user.restoreHealth(HEAL_AMOUNT);
        return user.getName() + " drinks a Health Potion and recovers " + healed + " HP";
    }
}
 
