package view;

import entity.TaskStatus;
import interface_adapter.board.BoardState;
import interface_adapter.board.BoardViewModel;
import interface_adapter.filter_tasks_by_status.FilterTasksController;
import java.awt.BasicStroke;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * A row of buttons that filters the board by status (All, To do, In progress,
 * Done), plus an "Only my tasks" checkbox. Every change calls
 * FilterTasksController right away. The board itself then shows only the
 * matching tasks (see TaskListsPanel), so this panel has no result list of its own.
 */
public class FilterTasksPanel extends JPanel implements PropertyChangeListener {
    /** Label for the button that shows tasks of every status. */
    static final String ALL_LABEL = "All";

    private static final int BUTTON_GAP = 6;
    private static final int SECTION_GAP = 14;
    private static final int CHECKBOX_SIZE = 16;
    private static final int CHECKBOX_ARC = 5;
    private static final int CHECKBOX_GAP = 8;
    private static final float CONTROL_SIZE = 13f;
    private static final float FOOTER_SIZE = 12f;

    private final BoardViewModel viewModel;
    private final FilterTasksController controller;
    /** One button per status, in order; the null key is the All button. */
    private final Map<TaskStatus, StatusButton> statusButtons = new LinkedHashMap<>();
    private final JCheckBox onlyMineBox = new JCheckBox("Only my tasks");
    private final JLabel countLabel = new JLabel(" ");
    private final JLabel errorLabel = new JLabel(" ");
    private TaskStatus selectedStatus;
    private String currentUsername = "";

