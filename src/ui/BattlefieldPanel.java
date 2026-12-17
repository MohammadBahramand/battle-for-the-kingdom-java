package ui;

import game.board.Battlefield;
import game.board.Position;
import game.character.GameCharacter;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/** Draws the current occupants of a battlefield. */
public class BattlefieldPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final int BOARD_SIZE = Battlefield.SIZE;
    private static final int PADDING = 20;
    private static final int COORDINATE_SPACE = 28;
    private static final Color LIGHT_CELL = new Color(250, 248, 242);
    private static final Color DARK_CELL = new Color(232, 228, 216);
    private static final Color GRID = new Color(164, 159, 146);
    private static final Color PLAYER_ONE = new Color(38, 76, 126);
    private static final Color PLAYER_TWO = new Color(151, 52, 54);
    private static final Color SELECTED_CELL = new Color(255, 226, 151);

    static final String SELECTED_POSITION_PROPERTY = "selectedPosition";

    private final Battlefield battlefield;
    private Position selectedPosition;

    public BattlefieldPanel(Battlefield battlefield) {
        this.battlefield = battlefield;
        setBackground(new Color(244, 242, 236));
        setForeground(new Color(75, 73, 66));
        setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        getAccessibleContext().setAccessibleName("Battlefield");
        getAccessibleContext().setAccessibleDescription(
                "8 by 8 board. Uppercase blue markers are Player 1; lowercase red markers are Player 2.");
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent event) {
                if (SwingUtilities.isLeftMouseButton(event)) {
                    selectCellAt(event.getX(), event.getY());
                }
            }
        });
    }

    GameCharacter getSelectedCharacter() {
        if (selectedPosition == null) {
            return null;
        }
        GameCharacter character = battlefield.getCharacterAt(selectedPosition);
        return character != null && character.isAlive() ? character : null;
    }

    private void selectCellAt(int x, int y) {
        BoardLayout layout = boardLayout();
        int relativeX = x - layout.left();
        int relativeY = y - layout.top();
        int size = BOARD_SIZE * layout.cellSize();
        if (relativeX < 0 || relativeY < 0 || relativeX >= size || relativeY >= size) {
            return;
        }

        Position previous = selectedPosition;
        selectedPosition = new Position(relativeY / layout.cellSize(), relativeX / layout.cellSize());
        firePropertyChange(SELECTED_POSITION_PROPERTY, previous, selectedPosition);
        repaint();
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
            for (int row = 0; row < BOARD_SIZE; row++) {
                for (int col = 0; col < BOARD_SIZE; col++) {
                    g.setColor((row + col) % 2 == 0 ? LIGHT_CELL : DARK_CELL);
                    g.fillRect(left + col * cellSize, top + row * cellSize,
                            cellSize, cellSize);
                }
            }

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
        g.setFont(getFont().deriveFont(Font.BOLD, Math.max(1, cellSize * 0.37f)));
        FontMetrics metrics = g.getFontMetrics();
        int diameter = Math.max(1, cellSize * 3 / 4);

        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                GameCharacter character = battlefield.getCharacterAt(new Position(row, col));
                if (character == null || !character.isAlive()) {
                    continue;
                }

                int centerX = left + col * cellSize + cellSize / 2;
                int centerY = top + row * cellSize + cellSize / 2;
                g.setColor(character.getOwner() == 1 ? PLAYER_ONE : PLAYER_TWO);
                g.fillOval(centerX - diameter / 2, centerY - diameter / 2, diameter, diameter);

                String symbol = String.valueOf(character.getSymbol());
                g.setColor(Color.WHITE);
                g.drawString(symbol, centerX - metrics.stringWidth(symbol) / 2,
                        centerY + (metrics.getAscent() - metrics.getDescent()) / 2);
            }
        }
    }
}
