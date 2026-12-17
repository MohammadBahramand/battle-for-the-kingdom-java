package ui;

import game.Game;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;

/** Displays the current match and selected character. */
final class MatchInfoPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private final JLabel turn = new JLabel();
    private final JLabel player = new JLabel();
    private final JLabel instruction = new JLabel();
    private final JLabel blueTeam = new JLabel();
    private final JLabel redTeam = new JLabel();
    private final JLabel character = new JLabel();
    private final JLabel health = new JLabel();
    private final JLabel skill = new JLabel();
    private final JLabel protection = new JLabel();
    private final JTextArea inventory = new JTextArea();

    MatchInfoPanel() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setPreferredSize(new Dimension(230, 0));
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(192, 188, 179)),
                BorderFactory.createEmptyBorder(18, 16, 16, 12)));
        inventory.setEditable(false);
        inventory.setFocusable(false);
        inventory.setOpaque(false);
        inventory.setFont(character.getFont());
        inventory.setRows(3);
        inventory.setMaximumSize(new Dimension(Integer.MAX_VALUE, inventory.getPreferredSize().height));
        inventory.setAlignmentX(LEFT_ALIGNMENT);
        inventory.getAccessibleContext().setAccessibleName("Selected character's inventory");

        addHeading("Match");
        add(turn);
        add(player);
        add(Box.createVerticalStrut(6));
        add(instruction);
        add(Box.createVerticalStrut(18));
        addHeading("Teams");
        add(blueTeam);
        add(redTeam);
        add(Box.createVerticalStrut(18));
        addHeading("Selected character");
        add(character);
        add(health);
        add(skill);
        add(protection);
        add(Box.createVerticalStrut(18));
        addHeading("Inventory");
        add(inventory);
        add(Box.createVerticalGlue());
    }

    void render(Game.Snapshot snapshot, Game.CharacterState selected, String prompt) {
        turn.setText("Turn " + snapshot.turnNumber());
        int activePlayer = snapshot.currentPlayer();
        player.setText(snapshot.winner() == null
                ? "Player " + activePlayer + (activePlayer == 1 ? " (Blue)" : " (Red)")
                : "Player " + snapshot.winner() + " wins.");
        instruction.setText(prompt);

        long blueRemaining = snapshot.characters().stream().filter(unit -> unit.owner() == 1).count();
        blueTeam.setText("Blue: " + blueRemaining + " remaining");
        redTeam.setText("Red: " + (snapshot.characters().size() - blueRemaining) + " remaining");

        character.setText(selected == null ? "None" : selected.type());
        health.setText(selected == null ? "" : "HP: " + selected.health() + "/" + selected.maxHealth());
        skill.setText(selected == null ? "" : selected.specialName()
                + (selected.specialAvailable() ? " ready" : " unavailable"));
        protection.setText(selected == null ? "" : protectionText(selected));
        if (selected == null) {
            inventory.setText("No character selected");
        } else {
            inventory.setText(selected.items().isEmpty() ? "Empty" : String.join("\n", selected.items()));
        }
    }

    private static String protectionText(Game.CharacterState selected) {
        if (selected.shielded()) {
            return "Shield active";
        }
        return selected.defending() ? "Defending" : "";
    }

    private void addHeading(String text) {
        JLabel label = new JLabel(text);
        label.setFont(label.getFont().deriveFont(Font.BOLD));
        add(label);
        add(Box.createVerticalStrut(6));
    }
}
