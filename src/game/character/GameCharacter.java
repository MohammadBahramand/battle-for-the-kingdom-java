package game.character;

// GameCharacter: the ABSTRACT base class for Warrior, Archer, and Mage.
// It holds everything all three have in common (health, attack, movement,
// position, Defend) and declares the special ability as abstract methods
// that each subclass must fill in.
//
// Why "GameCharacter" and not "Character"?
// Java already has a built-in class called java.lang.Character (for single chars),
// and it's imported automatically everywhere. Naming ours "Character" would clash
// with it and cause confusing errors, so we use GameCharacter.
//
// Because the class is abstract, you can't write "new GameCharacter(...)".
// You can only create a Warrior, Archer, or Mage.
public abstract class GameCharacter
{
    // ---------- Fields ----------
    // All private, so only GameCharacter's own methods can change them.
    // This is what keeps health from ever going below 0 or above max (encapsulation).
    // "final" = set once in the constructor and never changed after that.
    private final String name;        // e.g. "Warrior"
    private final String type;        // "Warrior", "Archer", or "Mage"
    private final int owner;          // 1 = Player 1, 2 = Player 2
    private int health;               // current health, always between 0 and maxHealth
    private final int maxHealth;
    private final int attackPower;    // damage of a normal attack
    private final int moveRange;      // how many squares it can move per turn
    private final int attackRange;    // 1 for Warrior/Mage (adjacent), 3 for Archer
    private int row;                  // where it is on the board (-1 = not placed yet)
    private int col;
    private boolean defending;        // true after the Defend action, until hit or next turn starts

    // TODO: once Inventory.java is written by the items person, add these two lines
    // (plus "import game.item.Inventory;" at the top):
    //   private final Inventory inventory = new Inventory();   // composition: a character HAS an inventory
    //   public Inventory getInventory() { return inventory; }

    // ---------- Constructor ----------
    // "protected" = only subclasses (Warrior, Archer, Mage) can call it, through super(...).
    // Each subclass passes in its own fixed stats.
    // A character starts at full health, not defending, and not on the board yet.
    protected GameCharacter(String name, String type, int owner,
                            int maxHealth, int attackPower, int moveRange, int attackRange)
    {
        // Only Player 1 or Player 2 can own a character
        if (owner != 1 && owner != 2)
        {
            throw new IllegalArgumentException("Owner must be 1 or 2");
        }

        this.name = name;
        this.type = type;
        this.owner = owner;
        this.maxHealth = maxHealth;
        this.health = maxHealth;        // start at full health
        this.attackPower = attackPower;
        this.moveRange = moveRange;
        this.attackRange = attackRange;
        this.row = -1;                  // the Battlefield sets the real position when it places us
        this.col = -1;
        this.defending = false;
    }

    // ---------- Getters ----------
    public String getName()       { return name; }
    public String getType()       { return type; }
    public int getOwner()         { return owner; }
    public int getHealth()        { return health; }
    public int getMaxHealth()     { return maxHealth; }
    public int getAttackPower()   { return attackPower; }
    public int getMoveRange()     { return moveRange; }
    public int getAttackRange()   { return attackRange; }
    public int getRow()           { return row; }
    public int getCol()           { return col; }
    public boolean isDefending()  { return defending; }

    // The Battlefield calls this whenever it places or moves the character
    public void setPosition(int row, int col)
    {
        this.row = row;
        this.col = col;
    }

    // The letter the board prints: uppercase for Player 1 (W, A, M),
    // lowercase for Player 2 (w, a, m), like the layout in the assignment.
    public char getSymbol()
    {
        char letter = type.charAt(0);
        return owner == 1 ? Character.toUpperCase(letter) : Character.toLowerCase(letter);
    }

    // ---------- Health checks ----------
    public boolean isAlive()
    {
        return health > 0;
    }

    // A character at max health can't use a potion
    public boolean isFullHealth()
    {
        return health == maxHealth;
    }

    // True if the other character belongs to the other player
    public boolean isEnemyOf(GameCharacter other)
    {
        return other != null && other.owner != this.owner;
    }

    // ---------- Combat ----------

