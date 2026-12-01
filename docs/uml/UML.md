# Battle for the Kingdom — UML Class Diagrams

Initial (Week 1) design. GitHub renders these Mermaid blocks as diagrams automatically.

| Color | Group | Members | Packages |
|---|---|---|---|
| Blue | 1 — Characters | Ghazal, Mahsid | `characters` |
| Green | 2 — Game rules & items | Mohammad, Devon | `game`, `actions`, `items`, `exceptions` |
| Amber | 3 — Board & interface | Akeli, teammate | `board`, `ui` |

| Who | Classes |
|---|---|
| Ghazal or Mahsid | `Character`, `Player`, `CharacterType`, `ProtectionType`, `TargetType` |
| Ghazal or Mahsid | `Warrior`, `Archer`, `Mage` |
| Mohammad | `Game`, `Main`, `Action` + 6 action classes (+ integration) |
| Devon | `Item`, `HealthPotion`, `Inventory`, `GameException` + 5 subclasses |
| Akeli or teammate | `Position`, `Cell`, `Battlefield` |
| Akeli or teammate | `Menu` |

In the per-group diagrams, dashed white boxes are classes owned by another group.

## Full class diagram

```mermaid
classDiagram
direction TB

%% ================= GROUP 1 - CHARACTERS (Ghazal & Mahsid) =================
namespace characters {
  class Character {
    <<abstract>>
    -String name
    -CharacterType type
    -Player owner
    -int currentHealth
    -int maxHealth
    -int attackPower
    -int movementRange
    -int attackRange
    -Position position
    -Inventory inventory
    -ProtectionType protection
    #Character(name, type, owner, maxHealth, attack, move, range)
    +takeDamage(int amount) int
    +restoreHealth(int amount) int
    +isAlive() boolean
    +isAtFullHealth() boolean
    +isEnemyOf(Character other) boolean
    +defend() void
    +getSymbol() char
    +onTurnStart() void
    +onTurnEnd() void
    +getBaseSymbol()* char
    +getAbilityName()* String
    +getAbilityTarget()* TargetType
    +isAbilityAvailable()* boolean
    +useSpecialAbility(Character target)* String
  }
  class Warrior {
    +Warrior(String name, Player owner)
    +getBaseSymbol() char
    +getAbilityName() String
    +getAbilityTarget() TargetType
    +isAbilityAvailable() boolean
    +useSpecialAbility(Character target) String
  }
  class Archer {
    +int POWER_SHOT_DAMAGE = 35$
    -int powerShotCooldown
    +Archer(String name, Player owner)
    +getBaseSymbol() char
    +getAbilityName() String
    +getAbilityTarget() TargetType
    +isAbilityAvailable() boolean
    +useSpecialAbility(Character target) String
    +onTurnEnd() void
  }
  class Mage {
    +int HEAL_AMOUNT = 20$
    +int HEAL_RANGE = 2$
    -int healsRemaining
    +Mage(String name, Player owner)
    +getBaseSymbol() char
    +getAbilityName() String
    +getAbilityTarget() TargetType
    +isAbilityAvailable() boolean
    +useSpecialAbility(Character target) String
  }
  class Player {
    -int id
    -String name
    -List~Character~ characters
    +Player(int id, String name)
    +addCharacter(Character c) void
    +getCharacters() List~Character~
    +getAliveCharacters() List~Character~
    +hasSurvivors() boolean
    +startTurn() void
    +endTurn() void
  }
  class CharacterType {
    <<enumeration>>
    WARRIOR
    ARCHER
    MAGE
  }
  class ProtectionType {
    <<enumeration>>
    NONE
    DEFEND
    SHIELD
    -int reductionPercent
    +reduce(int damage) int
  }
  class TargetType {
    <<enumeration>>
    SELF
    ENEMY
    ALLY
  }
}

%% ================= GROUP 2 - GAME RULES & ITEMS (Mohammad & Devon) =================
namespace game {
  class Game {
    -Battlefield battlefield
    -List~Player~ players
    -int currentPlayerIndex
    -int turnNumber
    -boolean gameOver
    -Player winner
    +Game()
    -setupGame() void
    -placeStartingCharacters(Player p, int row, boolean leftSide) void
    +moveCharacter(Character c, Position dest) void
    +performAction(Action action) String
    +handleElimination(Character c) String
    +endTurn() void
    +checkVictory() boolean
    +getCurrentPlayer() Player
    +getOpponent() Player
    +getBattlefield() Battlefield
    +getTurnNumber() int
    +isGameOver() boolean
    +getWinner() Player
  }
  class Main {
    +main(String[] args)$ void
  }
}

namespace actions {
  class Action {
    <<interface>>
    +execute(Game game) String
    +getName() String
  }
  class AttackAction {
    -Character attacker
    -Character target
    +execute(Game game) String
  }
  class SpecialAbilityAction {
    -Character user
    -Character target
    +execute(Game game) String
  }
  class UsePotionAction {
    -Character user
    -int itemIndex
    +execute(Game game) String
  }
  class TransferItemAction {
    -Character giver
    -Character receiver
    -int itemIndex
    +execute(Game game) String
  }
  class DefendAction {
    -Character user
    +execute(Game game) String
  }
  class PassAction {
    +execute(Game game) String
  }
}

namespace items {
  class Item {
    <<interface>>
    +getName() String
    +canUse(Character user) boolean
    +use(Character user) String
  }
  class HealthPotion {
    +int HEAL_AMOUNT = 30$
    +getName() String
    +canUse(Character user) boolean
    +use(Character user) String
  }
  class Inventory {
    +int MAX_CAPACITY = 3$
    -List~Item~ items
    +addItem(Item item) void
    +takeItem(int index) Item
    +transferTo(Inventory other, int index) void
    +getItem(int index) Item
    +isFull() boolean
    +isEmpty() boolean
    +size() int
    +getItems() List~Item~
  }
}

namespace exceptions {
  class GameException {
    <<abstract>>
    +GameException(String message)
  }
  class InvalidMoveException
  class InvalidAttackException
  class AbilityUnavailableException
  class InventoryFullException
  class InvalidActionException
}

%% ================= GROUP 3 - BOARD & INTERFACE (Akeli & teammate) =================
namespace board {
  class Position {
    -int row
    -int col
    +Position(int row, int col)
    +getRow() int
    +getCol() int
    +distanceTo(Position other) int
    +isAdjacentTo(Position other) boolean
    +equals(Object o) boolean
    +hashCode() int
    +toString() String
  }
  class Cell {
    -Position position
    -boolean obstacle
    -Character occupant
    +isEmpty() boolean
    +isObstacle() boolean
    +getOccupant() Character
    +setOccupant(Character c) void
    +clear() void
  }
  class Battlefield {
    +int SIZE = 8$
    -Cell[][] grid
    +Battlefield()
    +isInBounds(Position p) boolean
    +isObstacle(Position p) boolean
    +isOccupied(Position p) boolean
    +getCharacterAt(Position p) Character
    +addObstacle(Position p) void
    +placeCharacter(Character c, Position p) void
    +moveCharacter(Character c, Position dest) void
    +removeCharacter(Character c) void
    +hasPath(Position from, Position to, int maxSteps) boolean
    +hasClearLine(Position from, Position to) boolean
    -getNeighbors(Position p) List~Position~
    +toString() String
  }
}

namespace ui {
  class Menu {
    -Scanner scanner
    +Menu()
    +run(Game game) void
    -playTurn(Game game) void
    -chooseCharacter(Player p) Character
    -askMove(Game game, Character c) void
    -chooseAction(Game game, Character c) Action
    +readInt(String prompt, int min, int max) int
    +readPosition(String prompt) Position
    +showBoard(Battlefield board) void
    +showStatus(Game game) void
    +showCharacterInfo(Character c) void
    +showInventory(Character c) void
    +showMessage(String msg) void
    +showError(String msg) void
    +close() void
  }
  class AutoCloseable {
    <<interface>>
    +close() void
  }
}

%% ---------------- Inheritance / realization ----------------
Character <|-- Warrior
Character <|-- Archer
Character <|-- Mage
Action <|.. AttackAction
Action <|.. SpecialAbilityAction
Action <|.. UsePotionAction
Action <|.. TransferItemAction
Action <|.. DefendAction
Action <|.. PassAction
Item <|.. HealthPotion
AutoCloseable <|.. Menu
GameException <|-- InvalidMoveException
GameException <|-- InvalidAttackException
GameException <|-- AbilityUnavailableException
GameException <|-- InventoryFullException
GameException <|-- InvalidActionException

%% ---------------- Composition / aggregation / association ----------------
Player "1" *-- "3" Character : owns
Character "1" *-- "1" Inventory : has
Inventory "1" o-- "0..3" Item : holds
Character --> Position : at
Character ..> CharacterType
Character --> ProtectionType
Character ..> TargetType

Game "1" *-- "1" Battlefield
Game "1" *-- "2" Player
Game ..> Character : creates at setup
Game ..> HealthPotion : gives at setup
Action ..> Game : uses

Battlefield "1" *-- "64" Cell
Cell --> Position
Cell "1" o-- "0..1" Character : occupant
Menu --> Game : drives
Menu ..> Action : creates
Main ..> Game : creates
Main ..> Menu : creates

%% ---------------- Exceptions thrown / caught ----------------
Game ..> InvalidMoveException : throws
AttackAction ..> InvalidAttackException : throws
Character ..> AbilityUnavailableException : throws
Inventory ..> InventoryFullException : throws
Action ..> GameException : throws
Menu ..> GameException : catches and retries

%% ---------------- Group colors ----------------
style Character fill:#dbeafe,stroke:#1d4ed8
style Warrior fill:#dbeafe,stroke:#1d4ed8
style Archer fill:#dbeafe,stroke:#1d4ed8
style Mage fill:#dbeafe,stroke:#1d4ed8
style Player fill:#dbeafe,stroke:#1d4ed8
style CharacterType fill:#dbeafe,stroke:#1d4ed8
style ProtectionType fill:#dbeafe,stroke:#1d4ed8
style TargetType fill:#dbeafe,stroke:#1d4ed8
style Game fill:#dcfce7,stroke:#15803d
style Main fill:#dcfce7,stroke:#15803d
style Action fill:#dcfce7,stroke:#15803d
style AttackAction fill:#dcfce7,stroke:#15803d
style SpecialAbilityAction fill:#dcfce7,stroke:#15803d
style UsePotionAction fill:#dcfce7,stroke:#15803d
style TransferItemAction fill:#dcfce7,stroke:#15803d
style DefendAction fill:#dcfce7,stroke:#15803d
style PassAction fill:#dcfce7,stroke:#15803d
style Item fill:#dcfce7,stroke:#15803d
style HealthPotion fill:#dcfce7,stroke:#15803d
style Inventory fill:#dcfce7,stroke:#15803d
style GameException fill:#dcfce7,stroke:#15803d
style InvalidMoveException fill:#dcfce7,stroke:#15803d
style InvalidAttackException fill:#dcfce7,stroke:#15803d
style AbilityUnavailableException fill:#dcfce7,stroke:#15803d
style InventoryFullException fill:#dcfce7,stroke:#15803d
style InvalidActionException fill:#dcfce7,stroke:#15803d
style Position fill:#fef3c7,stroke:#b45309
style Cell fill:#fef3c7,stroke:#b45309
style Battlefield fill:#fef3c7,stroke:#b45309
style Menu fill:#fef3c7,stroke:#b45309
style AutoCloseable fill:#f3f4f6,stroke:#6b7280
```

