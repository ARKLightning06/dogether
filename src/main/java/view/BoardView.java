package view;

import interface_adapter.board.BoardState;
import interface_adapter.board.BoardViewModel;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.geom.Path2D;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JLayeredPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/**
 * The board view: everything a member sees once they open a board.
 *
 * The screen doesn't create any controllers itself. It is given the parts that
 * are already built (by the app builder or a demo), places them, and keeps the
 * title and star count in sync with BoardViewModel. Each part still listens to
 * BoardViewModel on its own, so one presenter firing redraws the whole screen.
 */
public class BoardView extends JPanel implements PropertyChangeListener {
    /** Name used by ViewManagerModel to switch to this screen. */
    public static final String VIEW_NAME = "board";

    private static final String DEFAULT_TITLE = "Board";
    /** Pop-up text when finishing a task earns the board a star. */
    static final String STAR_EARNED_TEXT = "Yay! You earned a gold star!";
    /** How long the pop-up stays fully shown before it starts to fade, in milliseconds. */
    private static final int MESSAGE_MILLIS = 2500;
    /** Time between fade steps, in milliseconds. */
    private static final int FADE_STEP_MILLIS = 40;
    private static final int MARGIN = 20;
    private static final int GAP = 14;

    private final BoardViewModel viewModel;
    private final StarsShopBar starsBar;
    private final CompletionCountPanel completionPanel;
    private final FilterTasksPanel filterPanel;
    private final TaskListsPanel taskLists;
    private final JLabel titleLabel = new JLabel(DEFAULT_TITLE);
    private final JLabel errorLabel = new JLabel(" ");
    /** Pops up "+1 star earned" or how many people finished, right after completing a task. */
    private final CompletionMessage completionMessage = new CompletionMessage();
    private final Timer fadeCompletionMessage = new Timer(FADE_STEP_MILLIS, event -> fadeStep());
    private final Timer startFading = new Timer(MESSAGE_MILLIS, event -> fadeCompletionMessage.start());
    /** The part of the title row the pop-up sits in, lined up with the filter buttons. */
    private final JPanel popupRow = new PopupRow();
    /** The last completion shown, so the same one isn't shown again when the board reloads. */
    private String shownCompletion;
    private final JButton addTaskButton = new JButton("+ Add task");

    /**
     * Puts the board view together.
     *
     * @param viewModel the shared board view model
     * @param starsBar the star count and shop button (Marina), or null to leave it out
     * @param completionPanel the progress pill (Mavi)
     * @param filterPanel the task filter (Mavi)
     * @param taskLists the whiteboard with the task list cards
     * @param stickerLayer the stickers on top of the whiteboard (Marina), or null to leave it out
     * @param onAddTask what to do when "+ Add task" is clicked, for example open the task editor
     */
    public BoardView(BoardViewModel viewModel, StarsShopBar starsBar,
                       CompletionCountPanel completionPanel, FilterTasksPanel filterPanel,
                       TaskListsPanel taskLists, StickerLayer stickerLayer, Runnable onAddTask) {
        this.viewModel = viewModel;
        this.starsBar = starsBar;
        this.completionPanel = completionPanel;
        this.filterPanel = filterPanel;
        this.taskLists = taskLists;
        viewModel.addPropertyChangeListener(this);

        setLayout(new BorderLayout(GAP, GAP));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(MARGIN, MARGIN, MARGIN, MARGIN));