    /**
     * Creates the filter panel with All selected.
     *
     * @param viewModel the shared board view model to listen to
     * @param controller the controller that runs the FilterTasks use case
     */
    public FilterTasksPanel(BoardViewModel viewModel, FilterTasksController controller) {
        this.viewModel = viewModel;
        this.controller = controller;
        viewModel.addPropertyChangeListener(this);

        setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));
        setOpaque(false);

        addStatusButton(null, ALL_LABEL);
        for (TaskStatus status : TaskStatus.values()) {
            addStatusButton(status, readable(status));
        }
        add(Box.createHorizontalStrut(SECTION_GAP));
        styleOnlyMineCheckBox();
        add(onlyMineBox);
        add(Box.createHorizontalStrut(SECTION_GAP));
        countLabel.setForeground(Theme.MUTED);
        countLabel.setFont(Theme.getBodyFont(Font.PLAIN, FOOTER_SIZE));
        add(countLabel);
        add(Box.createHorizontalStrut(BUTTON_GAP));
        errorLabel.setForeground(Theme.ERROR);
        errorLabel.setFont(Theme.getBodyFont(Font.PLAIN, FOOTER_SIZE));
        add(errorLabel);

        onlyMineBox.addActionListener(event -> applyFilter());
        selectStatus(null);
    }

    /**
     * Sets the user who is logged in, so the filter knows whose board access to check
     * and whose tasks "Only my tasks" means.
     *
     * @param currentUsername the logged-in user's username
     */
    public void setCurrentUsername(String currentUsername) {
        this.currentUsername = currentUsername;
    }

    /**
     * Runs the filter with the selected status button and the checkbox.
     * If no user is set yet, shows a message instead of calling the controller.
     */
    public void applyFilter() {
        if (currentUsername == null || currentUsername.isBlank()) {
            errorLabel.setText("Log in to filter tasks");
            return;
        }
        final List<String> members;
        if (onlyMineBox.isSelected()) {
            members = List.of(currentUsername);
        } else {
            members = Collections.emptyList();
        }
        controller.execute(currentUsername, viewModel.getState().getBoardId(), selectedStatus, members);
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        final BoardState state = viewModel.getState();
        final String error = state.getError();
        if (error != null && !error.isEmpty()) {
            errorLabel.setText(error);
            return;
        }
        errorLabel.setText(" ");
        if (!state.isFiltered()) {
            countLabel.setText(" ");
        } else if (state.getVisibleTaskIds().size() == 1) {
            countLabel.setText("1 task");
        } else {
            countLabel.setText(state.getVisibleTaskIds().size() + " tasks");
        }
    }

    /**
     * Turns TO_DO into "To do" and so on.
     *
     * @param status the status to show
     * @return a readable name for the status
     */
    static String readable(TaskStatus status) {
        final String lower = status.name().replace('_', ' ').toLowerCase(Locale.ROOT);
        return Character.toUpperCase(lower.charAt(0)) + lower.substring(1);
    }

    /**
     * Returns the button for a status.
     *
     * @param status the status, or null for the All button
     * @return that status's button
     */
    JButton getStatusButton(TaskStatus status) {
        return statusButtons.get(status);
    }

    /**
     * Returns the status of the selected button.
     *
     * @return the selected status, or null when All is selected
     */
    TaskStatus getSelectedStatus() {
        return selectedStatus;
    }

    JCheckBox getOnlyMineBox() {
        return onlyMineBox;
    }

    JLabel getCountLabel() {
        return countLabel;
    }

    JLabel getErrorLabel() {
        return errorLabel;
    }

    private void addStatusButton(TaskStatus status, String label) {
        final StatusButton button = new StatusButton(label);
        button.addActionListener(event -> {
            selectStatus(status);
            applyFilter();
        });
        if (!statusButtons.isEmpty()) {
            add(Box.createHorizontalStrut(BUTTON_GAP));
        }
        statusButtons.put(status, button);
        add(button);
    }

    private void selectStatus(TaskStatus status) {
        selectedStatus = status;
        for (Map.Entry<TaskStatus, StatusButton> entry : statusButtons.entrySet()) {
            entry.getValue().setChosen(entry.getKey() == status);
        }
    }

    private void styleOnlyMineCheckBox() {
        onlyMineBox.setOpaque(false);
        onlyMineBox.setFocusPainted(false);
        onlyMineBox.setForeground(Theme.TEXT);
        onlyMineBox.setFont(Theme.getBodyFont(Font.PLAIN, CONTROL_SIZE));
        onlyMineBox.setIcon(new CheckBoxIcon());
        onlyMineBox.setIconTextGap(CHECKBOX_GAP);
        onlyMineBox.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        onlyMineBox.setBorder(BorderFactory.createEmptyBorder(2, 0, 2, 0));
    }

    /**
     * A rounded status button. The chosen one is filled with the Theme accent;
     * the others are white with a thin frame line.
     */
    private static final class StatusButton extends JButton {
        private static final int ARC = 16;
        private static final int VERTICAL_PADDING = 6;
        private static final int HORIZONTAL_PADDING = 14;
        private boolean chosen;

        StatusButton(String text) {
            super(text);
            setFont(Theme.getBodyFont(Font.BOLD, CONTROL_SIZE));
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(
                    VERTICAL_PADDING, HORIZONTAL_PADDING, VERTICAL_PADDING, HORIZONTAL_PADDING));
        }

        void setChosen(boolean chosen) {
            this.chosen = chosen;
            setForeground(chosen ? Theme.WHITEBOARD : Theme.TEXT);
            repaint();
        }

        boolean isChosen() {
            return chosen;
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            final Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (chosen) {
                g.setColor(Theme.ACCENT);
            } else if (getModel().isRollover()) {
                g.setColor(Theme.BACKGROUND);
            } else {
                g.setColor(Theme.WHITEBOARD);
            }
            g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, ARC, ARC);
            if (!chosen) {
                g.setColor(Theme.FRAME);
                g.setStroke(new BasicStroke(1f));
                g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, ARC, ARC);
            }
            g.dispose();
            super.paintComponent(graphics);
        }

        @Override
        public Dimension getMaximumSize() {
            return getPreferredSize();
        }
    }

    /**
     * Rounded pastel checkbox icon matching the {@link Theme} palette.
     */
    private static final class CheckBoxIcon implements Icon {
        private static final float CHECK_STROKE = 1.8f;
        private static final int CHECK_X1 = 4;
        private static final int CHECK_Y1 = 8;
        private static final int CHECK_X2 = 7;
        private static final int CHECK_Y2 = 11;
        private static final int CHECK_X3 = 12;
        private static final int CHECK_Y3 = 5;

        @Override
        public void paintIcon(Component component, Graphics graphics, int x, int y) {
            final AbstractButton button = (AbstractButton) component;
            final boolean selected = button.isSelected();
            final boolean hovered = button.getModel().isRollover();

            final Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (selected) {
                g.setColor(Theme.MINT);
            } else if (hovered) {
                g.setColor(Theme.BACKGROUND);
            } else {
                g.setColor(Theme.WHITEBOARD);
            }
            g.fillRoundRect(x, y, CHECKBOX_SIZE - 1, CHECKBOX_SIZE - 1, CHECKBOX_ARC, CHECKBOX_ARC);

            if (selected || hovered) {
                g.setColor(Theme.MUTED);
            } else {
                g.setColor(Theme.FRAME);
            }
            g.drawRoundRect(x, y, CHECKBOX_SIZE - 1, CHECKBOX_SIZE - 1, CHECKBOX_ARC, CHECKBOX_ARC);

            if (selected) {
                g.setColor(Theme.TEXT);
                g.setStroke(new BasicStroke(CHECK_STROKE, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.drawLine(x + CHECK_X1, y + CHECK_Y1, x + CHECK_X2, y + CHECK_Y2);
                g.drawLine(x + CHECK_X2, y + CHECK_Y2, x + CHECK_X3, y + CHECK_Y3);
            }
            g.dispose();
        }

        @Override
        public int getIconWidth() {
            return CHECKBOX_SIZE;
        }

        @Override
        public int getIconHeight() {
            return CHECKBOX_SIZE;
        }
    }
}
