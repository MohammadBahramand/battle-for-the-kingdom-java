package game.board;
public class Battlefield
{
    private final Cell[][] cells = new Cell[8][8];

    public Battlefield(){
        for (int row = 0; row < cells.length; row++) {
            for (int col = 0; col < cells[row].length; col++) {
                cells[row][col] = new Cell();
            }
        }
    }
    
}