## Group 1 — Characters (Ghazal & Mahsid)

```mermaid
classDiagram
direction TB
namespace characters {
  class Character {
    <<abstract>>
    -String name
    -CharacterType type
    -Player owner
    -int currentHealth
    -int maxHealth
    -int attackPower
    -int movementRange
    -int attackRange
    -Position position
    -Inventory inventory
    -ProtectionType protection
    #Character(name, type, owner, maxHealth, attack, move, range)
    +takeDamage(int amount) int
    +restoreHealth(int amount) int
    +isAlive() boolean
    +isAtFullHealth() boolean
    +isEnemyOf(Character other) boolean
    +defend() void
    +getSymbol() char
    +onTurnStart() void
    +onTurnEnd() void
    +getBaseSymbol()* char
    +getAbilityName()* String
    +getAbilityTarget()* TargetType
    +isAbilityAvailable()* boolean
    +useSpecialAbility(Character target)* String
  }
  class Warrior {
    +Warrior(String name, Player owner)
    +getBaseSymbol() char
    +getAbilityName() String
    +getAbilityTarget() TargetType
    +isAbilityAvailable() boolean
    +useSpecialAbility(Character target) String
  }
  class Archer {
    +int POWER_SHOT_DAMAGE = 35$
    -int powerShotCooldown
    +Archer(String name, Player owner)
    +getBaseSymbol() char
    +getAbilityName() String
    +getAbilityTarget() TargetType
    +isAbilityAvailable() boolean
    +useSpecialAbility(Character target) String
    +onTurnEnd() void
  }
  class Mage {
    +int HEAL_AMOUNT = 20$
    +int HEAL_RANGE = 2$
    -int healsRemaining
    +Mage(String name, Player owner)
    +getBaseSymbol() char
    +getAbilityName() String
    +getAbilityTarget() TargetType
    +isAbilityAvailable() boolean
    +useSpecialAbility(Character target) String
  }
  class Player {
    -int id
    -String name
    -List~Character~ characters
    +Player(int id, String name)
    +addCharacter(Character c) void
    +getCharacters() List~Character~
    +getAliveCharacters() List~Character~
    +hasSurvivors() boolean
    +startTurn() void
    +endTurn() void
  }
  class CharacterType {
    <<enumeration>>
    WARRIOR
    ARCHER
    MAGE
  }
  class ProtectionType {
    <<enumeration>>
    NONE
    DEFEND
    SHIELD
    -int reductionPercent
    +reduce(int damage) int
  }
  class TargetType {
    <<enumeration>>
    SELF
    ENEMY
    ALLY
  }
}
class Inventory
class Position
class Game
class Cell
class AbilityUnavailableException
Character <|-- Warrior
Character <|-- Archer
Character <|-- Mage
Player "1" *-- "3" Character : owns
Character "1" *-- "1" Inventory : has
Character --> Position : at
Character ..> CharacterType
Character --> ProtectionType
Character ..> TargetType
Game "1" *-- "2" Player
Game ..> Character : creates at setup
Cell "1" o-- "0..1" Character : occupant
Character ..> AbilityUnavailableException : throws
style Character fill:#dbeafe,stroke:#1d4ed8
style Warrior fill:#dbeafe,stroke:#1d4ed8
style Archer fill:#dbeafe,stroke:#1d4ed8
style Mage fill:#dbeafe,stroke:#1d4ed8
style Player fill:#dbeafe,stroke:#1d4ed8
style CharacterType fill:#dbeafe,stroke:#1d4ed8
style ProtectionType fill:#dbeafe,stroke:#1d4ed8
style TargetType fill:#dbeafe,stroke:#1d4ed8
style Inventory fill:#ffffff,stroke:#9ca3af,stroke-dasharray:4 3
style Position fill:#ffffff,stroke:#9ca3af,stroke-dasharray:4 3
style Game fill:#ffffff,stroke:#9ca3af,stroke-dasharray:4 3
style Cell fill:#ffffff,stroke:#9ca3af,stroke-dasharray:4 3
style AbilityUnavailableException fill:#ffffff,stroke:#9ca3af,stroke-dasharray:4 3
```