        add(buildHeader(onAddTask), BorderLayout.NORTH);
        add(buildWhiteboard(taskLists, stickerLayer), BorderLayout.CENTER);
        showState();
    }

    /**
     * Sets the logged-in user on the parts that need it, so the progress count and
     * "Only my tasks" are about this user.
     *
     * @param currentUsername the logged-in user's username
     */
    public void setCurrentUsername(String currentUsername) {
        completionPanel.setCurrentUsername(currentUsername);
        filterPanel.setCurrentUsername(currentUsername);
    }

    /**
     * Asks for a fresh progress count and filter result. Call this after the board
     * opens and after a task is added, edited or completed.
     */
    public void refresh() {
        completionPanel.refresh();
        filterPanel.applyFilter();
    }

    /**
     * Sets what happens when a task is clicked, either on the whiteboard or in the
     * filter results, like opening it in the task editor.
     *
     * @param listener told the id of the clicked task
     */
    public void setTaskClickListener(Consumer<String> listener) {
        taskLists.setTaskClickListener(listener);
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        showState();
    }

    JLabel getTitleLabel() {
        return titleLabel;
    }

    JLabel getErrorLabel() {
        return errorLabel;
    }

    JButton getAddTaskButton() {
        return addTaskButton;
    }

    private JPanel buildHeader(Runnable onAddTask) {
        // Row 1: the board's title on the left, stars and shop on the right.
        titleLabel.setFont(Theme.getTitleFont(34f));
        titleLabel.setForeground(Theme.TEXT);
        final JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setOpaque(false);
        titleRow.add(titleLabel, BorderLayout.WEST);
        final JPanel starsArea = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        starsArea.setOpaque(false);
        if (starsBar != null) {
            starsArea.add(starsBar);
        }
        titleRow.add(starsArea, BorderLayout.EAST);
        // The completion pop-up sits right above the filter buttons.
        completionMessage.setVisible(false);
        startFading.setRepeats(false);
        titleRow.add(popupRow, BorderLayout.CENTER);
        popupRow.add(completionMessage);

        // Under the title: an error message from any use case, shown only when there is one.
        errorLabel.setFont(Theme.getBodyFont(Font.PLAIN, 13f));
        errorLabel.setForeground(Theme.ERROR);
        errorLabel.setVisible(false);
        titleRow.add(errorLabel, BorderLayout.SOUTH);

        // Row 2: my progress on the left, the status filter in the middle,
        // and the add task button on the right.
        addTaskButton.setFont(Theme.getBodyFont(Font.BOLD, 13f));
        addTaskButton.setForeground(Theme.TEXT);
        addTaskButton.setBackground(Theme.MINT);
        addTaskButton.setOpaque(true);
        addTaskButton.setFocusPainted(false);
        addTaskButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addTaskButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.FRAME, 1, true),
                BorderFactory.createEmptyBorder(6, 14, 6, 14)));
        addTaskButton.addActionListener(event -> onAddTask.run());

        final JPanel progressRow = new JPanel(new BorderLayout());
        progressRow.setOpaque(false);
        final JPanel progressHolder = new JPanel(new BorderLayout());
        progressHolder.setOpaque(false);
        progressHolder.add(completionPanel, BorderLayout.WEST);
        progressRow.add(progressHolder, BorderLayout.WEST);
        final JPanel filterHolder = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        filterHolder.setOpaque(false);
        filterHolder.add(filterPanel);
        progressRow.add(filterHolder, BorderLayout.CENTER);
        progressRow.add(addTaskButton, BorderLayout.EAST);

        final JPanel header = new JPanel(new BorderLayout(0, 10));
        header.setOpaque(false);
        header.add(titleRow, BorderLayout.NORTH);
        header.add(progressRow, BorderLayout.SOUTH);
        return header;
    }

    private JLayeredPane buildWhiteboard(TaskListsPanel taskLists, StickerLayer stickerLayer) {
        // The task lists sit at the bottom and the stickers float on a layer above them.
        // A JLayeredPane has no layout, so both layers are resized to fill it by hand.
        final JLayeredPane whiteboard = new JLayeredPane();
        whiteboard.setBorder(BorderFactory.createLineBorder(Theme.FRAME));
        whiteboard.add(taskLists, JLayeredPane.DEFAULT_LAYER);
        if (stickerLayer != null) {
            whiteboard.add(stickerLayer, JLayeredPane.PALETTE_LAYER);
        }
        whiteboard.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent event) {
                taskLists.setBounds(0, 0, whiteboard.getWidth(), whiteboard.getHeight());
                if (stickerLayer != null) {
                    stickerLayer.setBounds(0, 0, whiteboard.getWidth(), whiteboard.getHeight());
                }
            }
        });
        return whiteboard;
    }

    private void showState() {
        final BoardState state = viewModel.getState();
        final String title = state.getTitle();
        if (title == null || title.isBlank()) {
            titleLabel.setText(DEFAULT_TITLE);
        } else {
            titleLabel.setText(title);
        }
        final String error = state.getError();
        if (error == null || error.isBlank()) {
            errorLabel.setVisible(false);
        } else {
            errorLabel.setText(error);
            errorLabel.setVisible(true);
        }
        showCompletionMessage(state);
        // StarsShopBar has a TODO to read the stars from BoardState; this is where that happens.
        if (starsBar != null) {
            starsBar.setStars(state.getStars());
        }
    }

    /**
     * Pops up a short message after the user completes a task: "+1 star earned"
     * when that finished the task for everyone, otherwise how many have finished.
     * Each completion is shown once, then fades away after a few seconds.
     *
     * @param state the board state with the last completion
     */
    private void showCompletionMessage(BoardState state) {
        final String taskId = state.getLastCompletedTaskId();
        if (taskId == null) {
            return;
        }
        final String key = taskId + ":" + state.getLastTaskCompletedCount();
        if (key.equals(shownCompletion)) {
            return;
        }
        shownCompletion = key;
        if (state.isLastTaskFullyComplete()) {
            completionMessage.setText(STAR_EARNED_TEXT);
            completionMessage.setIcon(new GoldStarIcon());
        } else {
            completionMessage.setIcon(null);
            completionMessage.setText("Your part's done · " + state.getLastTaskCompletedCount()
                    + " of " + state.getLastTaskAssignedCount() + " finished");
        }
        fadeCompletionMessage.stop();
        completionMessage.setOpacity(1f);
        completionMessage.setVisible(true);
        popupRow.revalidate();
        popupRow.repaint();
        startFading.restart();
    }

    /**
     * Holds the pop-up and centres it over the filter buttons in the row below.
     * It keeps the pop-up's height even while hidden, so nothing moves when it shows.
     */
    private final class PopupRow extends JPanel {
        PopupRow() {
            super(null);
            setOpaque(false);
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(0, completionMessage.getPreferredSize().height);
        }

        @Override
        public void doLayout() {
            final Dimension size = completionMessage.getPreferredSize();
            int centreX = getWidth() / 2;
            final JPanel buttons = filterPanel.getStatusTrack();
            if (buttons.getWidth() > 0 && SwingUtilities.getAncestorOfClass(BoardView.class, buttons) != null) {
                final Point filterCentre = SwingUtilities.convertPoint(buttons, buttons.getWidth() / 2, 0, this);
                centreX = filterCentre.x;
            }
            final int x = Math.max(0, Math.min(centreX - size.width / 2, getWidth() - size.width));
            completionMessage.setBounds(x, (getHeight() - size.height) / 2, size.width, size.height);
        }
    }

    /** Makes the pop-up a little more see-through, and hides it once it's gone. */
    private void fadeStep() {
        final float opacity = completionMessage.getOpacity() - CompletionMessage.FADE_STEP;
        if (opacity <= 0f) {
            fadeCompletionMessage.stop();
            completionMessage.setVisible(false);
        } else {
            completionMessage.setOpacity(opacity);
        }
    }

    JLabel getCompletionMessage() {
        return completionMessage;
    }

    /**
     * A five-pointed gold star, shown after the pop-up's text.
     */
    private static final class GoldStarIcon implements Icon {
        private static final int SIZE = 22;
        private static final int POINTS = 5;
        private static final double INNER_RATIO = 0.45;

        @Override
        public void paintIcon(Component component, Graphics graphics, int x, int y) {
            final Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            final Path2D star = new Path2D.Double();
            final double centreX = x + SIZE / 2.0;
            final double centreY = y + SIZE / 2.0 + 1;
            final double outer = SIZE / 2.0;
            for (int i = 0; i < POINTS * 2; i++) {
                final double radius = i % 2 == 0 ? outer : outer * INNER_RATIO;
                final double angle = -Math.PI / 2 + i * Math.PI / POINTS;
                final double pointX = centreX + radius * Math.cos(angle);
                final double pointY = centreY + radius * Math.sin(angle);
                if (i == 0) {
                    star.moveTo(pointX, pointY);
                } else {
                    star.lineTo(pointX, pointY);
                }
            }
            star.closePath();
            g.setColor(Theme.STAR);
            g.fill(star);
            g.setColor(Theme.STATUS_PROGRESS_INK);
            g.draw(star);
            g.dispose();
        }

        @Override
        public int getIconWidth() {
            return SIZE;
        }

        @Override
        public int getIconHeight() {
            return SIZE;
        }
    }

    /**
     * A rounded butter-coloured pop-up that can fade out, used for the completion message.
     */
    private static final class CompletionMessage extends JLabel {
        /** How much more see-through the pop-up gets on each fade step. */
        static final float FADE_STEP = 0.08f;
        private static final int ARC = 22;
        private static final int VERTICAL_PADDING = 10;
        private static final int HORIZONTAL_PADDING = 20;
        private static final float TEXT_SIZE = 16f;
        private static final int ICON_GAP = 8;
        private float opacity = 1f;

        CompletionMessage() {
            setFont(Theme.getBodyFont(Font.BOLD, TEXT_SIZE));
            // The star sits after the text.
            setHorizontalTextPosition(LEFT);
            setIconTextGap(ICON_GAP);
            setForeground(Theme.TEXT);
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(
                    VERTICAL_PADDING, HORIZONTAL_PADDING, VERTICAL_PADDING, HORIZONTAL_PADDING));
        }

        float getOpacity() {
            return opacity;
        }

        void setOpacity(float opacity) {
            this.opacity = opacity;
            repaint();
        }

        @Override
        public void paint(Graphics graphics) {
            final Graphics2D g = (Graphics2D) graphics.create();
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, opacity));
            super.paint(g);
            g.dispose();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            final Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(Theme.BUTTER);
            g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, ARC, ARC);
            g.setColor(Theme.STAR);
            g.setStroke(new BasicStroke(2f));
            g.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, ARC, ARC);
            g.dispose();
            super.paintComponent(graphics);
        }
    }
}
