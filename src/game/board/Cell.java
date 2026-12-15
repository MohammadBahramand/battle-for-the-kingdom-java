package game.board;

import game.character.GameCharacter;

public class Cell {
    public enum Type {
        Floor,
        Obstacle
    }

    private final Type type;
    private GameCharacter occupant;

    public Cell() {
        this(Type.Floor);
    }

    public Cell(Type type) {
        if (type == null) {
            throw new IllegalArgumentException("Cell type cannot be null.");
        }
        this.type = type;
    }

    public Type getType() {
        return type;
    }

    public GameCharacter getOccupant() {
        return occupant;
    }

    public boolean isObstacle() {
        return type == Type.Obstacle;
    }

    public boolean isOccupied() {
        return occupant != null;
    }

    public boolean isWalkable() {
        return type == Type.Floor && !isOccupied();
    }

    public void placeCharacter(GameCharacter character) {
        if (character == null) {
            throw new IllegalArgumentException("Character cannot be null.");
        }
        if (!isWalkable()) {
            throw new IllegalStateException("Cell is blocked or occupied.");
        }
        occupant = character;
    }

    public void removeCharacter() {
        occupant = null;
    }

}
