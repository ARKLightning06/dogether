package view;

import entity.Permission;
import entity.TaskStatus;
import interface_adapter.board.BoardState;
import interface_adapter.board.BoardViewModel;
import interface_adapter.filter_tasks_by_status.FilterTasksController;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Consumer;
import javax.swing.AbstractAction;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.ScrollPaneConstants;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.basic.ComboPopup;

/**
 * Lets the user filter the board's tasks by status, and optionally show only
 * their own tasks. Every change calls FilterTasksController right away, and the
 * list redraws when BoardViewModel fires.
 */
public class FilterTasksPanel extends JPanel implements PropertyChangeListener {
    private static final int OUTER_VERTICAL_PADDING = 14;
    private static final int OUTER_HORIZONTAL_PADDING = 16;
    private static final int PANEL_GAP = 8;
    private static final int SCROLLBAR_WIDTH = 8;
    private static final int SCROLL_INCREMENT = 18;
    private static final int CHECKBOX_SIZE = 16;
    private static final int CHECKBOX_ARC = 5;
    private static final int CHECKBOX_GAP = 8;
    private static final int COMBO_VERTICAL_PADDING = 6;
    private static final int COMBO_HORIZONTAL_PADDING = 10;
    private static final int COMBO_ARROW_WIDTH = 28;
    private static final int ROW_VERTICAL_PADDING = 11;
    private static final int ROW_HORIZONTAL_PADDING = 9;
    private static final int HIGHLIGHT_ARC = 8;
    private static final int HIGHLIGHT_EXTRA_WIDTH = 6;
    private static final int HIGHLIGHT_BOTTOM_MARGIN = 2;
    private static final float TITLE_SIZE = 20f;
    private static final float RESULT_SIZE = 14f;
    private static final float CONTROL_SIZE = 13f;
    private static final float FOOTER_SIZE = 12f;

    private final BoardViewModel viewModel;
    private final FilterTasksController controller;
    private final JComboBox<TaskStatus> statusBox = new JComboBox<>(TaskStatus.values());
    private final JCheckBox onlyMineBox = new JCheckBox("Only my tasks");
    private final DefaultListModel<String> results = new DefaultListModel<>();
    private final List<String> resultIds = new ArrayList<>();
    private Consumer<String> taskClickListener = id -> { };
    private final JLabel countLabel = new JLabel(" ");
    private final JLabel errorLabel = new JLabel(" ");
    private String currentUsername = "";

