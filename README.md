# Battle for the Kingdom

Battle for the Kingdom is a local two-player strategy game written in Java. Each player controls a Warrior, an Archer, and a Mage on an 8×8 battlefield. Blue goes first, and the match ends when one team has no surviving characters.

## Build and run

Use JDK 17 or later and run the commands from the project root. The game uses Swing and has no external dependencies.

**Windows (PowerShell)**

```powershell
javac --release 17 -encoding UTF-8 -d out (Get-ChildItem -Path src,tests -Recurse -Filter *.java).FullName
java -cp out app.Main
```

**macOS or Linux**

```sh
find src tests -name '*.java' -print0 | xargs -0 javac --release 17 -encoding UTF-8 -d out
java -cp out app.Main
```

## How to play

1. Click a character on the current player's team. The left panel shows the active player, turn, selected character, and inventory. Each piece shows its class initial and current HP.
2. Optionally click **Move**, then choose a destination highlighted in green. You can switch to another friendly character before committing an action. After a successful move, that character completes the turn.
3. Choose one action. **Attack** and the Archer's **Power Shot** show attack range in red. An attack needs a valid enemy target and a clear line. **Skill** activates the Warrior's Shield or lets the Mage heal a friendly character, including itself.
4. Use **Defend** to reduce the next hit, **Potion** to restore health, **Transfer** to give an item to an adjacent ally with inventory space, or **Pass** to end the turn. Press **Esc** to cancel target selection. An invalid action can be retried in the same turn.

| Character | Max HP | Attack | Movement | Attack range | Skill |
| --- | ---: | ---: | ---: | ---: | --- |
| Warrior | 100 | 25 | 2 | 1 | Shield halves the next hit |
| Archer | 70 | 20 | 3 | 3 | Power Shot deals 35 base damage and has a two-turn cooldown |
| Mage | 60 | 30 | 2 | 1 | Heal restores up to 20 HP within 2 squares, twice per match |

## Architecture

- [Application](src/app/Application.java) receives player requests from Swing, calls the game logic, and returns a snapshot with feedback.
- [Game](src/game/Game.java) owns the match, controls turn order, and coordinates the board, characters, and inventories. [BattlefieldValidator](src/game/BattlefieldValidator.java) checks movement paths, attack range, and line of sight.
- [GameFrame](src/ui/GameFrame.java) handles buttons, target selection, and dialogs. The battlefield and match information panels render the latest snapshot.

The [initial UML](docs/uml/UML.md) records the team's starting design and division of work. Ghazal and Mahsid focused on characters, Mohammad and Devon on game rules and items, and Akeli and a teammate on the board and interface.

