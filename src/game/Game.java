package game;

import game.board.Battlefield;
import game.board.Position;
import game.character.ActionNotAllowedException;
import game.character.Archer;
import game.character.GameCharacter;
import game.character.Mage;
import game.character.SpecialTarget;
import game.character.Warrior;
import game.item.HealthPotion;
import game.item.Inventory;
import game.item.Item;
import java.util.ArrayList;
import java.util.List;

/** Owns one match and applies actions in turn order. */
public final class Game {
    public enum Phase {
        SELECT_CHARACTER,
        MOVE_OR_ACT,
        ACT,
        GAME_OVER
    }

    public record CharacterState(Position position, String type, int owner, int health, int maxHealth,
                                 List<String> items, String specialName, SpecialTarget specialTarget,
                                 boolean specialAvailable, boolean defending, boolean shielded) {
        public CharacterState {
            items = List.copyOf(items);
        }
    }

    public record Snapshot(int boardSize, List<Position> obstacles, List<CharacterState> characters,
                           int currentPlayer, int turnNumber, Phase phase,
                           Position selectedPosition, Integer winner, List<Position> moveDestinations,
                           List<Position> attackSquares, List<Position> specialAttackSquares) {
        public Snapshot {
            obstacles = List.copyOf(obstacles);
            characters = List.copyOf(characters);
            moveDestinations = List.copyOf(moveDestinations);
            attackSquares = List.copyOf(attackSquares);
            specialAttackSquares = List.copyOf(specialAttackSquares);
        }
    }

    /** The eliminated character's final state, or null if the target survived. */
    public record AttackResult(int damage, CharacterState eliminated) {}
    public record SpecialResult(String message, CharacterState eliminated) {}

    private final Battlefield battlefield = new Battlefield();
    private final BattlefieldValidator validator = new BattlefieldValidator(battlefield);
    private final List<GameCharacter> characters = List.of(
            new Warrior(1), new Archer(1), new Mage(1),
            new Warrior(2), new Archer(2), new Mage(2));

    private int currentPlayer = 1;
    private int turnNumber = 1;
    private Phase phase = Phase.SELECT_CHARACTER;
    private GameCharacter selected;
    private Integer winner;

    public Game() {
        battlefield.placeAtStartingPositions(characters);
        for (GameCharacter character : characters) {
            if (character instanceof Warrior || character instanceof Archer) {
                character.getInventory().addItem(new HealthPotion());
            }
        }
    }

    public void selectCharacter(Position position) {
        if (phase != Phase.SELECT_CHARACTER && phase != Phase.MOVE_OR_ACT) {
            throw new ActionNotAllowedException("A character cannot be selected at this stage.");
        }
        GameCharacter character = battlefield.getCharacterAt(position);
        if (character == null || !character.isAlive() || character.getOwner() != currentPlayer) {
            throw new ActionNotAllowedException("Select a living character from the current player's team.");
        }

        selected = character;
        phase = Phase.MOVE_OR_ACT;
    }

    public void move(Position destination) {
        if (phase != Phase.MOVE_OR_ACT) {
            throw new InvalidMoveException("Select a character before moving. Only one move is allowed per turn.");
        }
        if (!validator.isValidMove(selected, destination)) {
            throw new InvalidMoveException("The selected character cannot reach that square.");
        }

        commitSelection();
        battlefield.moveCharacter(selected, destination);
    }

    public AttackResult attack(Position position) {
        requireActionPhase();
        GameCharacter target = battlefield.getCharacterAt(position);
        if (!validator.isValidAttack(selected, target)) {
            throw new ActionNotAllowedException("Choose a living enemy within attack range and with a clear line of sight.");
        }

        commitSelection();
        int damage = selected.attack(target);
        return new AttackResult(damage, finishTargetedAction(target));
    }

    public SpecialResult useSpecial(Position position) {
        requireActionPhase();
        SpecialTarget targetType = selected.getSpecialTarget();
        GameCharacter target = targetType == SpecialTarget.SELF ? selected : battlefield.getCharacterAt(position);
        switch (targetType) {
            case SELF -> {
                if (position != null && !position.equals(positionOf(selected))) {
                    throw new ActionNotAllowedException("This skill targets the selected character.");
                }
            }
            case ENEMY -> {
                if (target == null || !selected.isEnemyOf(target)
                        || !validator.isInAttackRange(selected, target, selected.getSpecialRange())) {
                    throw new ActionNotAllowedException("Choose an enemy in range with a clear line of sight.");
                }
            }
            case ALLY -> {
                if (target == null || !target.isAlive() || selected.isEnemyOf(target)
                        || distance(positionOf(selected), position) > selected.getSpecialRange()) {
                    throw new ActionNotAllowedException("Choose a living ally within healing range.");
                }
            }
        }
        if (!specialAvailable(selected)) {
            throw new ActionNotAllowedException(selected.getSpecialName() + " is not available.");
        }
        commitSelection();
        String message = selected.useSpecial(target);
        return new SpecialResult(message, finishTargetedAction(target));
    }

    public void defend() {
        requireActionPhase();
        commitSelection();
        selected.defend();
        finishTurn();
    }

