package app;

import javax.swing.SwingUtilities;
import ui.GameFrame;

public class Application {

    void init()
    {

    }

    void run()
    {
        SwingUtilities.invokeLater(() -> {
            GameFrame window = new GameFrame();
            window.setVisible(true);
        });
    }
    
}
