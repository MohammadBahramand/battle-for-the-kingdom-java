package game;

import game.board.Battlefield;
import game.board.Position;
import game.character.ActionNotAllowedException;
import game.character.Archer;
import game.character.GameCharacter;
import game.character.Mage;
import game.character.Warrior;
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

    public record CharacterState(Position position, String type, int owner, int health, int maxHealth) {}

    public record Snapshot(int boardSize, List<Position> obstacles, List<CharacterState> characters,
                           int currentPlayer, int turnNumber, Phase phase,
                           Position selectedPosition, Integer winner) {
        public Snapshot {
            obstacles = List.copyOf(obstacles);
            characters = List.copyOf(characters);
        }
    }

    /** The eliminated character's final state, or null if the target survived. */
    public record AttackResult(int damage, CharacterState eliminated) {}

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
    }

    public void selectCharacter(Position position) {
        if (phase != Phase.SELECT_CHARACTER) {
            throw new ActionNotAllowedException("A character cannot be selected at this stage.");
        }
        GameCharacter character = battlefield.getCharacterAt(position);
        if (character == null || !character.isAlive() || character.getOwner() != currentPlayer) {
            throw new ActionNotAllowedException("Select a living character from the current player's team.");
        }

        character.startTurn();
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

        battlefield.moveCharacter(selected, destination);
        phase = Phase.ACT;
    }

    public AttackResult attack(Position position) {
        requireActionPhase();
        GameCharacter target = battlefield.getCharacterAt(position);
        if (!validator.isValidAttack(selected, target)) {
            throw new ActionNotAllowedException("Choose a living enemy within attack range and with a clear line of sight.");
        }

        int damage = selected.attack(target);
        CharacterState eliminated = null;
        if (!target.isAlive()) {
            eliminated = characterState(target);
            battlefield.removeCharacter(target);
        }
        finishTurn();
        return new AttackResult(damage, eliminated);
    }

    public void pass() {
        requireActionPhase();
        finishTurn();
    }

    public Snapshot snapshot() {
        List<Position> obstacles = new ArrayList<>();
        for (int row = 0; row < Battlefield.SIZE; row++) {
            for (int col = 0; col < Battlefield.SIZE; col++) {
                Position position = new Position(row, col);
                if (battlefield.isObstacle(position)) {
                    obstacles.add(position);
                }
            }
        }
        List<CharacterState> onBoard = characters.stream()
                .filter(battlefield::isOnBoard)
                .map(Game::characterState)
                .toList();
        Position selectedPosition = selected == null ? null : positionOf(selected);
        return new Snapshot(Battlefield.SIZE, obstacles, onBoard, currentPlayer,
                turnNumber, phase, selectedPosition, winner);
    }

    private void requireActionPhase() {
        if (phase != Phase.MOVE_OR_ACT && phase != Phase.ACT) {
            throw new ActionNotAllowedException("An action requires an active turn and a selected character.");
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

    private static CharacterState characterState(GameCharacter character) {
        return new CharacterState(positionOf(character), character.getType(),
                character.getOwner(), character.getHealth(), character.getMaxHealth());
    }

    private static Position positionOf(GameCharacter character) {
        return new Position(character.getRow(), character.getCol());
    }
}