    public String useItem(int itemIndex) {
        requireActionPhase();
        Inventory inventory = selected.getInventory();
        Item item = checkedItem(inventory, itemIndex);
        if (!item.canUse(selected)) {
            throw new ActionNotAllowedException("Cannot use " + item.getName() + " right now.");
        }
        commitSelection();
        String message = item.use(selected);
        inventory.takeItem(itemIndex);
        finishTurn();
        return message;
    }

    public String transferItem(int itemIndex, Position position) {
        requireActionPhase();
        Inventory inventory = selected.getInventory();
        Item item = checkedItem(inventory, itemIndex);
        GameCharacter target = battlefield.getCharacterAt(position);
        if (target == null || !target.isAlive() || selected.isEnemyOf(target)
                || distance(positionOf(selected), position) != 1) {
            throw new ActionNotAllowedException("Choose a living ally on an adjacent square.");
        }
        Inventory receiver = target.getInventory();
        if (receiver.isFull()) {
            throw new ActionNotAllowedException("The receiving character's inventory is full.");
        }
        commitSelection();
        inventory.transferTo(receiver, itemIndex);
        finishTurn();
        return "Transferred " + item.getName() + " to " + target.getName() + ".";
    }

    public void pass() {
        requireActionPhase();
        commitSelection();
        finishTurn();
    }

    public Snapshot snapshot() {
        List<Position> obstacles = new ArrayList<>();
        List<Position> moveDestinations = new ArrayList<>();
        List<Position> attackSquares = new ArrayList<>();
        List<Position> specialAttackSquares = new ArrayList<>();
        Position selectedPosition = selected == null ? null : positionOf(selected);
        boolean showSpecialRange = selected != null && selected.getSpecialTarget() == SpecialTarget.ENEMY
                && specialAvailable(selected);
        for (int row = 0; row < Battlefield.SIZE; row++) {
            for (int col = 0; col < Battlefield.SIZE; col++) {
                Position position = new Position(row, col);
                if (battlefield.isObstacle(position)) {
                    obstacles.add(position);
                    continue;
                }
                if (phase == Phase.MOVE_OR_ACT && !position.equals(selectedPosition)
                        && validator.isValidMove(selected, position)) {
                    moveDestinations.add(position);
                }
                if (selected != null) {
                    GameCharacter occupant = battlefield.getCharacterAt(position);
                    if (occupant == null || (occupant.isAlive() && selected.isEnemyOf(occupant))) {
                        if (validator.isAttackSquareInRange(selected, position, selected.getAttackRange())) {
                            attackSquares.add(position);
                        }
                        if (showSpecialRange
                                && validator.isAttackSquareInRange(selected, position, selected.getSpecialRange())) {
                            specialAttackSquares.add(position);
                        }
                    }
                }
            }
        }
        List<CharacterState> onBoard = characters.stream()
                .filter(battlefield::isOnBoard)
                .map(this::characterState)
                .toList();
        return new Snapshot(Battlefield.SIZE, obstacles, onBoard, currentPlayer,
                turnNumber, phase, selectedPosition, winner, moveDestinations, attackSquares, specialAttackSquares);
    }

    private void requireActionPhase() {
        if (phase != Phase.MOVE_OR_ACT && phase != Phase.ACT) {
            throw new ActionNotAllowedException("An action requires an active turn and a selected character.");
        }
    }

    private void commitSelection() {
        if (phase == Phase.MOVE_OR_ACT) {
            selected.startTurn();
            phase = Phase.ACT;
        }
    }

    private void finishTurn() {
        selected.endTurn();
        selected = null;
        int opponent = 3 - currentPlayer;
        if (characters.stream().noneMatch(character -> character.getOwner() == opponent && character.isAlive())) {
            winner = currentPlayer;
            phase = Phase.GAME_OVER;
            return;
        }
        currentPlayer = opponent;
        turnNumber++;
        phase = Phase.SELECT_CHARACTER;
    }

    private CharacterState finishTargetedAction(GameCharacter target) {
        CharacterState eliminated = null;
        if (!target.isAlive()) {
            eliminated = characterState(target);
            battlefield.removeCharacter(target);
        }
        finishTurn();
        return eliminated;
    }

    private static Item checkedItem(Inventory inventory, int index) {
        if (index < 0 || index >= inventory.size()) {
            throw new ActionNotAllowedException("Choose an item from the selected character's inventory.");
        }
        return inventory.getItem(index);
    }

    private static int distance(Position from, Position to) {
        return Math.abs(from.row() - to.row()) + Math.abs(from.col() - to.col());
    }

    private boolean specialAvailable(GameCharacter character) {
        // A Warrior can renew protection once startTurn clears the old effect.
        return character.canUseSpecial()
                || (character == selected && phase == Phase.MOVE_OR_ACT && character instanceof Warrior);
    }

    private CharacterState characterState(GameCharacter character) {
        return new CharacterState(positionOf(character), character.getType(),
                character.getOwner(), character.getHealth(), character.getMaxHealth(),
                character.getInventory().getItems().stream().map(Item::getName).toList(),
                character.getSpecialName(), character.getSpecialTarget(), specialAvailable(character),
                character.isDefending(), character instanceof Warrior warrior && warrior.isShieldActive());
    }

    private static Position positionOf(GameCharacter character) {
        return new Position(character.getRow(), character.getCol());
    }
}
