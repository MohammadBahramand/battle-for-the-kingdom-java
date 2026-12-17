package app;

import game.board.Battlefield;
import game.character.Archer;
import game.character.Mage;
import game.character.Warrior;
import java.util.List;
import javax.swing.SwingUtilities;
import ui.GameFrame;

public class Application {
    private Battlefield battlefield;

    void init()
    {
        battlefield = new Battlefield();
        battlefield.placeAtStartingPositions(List.of(
                new Warrior(1), new Archer(1), new Mage(1),
                new Warrior(2), new Archer(2), new Mage(2)));
    }

    void run()
    {
        SwingUtilities.invokeLater(() -> {
            GameFrame window = new GameFrame(battlefield);
            window.setVisible(true);
        });
    }
    
}
