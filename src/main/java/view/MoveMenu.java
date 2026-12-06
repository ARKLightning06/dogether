package view;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JTextField;

/**
 * The small menu the Move button opens: the board's lists to pick from, and a box
 * at the bottom to type a new list's name.
 */
public class MoveMenu extends JPopupMenu {
    /** Shown in the new list box until the user types. */
    static final String NEW_LIST_HINT = "+ New list…";
    private static final float TEXT_SIZE = 13f;
    private static final float HEADING_SIZE = 11f;
    private static final int PADDING = 8;
    private static final int OPTION_PADDING = 6;
    private static final int WIDTH = 200;
    private static final int ARC = 10;
    private static final int TICK_SIZE = 11;
    private static final int TICK_GAP = 8;

    private final Map<String, JButton> options = new LinkedHashMap<>();
    private final JTextField newListField = new HintField(NEW_LIST_HINT);

    /**
     * Creates the menu.
     *
     * @param currentList the list the task is in now, shown ticked
     * @param lists the board's lists
     * @param onPick told the name of the list the user picked or typed
     */
    public MoveMenu(String currentList, List<String> lists, Consumer<String> onPick) {
        setBackground(Theme.WHITEBOARD);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.FRAME, 1, true),
                BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING)));

        final JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);

        final JLabel heading = new JLabel("MOVE TO");
        heading.setFont(Theme.getBodyFont(Font.BOLD, HEADING_SIZE));
        heading.setForeground(Theme.MUTED);
        heading.setBorder(BorderFactory.createEmptyBorder(0, OPTION_PADDING, OPTION_PADDING, 0));
        heading.setAlignmentX(LEFT_ALIGNMENT);
        content.add(heading);

        for (String list : lists) {
            final boolean current = list.equals(currentList);
            final JButton option = new Option(list);
            // The current list gets a drawn tick; the others get the same space so the names line up.
            option.setIcon(current ? StatusIcon.tick(TICK_SIZE, Theme.MUTED) : new EmptyIcon(TICK_SIZE));
            option.setIconTextGap(TICK_GAP);
            option.setEnabled(!current);
            option.addActionListener(event -> pick(list, onPick));
            options.put(list, option);
            content.add(option);
        }

        newListField.setFont(Theme.getBodyFont(Font.PLAIN, TEXT_SIZE));
        newListField.setForeground(Theme.TEXT);
        newListField.setCaretColor(Theme.ACCENT);
        newListField.setSelectionColor(Theme.PINK);
        newListField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.LINE),
                BorderFactory.createEmptyBorder(OPTION_PADDING + 2, OPTION_PADDING, 2, OPTION_PADDING)));
        newListField.setOpaque(false);
        newListField.setAlignmentX(LEFT_ALIGNMENT);
        newListField.addActionListener(event -> {
            final String name = newListField.getText().trim();
            if (!name.isEmpty()) {
                pick(name, onPick);
            }
        });
        content.add(newListField);
        add(content);
        setPreferredSize(new Dimension(WIDTH, getPreferredSize().height));
    }

    private void pick(String list, Consumer<String> onPick) {
        setVisible(false);
        onPick.accept(list);
    }

    /**
     * Returns the option for one of the board's lists.
     *
     * @param list the list's name
     * @return its option, or null if the board has no such list
     */
    public JButton getOption(String list) {
        return options.get(list);
    }

    /**
     * Returns the box for typing a new list's name.
     *
     * @return the new list box
     */
    public JTextField getNewListField() {
        return newListField;
    }

    /** One list to pick: plain text that gets a soft background under the mouse. */
    private static final class Option extends JButton {
        Option(String text) {
            super(text);
            setFont(Theme.getBodyFont(Font.PLAIN, TEXT_SIZE));
            setForeground(Theme.TEXT);
            setHorizontalAlignment(LEFT);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(OPTION_PADDING, OPTION_PADDING,
                    OPTION_PADDING, OPTION_PADDING));
            setAlignmentX(LEFT_ALIGNMENT);
        }

        @Override
        public Dimension getMaximumSize() {
            return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            if (getModel().isRollover() && isEnabled()) {
                final Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(Theme.BACKGROUND);
                g.fillRoundRect(0, 0, getWidth(), getHeight(), ARC, ARC);
                g.dispose();
            }
            super.paintComponent(graphics);
        }
    }

    /** A text box that shows a grey hint while it's empty. */
    private static final class HintField extends JTextField {
        private final String hint;

        HintField(String hint) {
            this.hint = hint;
        }

        @Override
        public Dimension getMaximumSize() {
            return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            if (getText().isEmpty()) {
                final Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                        RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g.setColor(new Color(Theme.MUTED.getRed(), Theme.MUTED.getGreen(), Theme.MUTED.getBlue()));
                g.setFont(getFont());
                g.drawString(hint, getInsets().left,
                        getInsets().top + g.getFontMetrics().getAscent());
                g.dispose();
            }
        }
    }

    /** A blank icon that only takes up space, so every option's name starts at the same place. */
    private static final class EmptyIcon implements Icon {
        private final int size;

        EmptyIcon(int size) {
            this.size = size;
        }

        @Override
        public void paintIcon(Component component, Graphics graphics, int x, int y) {
            // Nothing to draw.
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }
    }
}
