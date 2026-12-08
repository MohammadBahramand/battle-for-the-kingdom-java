// Tests for the characters: GameCharacter (base), Warrior, and Archer.
// Covers starting stats, damage, Defend, Shield duration, Power Shot cooldown,
// healing limits, friendly fire, and elimination.
//
// Compile and run (from the repo folder):
//   javac -d out src/game/character/*.java tests/FighterTests.java
//   java -cp out FighterTests

import game.character.*;

public class FighterTests
{
    private static int passed = 0;
    private static int failed = 0;

    // Records one test result and prints the name only if it fails
    private static void check(boolean ok, String name)
    {
        if (ok)
        {
            passed++;
        }
        else
        {
            failed++;
            System.out.println("FAIL: " + name);
        }
    }

    // Returns the error message if running the code throws ActionNotAllowedException,
    // or null if it didn't throw. (Runnable lets us pass a block of code as a lambda.)
    private static String errorFrom(Runnable code)
    {
        try
        {
            code.run();
        }
        catch (ActionNotAllowedException e)
        {
            return e.getMessage();
        }
        return null;
    }

    public static void main(String[] args)
    {
        // ---------- Starting stats ----------
        {
            Warrior w = new Warrior(1);
            Archer a = new Archer(2);
            check(w.getType().equals("Warrior") && w.getOwner() == 1, "Warrior type and owner");
            check(w.getHealth() == 100 && w.getMaxHealth() == 100, "Warrior health 100/100");
            check(w.getAttackPower() == 25 && w.getMoveRange() == 2 && w.getAttackRange() == 1,
                  "Warrior attack 25, move 2, range 1");
            check(a.getType().equals("Archer") && a.getOwner() == 2, "Archer type and owner");
            check(a.getHealth() == 70 && a.getMaxHealth() == 70, "Archer health 70/70");
            check(a.getAttackPower() == 20 && a.getMoveRange() == 3 && a.getAttackRange() == 3,
                  "Archer attack 20, move 3, range 3");
            check(w.getSpecialName().equals("Shield") && a.getSpecialName().equals("Power Shot"),
                  "Special ability names");
            check(w.getSymbol() == 'W' && a.getSymbol() == 'a', "Board symbols: P1 uppercase, P2 lowercase");

            boolean badOwnerRejected = false;
            try
            {
                new Warrior(3);
            }
            catch (IllegalArgumentException e)
            {
                badOwnerRejected = true;
            }
            check(badOwnerRejected, "Owner must be 1 or 2");
        }

        // ---------- Normal attacks, friendly fire, and elimination ----------
        {
            Warrior attacker = new Warrior(1);
            Warrior teammate = new Warrior(1);
            Archer target = new Archer(2);
            check(errorFrom(() -> attacker.attack(teammate)) != null, "Can't attack your own character");
            check(teammate.getHealth() == 100, "Failed friendly attack does no damage");
            check(attacker.attack(target) == 25 && target.getHealth() == 45, "Normal attack does 25");
            attacker.attack(target);
            check(target.getHealth() == 20, "Second attack leaves 20");
            attacker.attack(target);
            check(target.getHealth() == 0, "Health stops at 0, not negative");
            check(!target.isAlive(), "Character at 0 health is eliminated");
            check(target.takeDamage(10) == 0, "Eliminated character takes no more damage");
            check(errorFrom(() -> attacker.attack(target)) != null, "Can't attack an eliminated character");
        }

        // ---------- Defend (25% less, rounded down) ----------
        {
            Warrior attacker = new Warrior(1);
            Archer target = new Archer(2);
            target.defend();
            check(target.isDefending(), "Defend turns on");
            check(attacker.attack(target) == 18, "Defend: 25 damage -> 18");
            check(!target.isDefending(), "Defend ends after taking damage");
            check(attacker.attack(target) == 25, "Next hit does full damage");

            target.defend();
            target.startTurn();
            check(!target.isDefending(), "Defend ends at the start of the next turn");
        }

        // ---------- Shield (50% less, rounded down) ----------
        {
            Warrior attacker = new Warrior(2);
            Warrior w = new Warrior(1);
            GameCharacter asBase = w;   // base-class reference to a Warrior (polymorphism)

            check(asBase.canUseSpecial(), "Shield is available at the start");
            asBase.useSpecial(null);    // runs Warrior's useSpecial (dynamic dispatch)
            check(w.isShieldActive(), "Shield turns on");
            check(errorFrom(() -> w.useSpecial(w)) != null, "Can't use Shield while it's already up");
            check(errorFrom(() -> w.defend()) != null, "Can't Defend while Shield is up");
            check(attacker.attack(w) == 12, "Shield: 25 damage -> 12");
            check(!w.isShieldActive(), "Shield ends after taking damage");
            check(attacker.attack(w) == 25, "Next hit does full damage");

            w.useSpecial(w);
            w.startTurn();
            check(!w.isShieldActive(), "Shield ends at the start of the Warrior's next turn");

            w.defend();
            check(!w.canUseSpecial(), "Can't combine Shield with Defend");
        }

        // ---------- Power Shot (35 damage, cooldown) ----------
        {
            Archer a = new Archer(1);
            Archer teammate = new Archer(1);
            Warrior enemy = new Warrior(2);

            check(errorFrom(() -> a.useSpecial(teammate)) != null, "Power Shot can't target allies");
            check(a.canUseSpecial(), "A failed Power Shot doesn't start the cooldown");

            // Turn 1: fire
            a.useSpecial(enemy);
            check(enemy.getHealth() == 65, "Power Shot does 35");
            a.endTurn();
            // Turn 2
            check(!a.canUseSpecial(), "Power Shot unavailable on the 1st turn after");
            check(errorFrom(() -> a.useSpecial(enemy)) != null, "Using Power Shot on cooldown throws");
            a.endTurn();
            // Turn 3
            check(!a.canUseSpecial(), "Power Shot unavailable on the 2nd turn after");
            a.endTurn();
            // Turn 4
            check(a.canUseSpecial(), "Power Shot available again on the 3rd turn after");

            enemy.useSpecial(enemy);
            a.useSpecial(enemy);
            check(enemy.getHealth() == 65 - 17, "Shield reduces Power Shot: 35 -> 17");
        }

        // ---------- Healing limits (used by potions and Heal) ----------
        {
            Warrior w = new Warrior(1);
            check(w.isFullHealth(), "Starts at full health");
            w.takeDamage(30);
            check(w.restoreHealth(20) == 20 && w.getHealth() == 90, "Restores 20");
            check(w.restoreHealth(30) == 10 && w.getHealth() == 100, "Can't go above max health");

            Archer a = new Archer(2);
            a.takeDamage(100);
            check(a.restoreHealth(20) == 0 && !a.isAlive(), "Can't revive an eliminated character");

            // Eliminated characters can't use specials, and get the right message
            Warrior enemy = new Warrior(1);
            String message = errorFrom(() -> a.useSpecial(enemy));
            check(message != null && message.contains("eliminated"), "Eliminated Archer gets 'eliminated' message");

            Warrior deadWarrior = new Warrior(1);
            deadWarrior.takeDamage(100);
            message = errorFrom(() -> deadWarrior.useSpecial(deadWarrior));
            check(message != null && message.contains("eliminated"), "Eliminated Warrior gets 'eliminated' message");
        }

        // ---------- Printing with toString() ----------
        {
            Warrior w = new Warrior(1);
            w.setPosition(0, 0);
            w.useSpecial(w);
            String text = w.toString();
            check(text.contains("HP: 100/100") && text.contains("at (0, 0)"), "toString shows health and position");
            check(text.contains("[Shield up]"), "toString uses Warrior's override");
        }

        System.out.println(passed + " passed, " + failed + " failed");
        if (failed > 0)
        {
            System.exit(1);
        }
    }
}