## Group 2 — Game rules & items (Mohammad & Devon)

```mermaid
classDiagram
direction TB
namespace game {
  class Game {
    -Battlefield battlefield
    -List~Player~ players
    -int currentPlayerIndex
    -int turnNumber
    -boolean gameOver
    -Player winner
    +Game()
    -setupGame() void
    -placeStartingCharacters(Player p, int row, boolean leftSide) void
    +moveCharacter(Character c, Position dest) void
    +performAction(Action action) String
    +handleElimination(Character c) String
    +endTurn() void
    +checkVictory() boolean
    +getCurrentPlayer() Player
    +getOpponent() Player
    +getBattlefield() Battlefield
    +getTurnNumber() int
    +isGameOver() boolean
    +getWinner() Player
  }
  class Main {
    +main(String[] args)$ void
  }
}
namespace actions {
  class Action {
    <<interface>>
    +execute(Game game) String
    +getName() String
  }
  class AttackAction {
    -Character attacker
    -Character target
    +execute(Game game) String
  }
  class SpecialAbilityAction {
    -Character user
    -Character target
    +execute(Game game) String
  }
  class UsePotionAction {
    -Character user
    -int itemIndex
    +execute(Game game) String
  }
  class TransferItemAction {
    -Character giver
    -Character receiver
    -int itemIndex
    +execute(Game game) String
  }
  class DefendAction {
    -Character user
    +execute(Game game) String
  }
  class PassAction {
    +execute(Game game) String
  }
}
namespace items {
  class Item {
    <<interface>>
    +getName() String
    +canUse(Character user) boolean
    +use(Character user) String
  }
  class HealthPotion {
    +int HEAL_AMOUNT = 30$
    +getName() String
    +canUse(Character user) boolean
    +use(Character user) String
  }
  class Inventory {
    +int MAX_CAPACITY = 3$
    -List~Item~ items
    +addItem(Item item) void
    +takeItem(int index) Item
    +transferTo(Inventory other, int index) void
    +getItem(int index) Item
    +isFull() boolean
    +isEmpty() boolean
    +size() int
    +getItems() List~Item~
  }
}
namespace exceptions {
  class GameException {
    <<abstract>>
    +GameException(String message)
  }
  class InvalidMoveException
  class InvalidAttackException
  class AbilityUnavailableException
  class InventoryFullException
  class InvalidActionException
}
class Character {
  <<abstract>>
}
class Battlefield
class Player
class Menu
Action <|.. AttackAction
Action <|.. SpecialAbilityAction
Action <|.. UsePotionAction
Action <|.. TransferItemAction
Action <|.. DefendAction
Action <|.. PassAction
Item <|.. HealthPotion
GameException <|-- InvalidMoveException
GameException <|-- InvalidAttackException
GameException <|-- AbilityUnavailableException
GameException <|-- InventoryFullException
GameException <|-- InvalidActionException
Character "1" *-- "1" Inventory : has
Inventory "1" o-- "0..3" Item : holds
Game "1" *-- "1" Battlefield
Game "1" *-- "2" Player
Game ..> Character : creates at setup
Game ..> HealthPotion : gives at setup
Action ..> Game : uses
Menu --> Game : drives
Menu ..> Action : creates
Main ..> Game : creates
Main ..> Menu : creates
Game ..> InvalidMoveException : throws
AttackAction ..> InvalidAttackException : throws
Character ..> AbilityUnavailableException : throws
Inventory ..> InventoryFullException : throws
Action ..> GameException : throws
Menu ..> GameException : catches and retries
style Game fill:#dcfce7,stroke:#15803d
style Main fill:#dcfce7,stroke:#15803d
style Action fill:#dcfce7,stroke:#15803d
style AttackAction fill:#dcfce7,stroke:#15803d
style SpecialAbilityAction fill:#dcfce7,stroke:#15803d
style UsePotionAction fill:#dcfce7,stroke:#15803d
style TransferItemAction fill:#dcfce7,stroke:#15803d
style DefendAction fill:#dcfce7,stroke:#15803d
style PassAction fill:#dcfce7,stroke:#15803d
style Item fill:#dcfce7,stroke:#15803d
style HealthPotion fill:#dcfce7,stroke:#15803d
style Inventory fill:#dcfce7,stroke:#15803d
style GameException fill:#dcfce7,stroke:#15803d
style InvalidMoveException fill:#dcfce7,stroke:#15803d
style InvalidAttackException fill:#dcfce7,stroke:#15803d
style AbilityUnavailableException fill:#dcfce7,stroke:#15803d
style InventoryFullException fill:#dcfce7,stroke:#15803d
style InvalidActionException fill:#dcfce7,stroke:#15803d
style Character fill:#ffffff,stroke:#9ca3af,stroke-dasharray:4 3
style Battlefield fill:#ffffff,stroke:#9ca3af,stroke-dasharray:4 3
style Player fill:#ffffff,stroke:#9ca3af,stroke-dasharray:4 3
style Menu fill:#ffffff,stroke:#9ca3af,stroke-dasharray:4 3
```

