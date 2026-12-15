package game.item;
 
import game.character.GameCharacter;
 
public abstract class Item {
    private final String name;
 
    public Item(String name) {
        this.name = name;
    }
 
    public String getName() {
        return name;
    }
 
    // true if it is able to be used on the target
    public abstract boolean canUse(GameCharacter target);
 
    // applies the item's effect on the target
    public abstract String use(GameCharacter target);
}
