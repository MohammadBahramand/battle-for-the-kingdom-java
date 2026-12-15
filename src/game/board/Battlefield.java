package game.board;

import game.character.GameCharacter;

public class Battlefield {
    public static final int SIZE = 8;
    private final Cell[][] cells = new Cell[SIZE][SIZE];

    public Battlefield() {
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                cells[row][col] = new Cell();
            }
        }
    }

    public boolean isInBounds(Position position) {
        return position != null
                && position.row() >= 0 && position.row() < SIZE
                && position.col() >= 0 && position.col() < SIZE;
    }

    private Cell getCell(Position position) {
        if (!isInBounds(position)) {
            throw new IllegalArgumentException("Invalid battlefield position: " + position);
        }
        return cells[position.row()][position.col()];
    }

    public boolean isObstacle(Position position) {
        return getCell(position).isObstacle();
    }

    public boolean isOccupied(Position position) {
        return getCell(position).isOccupied();
    }

    public boolean isWalkable(Position position) {
        return getCell(position).isWalkable();
    }

    public GameCharacter getCharacterAt(Position position) {
        return getCell(position).getOccupant();
    }

    public void addObstacle(Position position) {
        if (!getCell(position).isWalkable()) {
            throw new IllegalStateException("Cell is blocked or occupied.");
        }
        cells[position.row()][position.col()] = new Cell(Cell.Type.Obstacle);
    }

    public void placeCharacter(GameCharacter character, Position position) {
        Cell cell = getCell(position);
        if (character == null) {
            throw new IllegalArgumentException("Character cannot be null.");
        }
        if (character.getRow() != -1 || character.getCol() != -1) {
            throw new IllegalStateException("Character is already placed.");
        }
        cell.placeCharacter(character);
        character.setPosition(position.row(), position.col());
    }

    public void removeCharacter(GameCharacter character) {
        if (character == null) {
            throw new IllegalArgumentException("Character cannot be null.");
        }
        Position position = new Position(character.getRow(), character.getCol());
        if (!isInBounds(position) || getCharacterAt(position) != character) {
            throw new IllegalStateException("Character is not on this battlefield.");
        }
        getCell(position).removeCharacter();
        character.setPosition(-1, -1);
    }
}
