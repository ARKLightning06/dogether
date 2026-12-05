package view;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JButton;

/**
 * A rounded "pill" button in the DoGether style, used instead of Swing's default grey button.
 * It can be filled (like + New board) or outlined (like Sign out).
 */
public class PillButton extends JButton {
    private final Color fill;
    private final Color outline;

    /**
     * Creates a pill button.
     *
     * @param text the button's text
     * @param fill the background colour, or null for none
     * @param textColour the text colour
     * @param outline the border colour, or null for none
     */
    public PillButton(String text, Color fill, Color textColour, Color outline) {
        super(text);
        this.fill = fill;
        this.outline = outline;
        setFont(Theme.getBodyFont(Font.PLAIN, 14f));
        setForeground(textColour);
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    @Override
    protected void paintComponent(Graphics g) {
        final Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        final int arc = getHeight();
        if (fill != null) {
            final Color shade;
            if (getModel().isPressed()) {
                shade = fill.darker();
            } else {
                shade = fill;
            }
            g2.setColor(shade);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
        }
        if (outline != null) {
            g2.setColor(outline);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
