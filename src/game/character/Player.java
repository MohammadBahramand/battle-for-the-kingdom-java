package game.character;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Player: one of the two people playing. Each Player owns exactly three characters:
// one Warrior, one Archer, and one Mage.
//
// Composition: the Player creates its own characters in the constructor, so they
// belong to this Player for the whole game, and their owner number always matches.
// Nobody outside can add or remove characters (getCharacters() is read-only).
public class Player
{
    // ---------- Fields ----------
    private final int id;          // 1 or 2, the same number as each character's getOwner()
    private final String name;     // e.g. "Player 1"

    // Direct references, so the Game can reach a specific character
    // (for example to give the Warrior and Archer their starting potions)
    private final Warrior warrior;
    private final Archer archer;
    private final Mage mage;

    // The same three objects again, in a List so we can loop over them.
    // The list holds GameCharacter references (base class), so one loop works for
    // all three types, and Java runs each subclass's own version (polymorphism).
    // Order: 1 = Warrior, 2 = Archer, 3 = Mage (the menu numbers).
    private final List<GameCharacter> characters;

    // ---------- Constructors ----------
    // Name given: for example  new Player(1, "Ghazal")
    public Player(int id, String name)
    {
        // Only Player 1 or Player 2 exist
        if (id != 1 && id != 2)
        {
            throw new IllegalArgumentException("Player id must be 1 or 2");
        }

        this.id = id;
        this.name = name;

        warrior = new Warrior(id);
        archer = new Archer(id);
        mage = new Mage(id);

        characters = new ArrayList<>();
        characters.add(warrior);
        characters.add(archer);
        characters.add(mage);
    }

    // No name given: for example  new Player(1)  is named "Player 1".
    // this(...) calls the other constructor so the setup code is only written once.
    public Player(int id)
    {
        this(id, "Player " + id);
    }

    // ---------- Getters ----------
    public int getId()            { return id; }
    public String getName()       { return name; }
    public Warrior getWarrior()   { return warrior; }
    public Archer getArcher()     { return archer; }
    public Mage getMage()         { return mage; }

    // All three characters, eliminated ones included.
    // unmodifiableList = callers can read it but can't add or remove characters
    // (they get an UnsupportedOperationException if they try). Encapsulation.
    public List<GameCharacter> getCharacters()
    {
        return Collections.unmodifiableList(characters);
    }

    // Only the characters still in the game (a new list each time)
    public List<GameCharacter> getAliveCharacters()
    {
        List<GameCharacter> alive = new ArrayList<>();
        for (GameCharacter c : characters)
        {
            if (c.isAlive())
            {
                alive.add(c);
            }
        }
        return alive;
    }

    // True if this Player still has at least one character alive.
    // The Game uses this to check for victory: if it's false, the other player wins.
    public boolean hasSurvivors()
    {
        for (GameCharacter c : characters)
        {
            if (c.isAlive())
            {
                return true;
            }
        }
        return false;
    }

    // True if the character belongs to this Player
    // (so the Game can stop Player 1 from choosing Player 2's characters)
    public boolean owns(GameCharacter c)
    {
        return characters.contains(c);
    }

    // ---------- Character selection ----------
    // number = what the player typed in the menu: 1 = Warrior, 2 = Archer, 3 = Mage.
    // The numbers never change during the game, even after a character is eliminated.
    // Throws ActionNotAllowedException so the menu can show the error and ask again.
    public GameCharacter selectCharacter(int number)
    {
        if (number < 1 || number > characters.size())
        {
            throw new ActionNotAllowedException("There is no character number " + number
                                                + ". Pick 1 to " + characters.size() + ".");
        }

        GameCharacter chosen = characters.get(number - 1);   // the list starts at index 0
        if (!chosen.isAlive())
        {
            throw new ActionNotAllowedException("Your " + chosen.getName()
                                                + " is eliminated. Pick another character.");
        }
        return chosen;
    }

    // ---------- Turn hooks ----------
    // The Game calls startTurn() when this Player's turn begins and endTurn() when it ends.
    // Every character gets the call, not just the one that acted:
    //   startTurn: Defend and Shield end ("at the beginning of that character's next turn")
    //   endTurn:   the Archer's Power Shot cooldown counts down
    public void startTurn()
    {
        for (GameCharacter c : characters)
        {
            c.startTurn();
        }
    }

    public void endTurn()
    {
        for (GameCharacter c : characters)
        {
            c.endTurn();
        }
    }

    // Example:  Player 1 (2 of 3 characters alive)
    @Override
    public String toString()
    {
        return name + " (" + getAliveCharacters().size() + " of " + characters.size() + " characters alive)";
    }
}