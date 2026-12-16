package game.board;

import game.InvalidMoveException;
import game.character.GameCharacter;
import java.util.ArrayList;
import java.util.List;

public class Battlefield {
    public static final int SIZE = 8;
    private final Cell[][] cells = new Cell[SIZE][SIZE];

    public Battlefield() {
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                cells[row][col] = new Cell();
            }
        }
        addObstacle(new Position(2, 3));
        addObstacle(new Position(4, 4));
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
        return isInBounds(position) && getCell(position).isObstacle();
    }

    public boolean isOccupied(Position position) {
        return isInBounds(position) && getCell(position).isOccupied();
    }

    public boolean isWalkable(Position position) {
        return isInBounds(position) && getCell(position).isWalkable();
    }

    public boolean isEmpty(Position position) {
        return isWalkable(position);
    }

    public GameCharacter getCharacterAt(Position position) {
        return isInBounds(position) ? getCell(position).getOccupant() : null;
    }

    public boolean isOnBoard(GameCharacter character) {
        return character != null
                && getCharacterAt(new Position(character.getRow(), character.getCol())) == character;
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
        if (!character.isAlive()) {
            throw new IllegalArgumentException("Cannot place an eliminated character.");
        }
        if (character.getRow() != -1 || character.getCol() != -1) {
            throw new IllegalArgumentException("Character is already placed.");
        }
        if (!cell.isWalkable()) {
            throw new IllegalArgumentException("Starting cell is blocked or occupied.");
        }
        cell.placeCharacter(character);
        character.setPosition(position.row(), position.col());
    }

    public void placeAtStartingPosition(GameCharacter character) {
        if (character == null) {
            throw new IllegalArgumentException("Character cannot be null.");
        }
        int index = switch (character.getType()) {
            case "Warrior" -> 0;
            case "Archer" -> 1;
            case "Mage" -> 2;
            default -> throw new IllegalArgumentException("Unknown character type: " + character.getType());
        };
        Position start = character.getOwner() == 1
                ? new Position(0, index) : new Position(SIZE - 1, SIZE - 3 + index);
        placeCharacter(character, start);
    }

    public void placeAtStartingPositions(List<GameCharacter> team) {
        for (GameCharacter character : team) {
            placeAtStartingPosition(character);
        }
    }

    // The caller checks movement range and path before committing a move.
    public void moveCharacter(GameCharacter character, Position destination) {
        if (character == null) {
            throw new InvalidMoveException("Pick a character to move.");
        }
        if (!character.isAlive()) {
            throw new InvalidMoveException(character.getName() + " is eliminated and can't move.");
        }
        if (!isOnBoard(character)) {
            throw new InvalidMoveException("Character is not on this battlefield.");
        }
        Position source = new Position(character.getRow(), character.getCol());
        if (source.equals(destination)) {
            return;
        }
        if (!isInBounds(destination)) {
            throw new InvalidMoveException("Destination is off the board.");
        }
        Cell target = getCell(destination);
        if (target.isObstacle()) {
            throw new InvalidMoveException("Destination has an obstacle.");
        }
        if (target.isOccupied()) {
            throw new InvalidMoveException("Destination is occupied.");
        }

        target.placeCharacter(character);
        getCell(source).removeCharacter();
        character.setPosition(destination.row(), destination.col());
    }

    public boolean removeCharacter(GameCharacter character) {
        if (!isOnBoard(character)) {
            return false;
        }
        cells[character.getRow()][character.getCol()].removeCharacter();
        character.setPosition(-1, -1);
        return true;
    }

    public List<GameCharacter> removeEliminated() {
        List<GameCharacter> removed = new ArrayList<>();
        for (Cell[] row : cells) {
            for (Cell cell : row) {
                GameCharacter character = cell.getOccupant();
                if (character != null && !character.isAlive() && removeCharacter(character)) {
                    removed.add(character);
                }
            }
        }
        return removed;
    }

    @Override
    public String toString() {
        StringBuilder text = new StringBuilder(" ");
        for (int col = 0; col < SIZE; col++) {
            text.append(' ').append(col);
        }
        text.append('\n');
        for (int row = 0; row < SIZE; row++) {
            text.append(row);
            for (Cell cell : cells[row]) {
                char symbol = cell.isObstacle() ? 'X' : '.';
                if (cell.isOccupied()) {
                    symbol = cell.getOccupant().getSymbol();
                }
                text.append(' ').append(symbol);
            }
            text.append('\n');
        }
        return text.toString();
    }

    public void display() {
        System.out.print(this);
        System.out.println("W/A/M = Player 1   w/a/m = Player 2   X = obstacle   . = empty");
    }
}
