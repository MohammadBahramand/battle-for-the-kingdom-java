package ui;

import game.Game;
import game.board.Battlefield;
import game.board.Position;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/** Draws the current occupants of a battlefield. */
public class BattlefieldPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final int BOARD_SIZE = Battlefield.SIZE;
    private static final int PADDING = 20;
    private static final int COORDINATE_SPACE = 28;
    private static final Color REACHABLE_CELL = new Color(207, 239, 210);
    private static final Color GRID = new Color(164, 159, 146);
    private static final Color PLAYER_ONE = new Color(38, 76, 126);
    private static final Color PLAYER_TWO = new Color(151, 52, 54);
    private static final Color SELECTED_CELL = new Color(255, 226, 151);
    private static final Color OBSTACLE = new Color(119, 114, 104);

    private Game.Snapshot snapshot;
    private boolean showMoveDestinations;

    public BattlefieldPanel(Game.Snapshot snapshot, Consumer<Position> onSquarePressed) {
        this.snapshot = snapshot;
        setBackground(new Color(244, 242, 236));
        setForeground(new Color(75, 73, 66));
        setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        getAccessibleContext().setAccessibleName("Battlefield");
        getAccessibleContext().setAccessibleDescription(
                "8 by 8 board. Blue markers are Player 1; red markers are Player 2. "
                        + "Each marker shows the character's initial and current HP.");
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent event) {
                if (SwingUtilities.isLeftMouseButton(event)) {
                    Position square = squareAt(event.getX(), event.getY());
                    if (square != null) {
                        onSquarePressed.accept(square);
                    }
                }
            }
        });
    }

    public void render(Game.Snapshot state, boolean showMoveDestinations) {
        snapshot = state;
        this.showMoveDestinations = showMoveDestinations;
        repaint();
    }

    private Position squareAt(int x, int y) {
        BoardLayout layout = boardLayout();
        int relativeX = x - layout.left();
        int relativeY = y - layout.top();
        int size = BOARD_SIZE * layout.cellSize();
        if (relativeX < 0 || relativeY < 0 || relativeX >= size || relativeY >= size) {
            return null;
        }

        return new Position(relativeY / layout.cellSize(), relativeX / layout.cellSize());
    }

    private BoardLayout boardLayout() {
        Insets insets = getInsets();
        int availableWidth = getWidth() - insets.left - insets.right
                - 2 * PADDING - COORDINATE_SPACE;
        int availableHeight = getHeight() - insets.top - insets.bottom
                - 2 * PADDING - COORDINATE_SPACE;
        int cellSize = Math.max(0, Math.min(availableWidth, availableHeight) / BOARD_SIZE);
        int boardSize = cellSize * BOARD_SIZE;
        int left = insets.left + PADDING + COORDINATE_SPACE
                + (availableWidth - boardSize) / 2;
        int top = insets.top + PADDING + COORDINATE_SPACE
                + (availableHeight - boardSize) / 2;
        return new BoardLayout(left, top, cellSize);
    }

    private record BoardLayout(int left, int top, int cellSize) {}

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        BoardLayout layout = boardLayout();
        int cellSize = layout.cellSize();
        if (cellSize == 0) {
            return;
        }
        int boardSize = BOARD_SIZE * cellSize;
        int left = layout.left();
        int top = layout.top();

        Graphics2D g = (Graphics2D) graphics.create();
        try {
            g.setColor(Color.WHITE);
            g.fillRect(left, top, boardSize, boardSize);
            if (showMoveDestinations) {
                g.setColor(REACHABLE_CELL);
                for (Position destination : snapshot.moveDestinations()) {
                    g.fillRect(left + destination.col() * cellSize,
                            top + destination.row() * cellSize, cellSize, cellSize);
                }
            }

            g.setColor(OBSTACLE);
            for (Position obstacle : snapshot.obstacles()) {
                g.fillRect(left + obstacle.col() * cellSize,
                        top + obstacle.row() * cellSize, cellSize, cellSize);
            }
            Position selectedPosition = snapshot.selectedPosition();
            if (selectedPosition != null) {
                g.setColor(SELECTED_CELL);
                g.fillRect(left + selectedPosition.col() * cellSize,
                        top + selectedPosition.row() * cellSize, cellSize, cellSize);
            }

            g.setColor(GRID);
            for (int index = 0; index <= BOARD_SIZE; index++) {
                int offset = index * cellSize;
                g.drawLine(left + offset, top, left + offset, top + boardSize);
                g.drawLine(left, top + offset, left + boardSize, top + offset);
            }

            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setFont(getFont());
            g.setColor(getForeground());
            FontMetrics metrics = g.getFontMetrics();
            for (int index = 0; index < BOARD_SIZE; index++) {
                String label = Integer.toString(index);
                int centerX = left + index * cellSize + cellSize / 2;
                int centerY = top + index * cellSize + cellSize / 2;
                int baselineOffset = (metrics.getAscent() - metrics.getDescent()) / 2;
                g.drawString(label, centerX - metrics.stringWidth(label) / 2,
                        top - COORDINATE_SPACE / 2 + baselineOffset);
                g.drawString(label,
                        left - COORDINATE_SPACE / 2 - metrics.stringWidth(label) / 2,
                        centerY + baselineOffset);
            }
            drawCharacters(g, left, top, cellSize);
        } finally {
            g.dispose();
        }
    }

    private void drawCharacters(Graphics2D g, int left, int top, int cellSize) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int diameter = Math.max(1, cellSize * 3 / 4);
        Font roleFont = getFont().deriveFont(Font.BOLD, Math.max(1, diameter * 0.43f));
        Font healthFont = getFont().deriveFont(Font.BOLD, Math.max(1, diameter * 0.34f));
        int textOffset = Math.round(diameter * 0.20f);

        for (Game.CharacterState character : snapshot.characters()) {
            int centerX = left + character.position().col() * cellSize + cellSize / 2;
            int centerY = top + character.position().row() * cellSize + cellSize / 2;
            g.setColor(character.owner() == 1 ? PLAYER_ONE : PLAYER_TWO);
            g.fillOval(centerX - diameter / 2, centerY - diameter / 2, diameter, diameter);

            char initial = character.type().charAt(0);
            String symbol = String.valueOf(character.owner() == 1 ? initial : Character.toLowerCase(initial));
            g.setColor(Color.WHITE);
            g.setFont(roleFont);
            drawCentered(g, symbol, centerX, centerY - textOffset);
            g.setFont(healthFont);
            drawCentered(g, Integer.toString(character.health()), centerX, centerY + textOffset);
        }
    }

    private void drawCentered(Graphics2D g, String text, int centerX, int centerY) {
        FontMetrics metrics = g.getFontMetrics();
        g.drawString(text, centerX - metrics.stringWidth(text) / 2,
                centerY + (metrics.getAscent() - metrics.getDescent()) / 2);
    }
}