## Group 3 — Board & interface (Akeli & teammate)

```mermaid
classDiagram
direction TB
namespace board {
  class Position {
    -int row
    -int col
    +Position(int row, int col)
    +getRow() int
    +getCol() int
    +distanceTo(Position other) int
    +isAdjacentTo(Position other) boolean
    +equals(Object o) boolean
    +hashCode() int
    +toString() String
  }
  class Cell {
    -Position position
    -boolean obstacle
    -Character occupant
    +isEmpty() boolean
    +isObstacle() boolean
    +getOccupant() Character
    +setOccupant(Character c) void
    +clear() void
  }
  class Battlefield {
    +int SIZE = 8$
    -Cell[][] grid
    +Battlefield()
    +isInBounds(Position p) boolean
    +isObstacle(Position p) boolean
    +isOccupied(Position p) boolean
    +getCharacterAt(Position p) Character
    +addObstacle(Position p) void
    +placeCharacter(Character c, Position p) void
    +moveCharacter(Character c, Position dest) void
    +removeCharacter(Character c) void
    +hasPath(Position from, Position to, int maxSteps) boolean
    +hasClearLine(Position from, Position to) boolean
    -getNeighbors(Position p) List~Position~
    +toString() String
  }
}
namespace ui {
  class Menu {
    -Scanner scanner
    +Menu()
    +run(Game game) void
    -playTurn(Game game) void
    -chooseCharacter(Player p) Character
    -askMove(Game game, Character c) void
    -chooseAction(Game game, Character c) Action
    +readInt(String prompt, int min, int max) int
    +readPosition(String prompt) Position
    +showBoard(Battlefield board) void
    +showStatus(Game game) void
    +showCharacterInfo(Character c) void
    +showInventory(Character c) void
    +showMessage(String msg) void
    +showError(String msg) void
    +close() void
  }
  class AutoCloseable {
    <<interface>>
    +close() void
  }
}
class Character {
  <<abstract>>
}
class Game
class Action {
  <<interface>>
}
class Main
class GameException {
  <<abstract>>
}
AutoCloseable <|.. Menu
Character --> Position : at
Game "1" *-- "1" Battlefield
Battlefield "1" *-- "64" Cell
Cell --> Position
Cell "1" o-- "0..1" Character : occupant
Menu --> Game : drives
Menu ..> Action : creates
Main ..> Menu : creates
Menu ..> GameException : catches and retries
style Position fill:#fef3c7,stroke:#b45309
style Cell fill:#fef3c7,stroke:#b45309
style Battlefield fill:#fef3c7,stroke:#b45309
style Menu fill:#fef3c7,stroke:#b45309
style AutoCloseable fill:#f3f4f6,stroke:#6b7280
style Character fill:#ffffff,stroke:#9ca3af,stroke-dasharray:4 3
style Game fill:#ffffff,stroke:#9ca3af,stroke-dasharray:4 3
style Action fill:#ffffff,stroke:#9ca3af,stroke-dasharray:4 3
style Main fill:#ffffff,stroke:#9ca3af,stroke-dasharray:4 3
style GameException fill:#ffffff,stroke:#9ca3af,stroke-dasharray:4 3
```