    /**
     * Creates the filter panel.
     *
     * @param viewModel the shared board view model to listen to
     * @param controller the controller that runs the FilterTasks use case
     */
    public FilterTasksPanel(BoardViewModel viewModel, FilterTasksController controller) {
        this.viewModel = viewModel;
        this.controller = controller;
        viewModel.addPropertyChangeListener(this);

        setLayout(new BorderLayout(0, PANEL_GAP));
        setBackground(Theme.WHITEBOARD);
        setBorder(BorderFactory.createEmptyBorder(
                OUTER_VERTICAL_PADDING,
                OUTER_HORIZONTAL_PADDING,
                OUTER_VERTICAL_PADDING,
                OUTER_HORIZONTAL_PADDING));

        add(buildControls(), BorderLayout.NORTH);
        add(buildResultsList(), BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);

        statusBox.addActionListener(e -> applyFilter());
        onlyMineBox.addActionListener(e -> applyFilter());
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
     * Runs the filter with the current status and checkbox choices.
     * If no user is set yet, shows a message instead of calling the controller.
     */
    public void applyFilter() {
        if (currentUsername == null || currentUsername.isBlank()) {
            errorLabel.setText("Log in to filter tasks");
            return;
        }
        final TaskStatus status = (TaskStatus) statusBox.getSelectedItem();
        final List<String> members;
        if (onlyMineBox.isSelected()) {
            members = List.of(currentUsername);
        } else {
            members = Collections.emptyList();
        }
        controller.execute(currentUsername, viewModel.getState().getBoardId(), status, members);
    }

    /**
     * Connects filtered task activation to the board's task action.
     *
     * @param listener receives the selected task ID
     */
    public void setTaskClickListener(Consumer<String> listener) {
        taskClickListener = Objects.requireNonNull(listener);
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
        results.clear();
        resultIds.clear();
        final int size = Math.min(state.getVisibleTaskIds().size(), state.getVisibleTaskNames().size());
        for (int i = 0; i < size; i++) {
            resultIds.add(state.getVisibleTaskIds().get(i));
            results.addElement(state.getVisibleTaskNames().get(i));
        }
        final int count = results.size();
        if (count == 1) {
            countLabel.setText("1 task");
        } else {
            countLabel.setText(count + " tasks");
        }
    }

    JComboBox<TaskStatus> getStatusBox() {
        return statusBox;
    }

    JCheckBox getOnlyMineBox() {
        return onlyMineBox;
    }

    DefaultListModel<String> getResults() {
        return results;
    }

    JLabel getErrorLabel() {
        return errorLabel;
    }

    private JPanel buildControls() {
        final JPanel controls = new JPanel(new GridLayout(0, 1, 0, PANEL_GAP));
        controls.setOpaque(false);

        final JLabel title = new HighlightLabel("Filter tasks");
        title.setFont(Theme.getTitleFont(TITLE_SIZE));
        title.setForeground(Theme.TEXT);

        styleStatusComboBox();
        styleOnlyMineCheckBox();

        controls.add(title);
        controls.add(statusBox);
        controls.add(onlyMineBox);
        return controls;
    }

    private void styleStatusComboBox() {
        statusBox.setUI(new ThemedComboBoxUI());
        statusBox.setRenderer(new StatusRenderer());
        statusBox.setSelectedItem(TaskStatus.TO_DO);
        statusBox.setFont(Theme.getBodyFont(Font.BOLD, CONTROL_SIZE));
        statusBox.setForeground(Theme.TEXT);
        statusBox.setBackground(Theme.BACKGROUND);
        statusBox.setFocusable(false);
        statusBox.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        statusBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.FRAME, 1, true),
                BorderFactory.createEmptyBorder(
                        COMBO_VERTICAL_PADDING,
                        COMBO_HORIZONTAL_PADDING,
                        COMBO_VERTICAL_PADDING,
                        COMBO_HORIZONTAL_PADDING)));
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

    private JScrollPane buildResultsList() {
        final JList<String> list = new JList<>(results);
        list.setCellRenderer(new TaskRowRenderer());
        list.setBackground(Theme.WHITEBOARD);
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        list.setToolTipText("Click or press Enter to edit a task");
        list.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                final int index = list.locationToIndex(event.getPoint());
                if (event.getButton() == MouseEvent.BUTTON1 && event.getClickCount() == 1
                        && index >= 0 && list.getCellBounds(index, index).contains(event.getPoint())) {
                    activateResult(index);
                }
            }
        });
        list.getInputMap().put(KeyStroke.getKeyStroke("ENTER"), "openTask");
        list.getActionMap().put("openTask", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                activateResult(list.getSelectedIndex());
            }
        });
        final JScrollPane scroll = new JScrollPane(list);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setBackground(Theme.WHITEBOARD);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(SCROLL_INCREMENT);
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(SCROLLBAR_WIDTH, 0));
        scroll.getVerticalScrollBar().setUI(new SlimScrollBarUI());
        return scroll;
    }

    private void activateResult(int index) {
        final BoardState state = viewModel.getState();
        if (index >= 0 && index < resultIds.size()
                && state.getMembers().get(currentUsername) == Permission.EDIT) {
            final String id = resultIds.get(index);
            if (state.getTaskIds().contains(id)) {
                taskClickListener.accept(id);
            }
        }
    }

    private JPanel buildFooter() {
        final JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        countLabel.setForeground(Theme.MUTED);
        countLabel.setFont(Theme.getBodyFont(Font.PLAIN, FOOTER_SIZE));
        errorLabel.setForeground(Theme.ERROR);
        errorLabel.setFont(Theme.getBodyFont(Font.PLAIN, FOOTER_SIZE));
        footer.add(countLabel, BorderLayout.WEST);
        footer.add(errorLabel, BorderLayout.EAST);
        return footer;
    }

    /**
     * Turns TO_DO into "To do" and so on, for the dropdown.
     *
     * @param status the status to show
     * @return a readable name for the status
     */
    static String readable(TaskStatus status) {
        final String lower = status.name().replace('_', ' ').toLowerCase(Locale.ROOT);
        return Character.toUpperCase(lower.charAt(0)) + lower.substring(1);
    }

    /**
     * Shows statuses in the dropdown as "To do", "In progress", "Done".
     */
    private static final class StatusRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                      boolean isSelected, boolean cellHasFocus) {
            final Object text;
            if (value instanceof TaskStatus) {
                text = readable((TaskStatus) value);
            } else {
                text = value;
            }
            final JLabel label = (JLabel) super.getListCellRendererComponent(
                    list, text, index, isSelected, cellHasFocus);
            label.setFont(Theme.getBodyFont(index < 0 || isSelected ? Font.BOLD : Font.PLAIN, CONTROL_SIZE));
            label.setForeground(Theme.TEXT);
            if (index < 0) {
                label.setOpaque(false);
                label.setBorder(BorderFactory.createEmptyBorder());
            } else {
                label.setOpaque(true);
                label.setBackground(isSelected ? Theme.LAVENDER : Theme.WHITEBOARD);
                label.setBorder(BorderFactory.createEmptyBorder(
                        COMBO_VERTICAL_PADDING,
                        COMBO_HORIZONTAL_PADDING,
                        COMBO_VERTICAL_PADDING,
                        COMBO_HORIZONTAL_PADDING));
            }
            return label;
        }
    }

    /**
     * Custom {@link BasicComboBoxUI} matching the {@link Theme} palette.
     */
    private static final class ThemedComboBoxUI extends BasicComboBoxUI {
        private static final int CHEVRON_HALF_WIDTH = 4;
        private static final int CHEVRON_HEIGHT = 4;
        private static final float CHEVRON_STROKE = 1.6f;

        @Override
        protected JButton createArrowButton() {
            final JButton arrow = new JButton() {
                @Override
                protected void paintComponent(Graphics graphics) {
                    final Graphics2D g = (Graphics2D) graphics.create();
                    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g.setColor(Theme.MUTED);
                    g.setStroke(new BasicStroke(CHEVRON_STROKE, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    final int centerX = getWidth() / 2;
                    final int centerY = getHeight() / 2;
                    g.drawLine(centerX - CHEVRON_HALF_WIDTH, centerY - 2,
                            centerX, centerY + CHEVRON_HEIGHT - 2);
                    g.drawLine(centerX, centerY + CHEVRON_HEIGHT - 2,
                            centerX + CHEVRON_HALF_WIDTH, centerY - 2);
                    g.dispose();
                }
            };
            arrow.setBorder(BorderFactory.createEmptyBorder());
            arrow.setContentAreaFilled(false);
            arrow.setFocusPainted(false);
            arrow.setOpaque(false);
            arrow.setPreferredSize(new Dimension(COMBO_ARROW_WIDTH, 0));
            arrow.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            return arrow;
        }

        @Override
        protected ComboPopup createPopup() {
            final BasicComboPopup popup = new BasicComboPopup(comboBox);
            popup.setBorder(BorderFactory.createLineBorder(Theme.FRAME, 1, true));
            popup.getList().setBackground(Theme.WHITEBOARD);
            popup.getList().setSelectionBackground(Theme.LAVENDER);
            popup.getList().setSelectionForeground(Theme.TEXT);
            return popup;
        }

        @Override
        public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
            g.setColor(Theme.BACKGROUND);
            g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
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

            g.setColor(selected || hovered ? Theme.MUTED : Theme.FRAME);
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

    /**
     * Draws each task as a row with a thin line underneath, no boxes.
     */
    private static final class TaskRowRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                      boolean isSelected, boolean cellHasFocus) {
            final JLabel row = (JLabel) super.getListCellRendererComponent(
                    list, "•  " + value + "  ›", index, isSelected, cellHasFocus);
            row.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.LINE),
                    BorderFactory.createEmptyBorder(
                            ROW_VERTICAL_PADDING,
                            ROW_HORIZONTAL_PADDING,
                            ROW_VERTICAL_PADDING,
                            ROW_HORIZONTAL_PADDING)));
            row.setForeground(Theme.TEXT);
            row.setFont(Theme.getBodyFont(Font.PLAIN, RESULT_SIZE));
            if (isSelected) {
                row.setBackground(Theme.LAVENDER);
            } else {
                row.setBackground(Theme.WHITEBOARD);
            }
            return row;
        }
    }

    /**
     * A label with a pastel highlighter stroke behind the lower half of the text.
     */
    private static final class HighlightLabel extends JLabel {
        HighlightLabel(String text) {
            super(text);
        }

        @Override
        protected void paintComponent(Graphics g) {
            final Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Theme.LAVENDER);
            final int textWidth = g2.getFontMetrics(getFont()).stringWidth(getText());
            final int top = getHeight() / 2;
            g2.fillRoundRect(0, top, textWidth + HIGHLIGHT_EXTRA_WIDTH,
                    getHeight() - top - HIGHLIGHT_BOTTOM_MARGIN, HIGHLIGHT_ARC, HIGHLIGHT_ARC);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Slim, rounded scrollbar matching the {@link Theme} palette without arrow buttons.
     */
    private static final class SlimScrollBarUI extends BasicScrollBarUI {
        private static final int THUMB_ARC = 8;
        private static final int THUMB_HORIZONTAL_INSET = 3;
        private static final int THUMB_VERTICAL_INSET = 4;

        @Override
        protected void configureScrollBarColors() {
            this.trackColor = Theme.BACKGROUND;
            this.thumbColor = Theme.FRAME;
        }

        @Override
        protected JButton createDecreaseButton(int orientation) {
            return zeroButton();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return zeroButton();
        }

        private JButton zeroButton() {
            final JButton button = new JButton();
            button.setPreferredSize(new Dimension(0, 0));
            button.setMinimumSize(new Dimension(0, 0));
            button.setMaximumSize(new Dimension(0, 0));
            return button;
        }

        @Override
        protected void paintTrack(Graphics graphics, JComponent component, Rectangle trackBounds) {
            graphics.setColor(Theme.BACKGROUND);
            graphics.fillRect(trackBounds.x, trackBounds.y, trackBounds.width, trackBounds.height);
        }

        @Override
        protected void paintThumb(Graphics graphics, JComponent component, Rectangle thumbBounds) {
            if (thumbBounds.isEmpty() || !scrollbar.isEnabled()) {
                return;
            }
            final Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(isDragging || isThumbRollover() ? Theme.MUTED : Theme.FRAME);
            g.fillRoundRect(
                    thumbBounds.x + 1,
                    thumbBounds.y + 2,
                    thumbBounds.width - THUMB_HORIZONTAL_INSET,
                    thumbBounds.height - THUMB_VERTICAL_INSET,
                    THUMB_ARC,
                    THUMB_ARC);
            g.dispose();
        }
    }

    /**
     * Activates the task at the specified result row.
     *
     * @param row the index of the clicked task
     */
    void clickRow(int row) {
        activateResult(row);
    }
}
