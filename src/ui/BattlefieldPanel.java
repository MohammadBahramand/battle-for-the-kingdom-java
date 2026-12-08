package ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import javax.swing.JPanel;

/** Static board preview; no gameplay state or input handling yet. */
public class BattlefieldPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final int BOARD_SIZE = 8;
    private static final int PADDING = 20;
    private static final int COORDINATE_SPACE = 28;
    private static final Color LIGHT_CELL = new Color(250, 248, 242);
    private static final Color DARK_CELL = new Color(232, 228, 216);
    private static final Color GRID = new Color(164, 159, 146);

    public BattlefieldPanel() {
        setBackground(new Color(244, 242, 236));
        setForeground(new Color(75, 73, 66));
        setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        getAccessibleContext().setAccessibleName("Empty battlefield");
        getAccessibleContext().setAccessibleDescription(
                "8 by 8 empty board. Rows and columns run from 0 to 7, starting at the top left.");
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);

        Insets insets = getInsets();
        int availableWidth = getWidth() - insets.left - insets.right
                - 2 * PADDING - COORDINATE_SPACE;
        int availableHeight = getHeight() - insets.top - insets.bottom
                - 2 * PADDING - COORDINATE_SPACE;
        int cellSize = Math.min(availableWidth, availableHeight) / BOARD_SIZE;
        if (cellSize <= 0) {
            return;
        }

        int boardSize = cellSize * BOARD_SIZE;
        int left = insets.left + PADDING + COORDINATE_SPACE
                + (availableWidth - boardSize) / 2;
        int top = insets.top + PADDING + COORDINATE_SPACE
                + (availableHeight - boardSize) / 2;

        Graphics2D g = (Graphics2D) graphics.create();
        try {
            for (int row = 0; row < BOARD_SIZE; row++) {
                for (int col = 0; col < BOARD_SIZE; col++) {
                    g.setColor((row + col) % 2 == 0 ? LIGHT_CELL : DARK_CELL);
                    g.fillRect(left + col * cellSize, top + row * cellSize,
                            cellSize, cellSize);
                }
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
        } finally {
            g.dispose();
        }
    }
}
