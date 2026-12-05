package view;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.RenderingHints;
import java.util.Arrays;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Shared colours and fonts for every DoGether screen, so they all match the
 * mockup. Use these instead of picking colours in each view.
 * The names match StickerStyle, so switching over is a find-and-replace.
 */
public final class Theme {
    /** Page background behind the whiteboard. */
    public static final Color BACKGROUND = new Color(0xF7F3EC);
    /** The whiteboard surface. */
    public static final Color WHITEBOARD = Color.WHITE;
    /** The dots on the whiteboard, drawn every DOT_SPACING pixels. */
    public static final Color DOTS = new Color(0xECE6DB);
    /** The whiteboard's rounded frame and thin borders. */
    public static final Color FRAME = new Color(0xD9D6D0);
    /** Thin line under each task. */
    public static final Color LINE = new Color(0xEFEAE2);
    /** Main text. */
    public static final Color TEXT = new Color(0x2E2A26);
    /** Small and secondary text. */
    public static final Color MUTED = new Color(0x6E675F);
    /** Error messages. */
    public static final Color ERROR = new Color(0xA32D2D);
    /** Rose accent for interactive text and highlights. */
    public static final Color ACCENT = new Color(0xD4537E);
    /** The star icon and star count. */
    public static final Color STAR = new Color(0xE0A526);

    /** Text and border colour for in-progress tasks. */
    public static final Color STATUS_PROGRESS_INK = new Color(0x92651F);

    /** Pastel pink, for highlights and board cards. */
    public static final Color PINK = new Color(0xF9D5E2);
    /** Pastel mint, for highlights and board cards. */
    public static final Color MINT = new Color(0xC9EEDD);
    /** Pastel butter yellow, for highlights and board cards. */
    public static final Color BUTTER = new Color(0xFBE3B2);
    /** Pastel lavender, for highlights and board cards. */
    public static final Color LAVENDER = new Color(0xDEDAFB);
    /** Pastel sky blue, for highlights and board cards. */
    public static final Color SKY = new Color(0xD3E6F9);

    /** Empty part of a progress bar. */
    public static final Color PROGRESS_TRACK = new Color(0xEFEAE2);
    /** Filled part of a progress bar. */
    public static final Color PROGRESS_FILL = new Color(0x8FD3B8);

    /** Space between the whiteboard dots, in pixels. */
    public static final int DOT_SPACING = 20;

    private static final String TITLE_FONT = "Cormorant Garamond";
    private static final String BODY_FONT = "DM Sans";
    private static final List<Color> PASTELS = List.of(PINK, MINT, BUTTER, LAVENDER, SKY);

    private Theme() {
    }

    /**
     * Returns the title font, or a serif font if Cormorant Garamond isn't installed.
     *
     * @param size the font size
     * @return the title font
     */
    public static Font getTitleFont(float size) {
        return font(TITLE_FONT, Font.SERIF, Font.BOLD, size);
    }

    /**
     * Returns the body font, or a sans-serif font if DM Sans isn't installed.
     *
     * @param style Font.PLAIN, Font.BOLD or Font.ITALIC
     * @param size the font size
     * @return the body font
     */
    public static Font getBodyFont(int style, float size) {
        return font(BODY_FONT, Font.SANS_SERIF, style, size);
    }

    /**
     * Picks a pastel for the n-th list or board, cycling through the five pastels,
     * so neighbouring lists and board cards get different colours.
     *
     * @param index the position of the list or board, starting at 0
     * @return one of the five pastel colours
     */
    public static Color getPastel(int index) {
        return PASTELS.get(Math.floorMod(index, PASTELS.size()));
    }

    private static Font font(String wanted, String fallback, int style, float size) {
        final String[] installed = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
        final String family;
        if (Arrays.asList(installed).contains(wanted)) {
            family = wanted;
        } else {
            family = fallback;
        }
        return new Font(family, style, Math.round(size)).deriveFont(size);
    }

    /**
     * Creates the rounded white card that holds a view's form.
     *
     * @return the card panel
     */
    public static JPanel createCard() {
        final JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                final Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(WHITEBOARD);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 28, 28);
                g2.setColor(FRAME);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 28, 28);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(36, 44, 36, 44));
        return card;
    }

    /**
     * Creates a small label stacked above a styled input field.
     *
     * @param text the label text
     * @param field the input field to style and place under the label
     * @return the panel containing the label and the field
     */
    public static JPanel labeled(String text, JComponent field) {
        final JPanel row = new JPanel();
        row.setOpaque(false);
        row.setLayout(new BoxLayout(row, BoxLayout.Y_AXIS));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        final JLabel label = new JLabel(text);
        label.setFont(getBodyFont(Font.PLAIN, 12f));
        label.setForeground(MUTED);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        field.setFont(getBodyFont(Font.PLAIN, 14f));
        field.setForeground(TEXT);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(FRAME),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);

        row.add(label);
        row.add(javax.swing.Box.createVerticalStrut(4));
        row.add(field);
        return row;
    }
}
