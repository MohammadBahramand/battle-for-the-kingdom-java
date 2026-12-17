package game.item;

import java.util.ArrayList;
import java.util.List;

public class Inventory {
    public static final int MAX_CAPACITY = 3;
    private final List<Item> items = new ArrayList<>();

    public void addItem(Item item) {
        if (isFull()) {
            System.out.println("Inventory is full");
            return;
        }
        
        items.add(item);
    }

    // removes the item from the inventory and returns it
    public Item takeItem(int index) {
        return items.remove(index);
    }

    // returns the item from the inventory
    public Item getItem(int index) {
        return items.get(index);
    }

    public void transferTo(Inventory other, int index) {
        if (other.isFull()) {
            System.out.println("Receiver's inventory is full");
            return;
        }
        other.addItem(takeItem(index));
    }

    public boolean isFull() {
        return items.size() >= MAX_CAPACITY;
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public int size() {
        return items.size();
    }

    // returns a copy of items in inventory
    public List<Item> getItems() {
        return new ArrayList<>(items);
    }
}
