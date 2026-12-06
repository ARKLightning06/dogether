package view;

import java.awt.CardLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/**
 * A list's title on the board. If the user can rename the list, clicking the title
 * turns it into a text box right there: Enter or clicking away saves, Escape cancels.
 */
public class ListTitle extends JPanel {
    private static final String SHOWING = "showing";
    private static final String EDITING = "editing";
    private static final float TITLE_SIZE = 21f;
    private static final int UNDERLINE = 2;
    private static final int BOTTOM_PADDING = 12;
    private static final int SIDE_PADDING = 4;
    private static final int LABEL_WIDTH = 220;
    private static final int PENCIL_SIZE = 14;
    private static final int PENCIL_GAP = 6;

    private final String listName;
    private final int taskCount;
    private final Consumer<String> onRename;
    private final JLabel label = new JLabel();
    private final JTextField field = new JTextField();
    private final CardLayout cards = new CardLayout();
    private boolean editing;

    /**
     * Creates the title.
     *
     * @param listName the list's name
     * @param taskCount how many tasks are shown in the list
     * @param onRename told the new name when the user renames the list, or null if they can't
     */
    public ListTitle(String listName, int taskCount, Consumer<String> onRename) {
        this.listName = listName;
        this.taskCount = taskCount;
        this.onRename = onRename;
        setLayout(cards);
        setOpaque(false);
        setName(listName);
        setAlignmentX(LEFT_ALIGNMENT);
        setBorder(BorderFactory.createEmptyBorder(0, SIDE_PADDING, BOTTOM_PADDING, SIDE_PADDING));

        label.setFont(Theme.getTitleFont(TITLE_SIZE));
        label.setForeground(Theme.TEXT);
        // The pencil shows after the name while the mouse is over it.
        label.setHorizontalTextPosition(SwingConstants.LEADING);
        label.setIconTextGap(PENCIL_GAP);
        showName(false);
        add(label, SHOWING);

        styleField();
        add(field, EDITING);
        cards.show(this, SHOWING);

        if (onRename != null) {
            label.setToolTipText("Click to rename this list");
            label.setCursor(Cursor.getPredefinedCursor(Cursor.TEXT_CURSOR));
            label.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent event) {
                    startEditing();
                }

                @Override
                public void mouseEntered(MouseEvent event) {
                    showName(true);
                }

                @Override
                public void mouseExited(MouseEvent event) {
                    showName(false);
                }
            });
        }
    }

    /** Shows the name and count, with a small pencil while the mouse is over it. */
    private void showName(boolean hovering) {
        label.setIcon(hovering ? StatusIcon.pencil(PENCIL_SIZE, Theme.ACCENT) : null);
        label.setText("<html><div style='width:" + (LABEL_WIDTH - PENCIL_SIZE - PENCIL_GAP) + "px'>"
                + escape(listName) + "  ·  " + taskCount + "</div></html>");
    }

    private void styleField() {
        field.setFont(Theme.getTitleFont(TITLE_SIZE));
        field.setForeground(Theme.TEXT);
        field.setCaretColor(Theme.ACCENT);
        field.setSelectionColor(Theme.PINK);
        field.setSelectedTextColor(Theme.TEXT);
        field.setOpaque(false);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, UNDERLINE, 0, Theme.ACCENT),
                BorderFactory.createEmptyBorder(0, 0, 2, 0)));
        field.addActionListener(event -> finishEditing(true));
        field.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent event) {
                if (event.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    finishEditing(false);
                }
            }
        });
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent event) {
                finishEditing(true);
            }
        });
    }

    /** Turns the title into a text box holding the list's name, all selected. */
    public void startEditing() {
        if (onRename == null || editing) {
            return;
        }
        editing = true;
        field.setText(listName);
        cards.show(this, EDITING);
        field.selectAll();
        field.requestFocusInWindow();
    }

    /**
     * Goes back to showing the title, passing on the new name if the user kept one.
     *
     * @param save whether to save what was typed, or cancel
     */
    void finishEditing(boolean save) {
        if (!editing) {
            return;
        }
        editing = false;
        cards.show(this, SHOWING);
        final String newName = field.getText().trim();
        if (save && !newName.isEmpty() && !newName.equals(listName)) {
            onRename.accept(newName);
        }
    }

    /**
     * Returns the text box used while renaming.
     *
     * @return the text box
     */
    public JTextField getField() {
        return field;
    }

    /**
     * Returns whether the title is being renamed right now.
     *
     * @return true while the text box is showing
     */
    public boolean isEditing() {
        return editing;
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
    }

    private static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
