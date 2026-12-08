package ui;

import java.awt.Dimension;
import javax.swing.JFrame;

public class GameFrame extends JFrame {
    private static final long serialVersionUID = 1L;

    public GameFrame() {
        super("Battle for the Kingdom");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setContentPane(new BattlefieldPanel());
        setMinimumSize(new Dimension(400, 440));
        setSize(720, 760);
        setLocationRelativeTo(null);
    }
}
