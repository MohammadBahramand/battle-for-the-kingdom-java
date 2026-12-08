package game.character;

// Tells the Game/Menu who a special ability is aimed at,
// so the menu knows what to ask the player for.
public enum SpecialTarget
{
    SELF,    // Warrior's Shield: no target to pick
    ENEMY,   // Archer's Power Shot: pick an enemy
    ALLY     // Mage's Heal: pick a friendly character (the Mage itself counts)
}
