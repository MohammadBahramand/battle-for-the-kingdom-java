package ui;

import game.Game;
import game.board.Position;
import game.character.SpecialTarget;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.util.List;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.KeyStroke;

public class GameFrame extends JFrame {
    private static final long serialVersionUID = 1L;
    private static final Color MOVE_HIGHLIGHT = new Color(207, 239, 210);
    private static final Color ATTACK_HIGHLIGHT = new Color(255, 201, 201);

    /** Player requests emitted by the Swing view. */
    public interface Actions {
        void selectCharacter(Position position);
        void move(Position destination);
        void attack(Position target);
        void useSpecial(Position target);
        void defend();
        void useItem(int index);
        void transferItem(int index, Position target);
        void pass();
    }

    private enum TargetMode {
        MOVE("Choose a destination."),
        ATTACK("Choose an enemy to attack."),
        SKILL("Choose a skill target."),
        TRANSFER("Choose an adjacent ally.");

        private final String prompt;

        TargetMode(String prompt) {
            this.prompt = prompt;
        }
    }

    private final Actions actions;
    private final BattlefieldPanel board;
    private final MatchInfoPanel matchInfo = new MatchInfoPanel();
    private final JLabel feedback = new JLabel(" ");
    private final JButton move = new JButton("Move");
    private final JButton attack = new JButton("Attack");
    private final JButton skill = new JButton("Skill");
    private final JButton defend = new JButton("Defend");
    private final JButton potion = new JButton("Potion");
    private final JButton transfer = new JButton("Transfer");
    private final JButton pass = new JButton("Pass");
    private Game.Snapshot snapshot;
    private TargetMode targetMode;
    private int transferIndex;

    public GameFrame(Game.Snapshot initialSnapshot, Actions actions) {
        super("Battle for the Kingdom");
        this.actions = actions;
        snapshot = initialSnapshot;
        board = new BattlefieldPanel(snapshot, this::squarePressed);

        feedback.setBorder(BorderFactory.createEmptyBorder(0, 12, 8, 12));
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 4));
        List.of(move, attack, skill, defend, potion, transfer, pass).forEach(toolbar::add);
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(toolbar, BorderLayout.CENTER);
        bottom.add(feedback, BorderLayout.SOUTH);
        JPanel playArea = new JPanel(new BorderLayout());
        playArea.add(board, BorderLayout.CENTER);
        playArea.add(bottom, BorderLayout.SOUTH);
        add(matchInfo, BorderLayout.WEST);
        add(playArea, BorderLayout.CENTER);

        move.addActionListener(event -> aim(TargetMode.MOVE));
        attack.addActionListener(event -> aim(TargetMode.ATTACK));
        skill.addActionListener(event -> {
            if (selectedCharacter().specialTarget() == SpecialTarget.SELF) {
                actions.useSpecial(null);
            } else {
                aim(TargetMode.SKILL);
            }
        });
        defend.addActionListener(event -> actions.defend());
        potion.addActionListener(event -> {
            int index = chooseItem("Use potion");
            if (index >= 0) {
                actions.useItem(index);
            }
        });
        transfer.addActionListener(event -> {
            int index = chooseItem("Transfer item");
            if (index >= 0) {
                transferIndex = index;
                aim(TargetMode.TRANSFER);
            }
        });
        pass.addActionListener(event -> actions.pass());
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke("ESCAPE"), "cancelTarget");
        getRootPane().getActionMap().put("cancelTarget", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                if (targetMode != null) {
                    aim(null);
                }
            }
        });

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 480));
        setSize(980, 760);
        setLocationRelativeTo(null);
        refreshView();
    }

    private void squarePressed(Position square) {
        if (snapshot.phase() == Game.Phase.GAME_OVER) {
            return;
        }
        if (snapshot.phase() == Game.Phase.SELECT_CHARACTER
                || (snapshot.phase() == Game.Phase.MOVE_OR_ACT
                    && (targetMode == null || canSwitchWhileTargeting(square)))) {
            actions.selectCharacter(square);
        } else if (targetMode != null) {
            switch (targetMode) {
                case MOVE -> actions.move(square);
                case ATTACK -> actions.attack(square);
                case SKILL -> actions.useSpecial(square);
                case TRANSFER -> actions.transferItem(transferIndex, square);
            }
        }
    }

    private boolean canSwitchWhileTargeting(Position square) {
        if (targetMode != TargetMode.MOVE && targetMode != TargetMode.ATTACK) {
            return false;
        }
        return !square.equals(snapshot.selectedPosition()) && snapshot.characters().stream()
                .anyMatch(character -> character.owner() == snapshot.currentPlayer()
                        && character.position().equals(square));
    }

    public void render(Game.Snapshot state, String message) {
        snapshot = state;
        targetMode = null;
        feedback.setText(message.isEmpty() ? " " : message);
        refreshView();
    }

    public void showError(String message) {
        feedback.setText(message);
    }

    private void aim(TargetMode mode) {
        targetMode = mode;
        feedback.setText(" ");
        refreshView();
    }

    private int chooseItem(String title) {
        List<String> items = selectedCharacter().items();
        String[] choices = new String[items.size()];
        for (int index = 0; index < items.size(); index++) {
            choices[index] = (index + 1) + ". " + items.get(index);
        }
        JComboBox<String> picker = new JComboBox<>(choices);
        Object[] buttons = {"OK", "Cancel"};
        int result = JOptionPane.showOptionDialog(this, new Object[] {"Choose an item.", picker}, title,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE, null, buttons, buttons[0]);
        return result == JOptionPane.OK_OPTION ? picker.getSelectedIndex() : -1;
    }

    private Game.CharacterState selectedCharacter() {
        return snapshot.characters().stream()
                .filter(character -> character.position().equals(snapshot.selectedPosition()))
                .findFirst().orElse(null);
    }

    private void refreshView() {
        if (targetMode == TargetMode.MOVE) {
            board.render(snapshot, snapshot.moveDestinations(), MOVE_HIGHLIGHT);
        } else if (targetMode == TargetMode.ATTACK) {
            board.render(snapshot, snapshot.attackSquares(), ATTACK_HIGHLIGHT);
        } else if (targetMode == TargetMode.SKILL) {
            board.render(snapshot, snapshot.specialAttackSquares(), ATTACK_HIGHLIGHT);
        } else {
            board.render(snapshot, List.of(), Color.WHITE);
        }
        Game.CharacterState selected = selectedCharacter();
        boolean acting = selected != null;
        move.setEnabled(snapshot.phase() == Game.Phase.MOVE_OR_ACT);
        attack.setEnabled(acting);
        skill.setEnabled(acting && selected.specialAvailable());
        skill.setToolTipText(acting ? selected.specialName() : null);
        defend.setEnabled(acting);
        potion.setEnabled(acting && !selected.items().isEmpty() && selected.health() < selected.maxHealth());
        transfer.setEnabled(acting && !selected.items().isEmpty());
        pass.setEnabled(acting);

        String instruction = switch (snapshot.phase()) {
            case GAME_OVER -> "Match finished.";
            case SELECT_CHARACTER -> "Choose a character.";
            case MOVE_OR_ACT -> "Choose an action or ally.";
            case ACT -> "Choose an action.";
        };
        matchInfo.render(snapshot, selected, targetMode == null ? instruction : targetMode.prompt);
    }
}
