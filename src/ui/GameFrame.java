package ui;

import game.board.Battlefield;
import game.board.Position;
import game.character.GameCharacter;
import java.awt.BorderLayout;
import java.awt.Dimension;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class GameFrame extends JFrame {
    private static final long serialVersionUID = 1L;

    public GameFrame(Battlefield battlefield) {
        super("Battle for the Kingdom");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        BattlefieldPanel board = new BattlefieldPanel(battlefield);
        JLabel selection = new JLabel("Click a square to select it.");
        selection.setBorder(BorderFactory.createEmptyBorder(6, 20, 10, 20));
        board.addPropertyChangeListener(BattlefieldPanel.SELECTED_POSITION_PROPERTY, event -> {
            Position position = (Position) event.getNewValue();
            GameCharacter character = board.getSelectedCharacter();
            String text = "(" + position.row() + ", " + position.col() + ")";
            if (character != null) {
                text += "   Player " + character.getOwner() + "   " + character.getType()
                        + "   HP " + character.getHealth() + "/" + character.getMaxHealth();
            }
            selection.setText(text);
        });

        JPanel content = new JPanel(new BorderLayout());
        content.add(board, BorderLayout.CENTER);
        content.add(selection, BorderLayout.SOUTH);
        setContentPane(content);
        setMinimumSize(new Dimension(400, 440));
        setSize(720, 760);
        setLocationRelativeTo(null);
    }
}