    // reduceDamage (protected): takes the raw incoming damage and returns how much gets through.
    // Base version handles Defend: 25% less, rounded down.
    //   Example: 25 damage -> 25 * 75 / 100 = 18 (integer division rounds down).
    // Defend is used up by this hit.
    // Warrior overrides this method to add Shield (50% less).
    protected int reduceDamage(int damage)
    {
        if (defending)
        {
            defending = false;           // Defend expires once damage is received
            return damage * 75 / 100;
        }
        return damage;
    }

    // takeDamage:
    // 1. Ignore it if already eliminated or the damage isn't positive.
    // 2. Let reduceDamage() apply Defend (or Shield, for a Warrior).
    //    Because reduceDamage() is overridden in Warrior, Java calls the Warrior
    //    version when "this" is really a Warrior (dynamic dispatch / polymorphism).
    // 3. Subtract, but never let health go below 0.
    // Returns how much health was actually lost.
    public int takeDamage(int damage)
    {
        if (!isAlive() || damage <= 0)
        {
            return 0;
        }

        int finalDamage = reduceDamage(damage);

        int healthBefore = health;
        health -= finalDamage;
        if (health < 0)
        {
            health = 0;                  // health can't go below zero
        }
        return healthBefore - health;
    }

    // restoreHealth: used by potions and the Mage's Heal.
    // Can't go above maxHealth, and can't revive an eliminated character.
    // Returns how much health was actually restored.
    public int restoreHealth(int amount)
    {
        if (!isAlive() || amount <= 0)
        {
            return 0;
        }

        int healthBefore = health;
        health += amount;
        if (health > maxHealth)
        {
            health = maxHealth;          // can't go over max
        }
        return health - healthBefore;
    }

    // attack: normal attack using this character's attackPower.
    // This method checks the rules that only need the two characters
    // (both alive, no friendly fire). The Game must check range and
    // line of sight with the Battlefield BEFORE calling this.
    // Returns the damage the target actually lost.
    public int attack(GameCharacter target)
    {
        if (!isAlive())
        {
            throw new ActionNotAllowedException(name + " is eliminated and can't attack.");
        }
        if (target == null || !target.isAlive())
        {
            throw new ActionNotAllowedException("That character is already eliminated.");
        }
        if (!isEnemyOf(target))
        {
            throw new ActionNotAllowedException("You can't attack your own characters.");
        }
        return target.takeDamage(attackPower);
    }

    // defend: the Defend action. The next successful enemy hit does 25% less damage.
    public void defend()
    {
        if (!isAlive())
        {
            throw new ActionNotAllowedException(name + " is eliminated and can't defend.");
        }
        defending = true;
    }

    // ---------- Turn hooks ----------
    // The Game calls startTurn() on each of the current player's characters when
    // their turn begins, and endTurn() on each of them when it ends.
    // Base startTurn() makes Defend expire ("at the beginning of that character's next turn").
    // Subclasses override these: Warrior for Shield, Archer for the Power Shot cooldown.
    public void startTurn()
    {
        defending = false;
    }

    public void endTurn()
    {
        // Nothing for the base class.
    }

    // ---------- Special ability (abstract = each subclass MUST write its own) ----------
    public abstract String getSpecialName();          // "Shield", "Power Shot", "Heal"
    public abstract SpecialTarget getSpecialTarget(); // SELF, ENEMY, or ALLY
    public abstract int getSpecialRange();            // 0 for Shield, 3 for Power Shot, 2 for Heal
    public abstract boolean canUseSpecial();          // false if on cooldown, out of uses, or already active

    // Does the ability and returns a message for the menu to print.
    // Throws ActionNotAllowedException if it can't be used, so the menu can show
    // the error and let the player choose again without losing the turn.
    public abstract String useSpecial(GameCharacter target);

    // ---------- Printing ----------
    // Overrides Object.toString(), so  System.out.println(character)  prints this.
    // Subclasses override it again to add their own status (e.g. "[Shield up]").
    // Example:  Warrior (Player 1)  HP: 75/100  at (0, 0) [Defending]
    @Override
    public String toString()
    {
        String text = name + " (Player " + owner + ")  HP: " + health + "/" + maxHealth
                    + "  at (" + row + ", " + col + ")";
        if (!isAlive())
        {
            text += " [Eliminated]";
        }
        if (defending)
        {
            text += " [Defending]";
        }
        return text;
    }
}
