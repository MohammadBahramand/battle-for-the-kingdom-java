package game.board;

import game.character.GameCharacter;

public class Cell {
    public enum Type {
        Floor,
        Obstacle
    }

    private Type type;
    private GameCharacter occupant;

    public Cell() {
        this.type = Cell.Type.Floor;
    }

    public Cell(Type type) {
        this.type = type;
    }

    public boolean isWalkable() {
        return type == Type.Floor && occupant == null;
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
