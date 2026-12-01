package view;

import interface_adapter.board.BoardState;
import interface_adapter.board.BoardViewModel;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JLayeredPane;
import javax.swing.JPanel;

/**
 * The board view: everything a member sees once they open a board.
 *
 * <pre>
 * +---------------------------------------------------------------+
 * | Board title                                    [★ 3] [Shop]   |
 * | (error message, only when something goes wrong)               |
 * | (Your progress ====---- 1 of 3)                  [+ Add task] |
 * +-------------------------------------------+-------------------+
 * |  whiteboard: task list cards              |  Filter tasks     |
 * |  (stickers float on top)                  |                   |
 * +-------------------------------------------+-------------------+
 * </pre>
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
    private static final int MARGIN = 20;
    private static final int GAP = 14;
    private static final int FILTER_WIDTH = 290;

    private final BoardViewModel viewModel;
    private final StarsShopBar starsBar;
    private final CompletionCountPanel completionPanel;
    private final FilterTasksPanel filterPanel;
    private final TaskListsPanel taskLists;
    private final JLabel titleLabel = new JLabel(DEFAULT_TITLE);
    private final JLabel errorLabel = new JLabel(" ");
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
        add(buildFilterColumn(), BorderLayout.EAST);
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
     * Sets what happens when a task on the whiteboard is clicked, for example
     * completing it once Complete Task (#65) exists.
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
        if (starsBar != null) {
            titleRow.add(starsBar, BorderLayout.EAST);
        }

        // Under the title: an error message from any use case, shown only when there is one.
        errorLabel.setFont(Theme.getBodyFont(Font.PLAIN, 13f));
        errorLabel.setForeground(Theme.ERROR);
        errorLabel.setVisible(false);
        titleRow.add(errorLabel, BorderLayout.SOUTH);

        // Row 2: my progress on the left, the add task button on the right.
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

    private JPanel buildFilterColumn() {
        // The filter sits in its own framed column on the right.
        filterPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.FRAME),
                filterPanel.getBorder()));
        final JPanel column = new JPanel(new BorderLayout());
        column.setOpaque(false);
        column.setPreferredSize(new Dimension(FILTER_WIDTH, 0));
        column.add(filterPanel, BorderLayout.CENTER);
        return column;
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
        // StarsShopBar has a TODO to read the stars from BoardState; this is where that happens.
        if (starsBar != null) {
            starsBar.setStars(state.getStars());
        }
    }
}
