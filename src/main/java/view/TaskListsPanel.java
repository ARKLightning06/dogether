package view;

import entity.Permission;
import entity.TaskStatus;
import interface_adapter.board.BoardState;
import interface_adapter.board.BoardViewModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;
import javax.swing.Scrollable;
import javax.swing.plaf.basic.BasicScrollBarUI;

/**
 * The whiteboard in the middle of the board screen. It groups the board's tasks
 * into their lists (for example "Shared" or "andrew's list") and draws each list
 * as a pastel card with one row per task.
 *
 * <p>Everything it shows comes from BoardState, so any presenter that updates the
 * task fields and fires BoardViewModel makes the whiteboard redraw.
 */
public class TaskListsPanel extends JPanel implements PropertyChangeListener {
    /** The list a task goes in when no presenter has said which list it belongs to. */
    static final String DEFAULT_LIST = "Shared";
    /** Shown when the board has no tasks at all. */
    static final String NO_TASKS_TEXT = "No tasks yet. Add one to get started!";
    /** Shown when the board has tasks but none match the filter. */
    static final String NO_MATCHES_TEXT = "No tasks match this filter.";
    /** Text of the button on a task you haven't finished yet. */
    static final String COMPLETE_TEXT = "Complete";
    /** Text of the button on a task you finished. Clicking it again marks it not done. */
    static final String COMPLETED_TEXT = "Completed";
    /** Why Completed can't be clicked on a finished task whose star was spent. */
    static final String STAR_SPENT_TEXT = "This task's star was spent on a sticker, so it can't be reopened";
    /** Text of the button that moves a task into another list. */
    static final String MOVE_TEXT = "Move";

    private static final int CARD_WIDTH = 270;
    private static final int GAP = 20;
    private static final int ARC = 18;
    private static final int SCROLLBAR_WIDTH = 8;
    private static final int SCROLL_INCREMENT = 18;
    private static final int DOT_DIAMETER = 3;
    private static final int TITLE_WIDTH = 190;
    private static final int DETAILS_WIDTH = 210;
    private static final int CARD_TOP_PADDING = 16;
    private static final int CARD_SIDE_PADDING = 14;
    private static final int ROW_PADDING = 12;
    private static final int ROW_BOTTOM_GAP = 10;
    private static final int BUTTON_PADDING = 7;
    /** Smaller than the top and bottom, so "Completed" and its tick fit on the button. */
    private static final int BUTTON_SIDE_PADDING = 4;
    /** How much more of the row the Complete button gets than Edit or Move. */
    private static final double COMPLETE_WEIGHT = 2;
    private static final int VERTICAL_GAP = 8;
    private static final int INFO_GAP = 5;
    private static final int ICON_SIZE = 17;
    private static final int TICK_SIZE = 12;
    private static final float BODY_SIZE = 14f;
    private static final float SMALL_SIZE = 12f;
    private static final float STATUS_SIZE = 11f;
    private static final Color DONE_COLOR = new Color(0x38734E);
    private static final Color IN_PROGRESS_COLOR = new Color(0x92651F);
    /** A lighter green than DONE_COLOR, for "you've finished your part". */
    private static final Color MY_PART_DONE_COLOR = new Color(0x6BB892);
    /** Added after the status when the user has done their part of a shared task. */
    static final String MY_PART_DONE_SUFFIX = " · your part done";
    private static final DateTimeFormatter DEADLINE_FORMAT =
            DateTimeFormatter.ofPattern("MMM d", Locale.ENGLISH);

    private final BoardViewModel viewModel;
    private final JPanel cards = new CardsPanel();
    private final JLabel emptyLabel = new JLabel(NO_TASKS_TEXT);
    private Consumer<String> taskClickListener = taskId -> { };
    private Consumer<String> taskCompleteListener;
    private Consumer<String> taskUndoListener;
    private BiConsumer<String, String> listRenameListener;
    private BiConsumer<String, String> taskMoveListener;
    private MoveMenu lastMoveMenu;
    private Set<String> completedByUser = Collections.emptySet();
    private String currentUsername;

    /**
     * Creates the whiteboard.
     *
     * @param viewModel the shared board view model to listen to
     */
    public TaskListsPanel(BoardViewModel viewModel) {
        this.viewModel = viewModel;
        viewModel.addPropertyChangeListener(this);

        setLayout(new BorderLayout());
        setOpaque(true);
        setBackground(Theme.WHITEBOARD);
        cards.setOpaque(false);
        emptyLabel.setFont(Theme.getBodyFont(Font.PLAIN, BODY_SIZE));
        emptyLabel.setForeground(Theme.MUTED);
        emptyLabel.setBorder(BorderFactory.createEmptyBorder(GAP, GAP, GAP, GAP));
        final JScrollPane scroll = new JScrollPane(cards);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(SCROLL_INCREMENT);
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(SCROLLBAR_WIDTH, 0));
        scroll.getVerticalScrollBar().setUI(new SlimScrollBarUI());
        add(scroll, BorderLayout.CENTER);
        redraw();
    }

    /**
     * Connects the independent completion action.
     *
     * @param listener the completion callback receiving the task ID
     */
    public void setTaskCompleteListener(Consumer<String> listener) {
        taskCompleteListener = listener;
        redraw();
    }

    /**
     * Connects the undo action, so clicking Completed on a task you finished marks it not done.
     *
     * @param listener the undo callback receiving the task ID
     */
    public void setTaskUndoListener(Consumer<String> listener) {
        taskUndoListener = listener;
        redraw();
    }

    /**
     * Connects renaming a list, so clicking a list's title asks for a new name.
     *
     * @param listener told the list's old name and its new name
     */
    public void setListRenameListener(BiConsumer<String, String> listener) {
        listRenameListener = listener;
        redraw();
    }

    /**
     * Connects moving a task, so each task gets a Move button.
     *
     * @param listener told the task's id and the name of the list to move it into
     */
    public void setTaskMoveListener(BiConsumer<String, String> listener) {
        taskMoveListener = listener;
        redraw();
    }

    /**
     * Returns the menu the last Move button opened, so tests can pick from it.
     *
     * @return the last Move menu, or null if none was opened
     */
    public MoveMenu getLastMoveMenu() {
        return lastMoveMenu;
    }

    /**
     * Updates the personal completion markers from the loaded board.
     *
     * @param username the logged-in user's username
     * @param completedIds the set of task IDs completed by this user
     */
    public void setPersonalCompletion(String username, Set<String> completedIds) {
        currentUsername = username;
        completedByUser = new HashSet<>(completedIds);
        redraw();
    }

    /**
     * Sets what happens when a task is clicked. Nothing happens by default.
     *
     * @param listener told the id of the clicked task
     */
    public void setTaskClickListener(Consumer<String> listener) {
        this.taskClickListener = listener;
        redraw();
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        redraw();
    }

    /**
     * Groups the board's tasks by list, keeping the order each list first appears in.
     * The lists in BoardState run parallel to taskIds; if a presenter filled taskIds but
     * not the others (for example AddTask), the task still shows, in the default list.
     * Once a filter has run, only the tasks in visibleTaskIds are kept, so a list
     * with no matching tasks is left out.
     *
     * @param state the board state to read
     * @return list name to the indexes of its tasks in taskIds
     */
    static Map<String, List<Integer>> groupByList(BoardState state) {
        final Map<String, List<Integer>> lists = new LinkedHashMap<>();
        final List<String> listNames = listNameOfEachTask(state);
        final Set<String> visible = new HashSet<>(state.getVisibleTaskIds());
        for (int i = 0; i < listNames.size(); i++) {
            if (!state.isFiltered() || visible.contains(state.getTaskIds().get(i))) {
                lists.computeIfAbsent(listNames.get(i), key -> new ArrayList<>()).add(i);
            }
        }
        return lists;
    }

    /**
     * Picks a colour for each list from its place in alphabetical order, so lists
     * next to each other get different colours, and a list keeps its colour when
     * tasks are added, moved or filtered. Colours only shift when a list is created.
     *
     * @param state the board state; every list counts, even ones the filter hides
     * @return list name to its pastel
     */
    static Map<String, Color> coloursByList(BoardState state) {
        final List<String> names = new ArrayList<>(new TreeSet<>(listNameOfEachTask(state)));
        final Map<String, Color> colours = new HashMap<>();
        for (int i = 0; i < names.size(); i++) {
            colours.put(names.get(i), Theme.getPastel(i));
        }
        return colours;
    }

    private static List<String> listNameOfEachTask(BoardState state) {
        final List<String> listNames = state.getTaskListNames();
        final List<String> result = new ArrayList<>();
        for (int i = 0; i < state.getTaskIds().size(); i++) {
            String listName = DEFAULT_LIST;
            if (i < listNames.size() && listNames.get(i) != null && !listNames.get(i).isBlank()) {
                listName = listNames.get(i);
            }
            result.add(listName);
        }
        return result;
    }

    /**
     * Returns the panel containing the rendered list cards.
     *
     * @return the cards container panel
     */
    JPanel getCards() {
        return cards;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setColor(Theme.DOTS);
        for (int x = Theme.DOT_SPACING / 2; x < getWidth(); x += Theme.DOT_SPACING) {
            for (int y = Theme.DOT_SPACING / 2; y < getHeight(); y += Theme.DOT_SPACING) {
                g.fillOval(x - 1, y - 1, DOT_DIAMETER, DOT_DIAMETER);
            }
        }
    }

    private void redraw() {
        final BoardState state = viewModel.getState();
        cards.removeAll();
        final Map<String, List<Integer>> lists = groupByList(state);
        if (lists.isEmpty()) {
            if (state.isFiltered() && !state.getTaskIds().isEmpty()) {
                emptyLabel.setText(NO_MATCHES_TEXT);
            } else {
                emptyLabel.setText(NO_TASKS_TEXT);
            }
            cards.add(emptyLabel);
        }
        final Map<String, Color> colours = coloursByList(state);
        for (Map.Entry<String, List<Integer>> list : lists.entrySet()) {
            cards.add(buildCard(list.getKey(), list.getValue(), state, colours.get(list.getKey())));
        }
        cards.revalidate();
        repaint();
    }

    private JPanel buildCard(String listName, List<Integer> taskIndexes,
                             BoardState state, Color pastel) {
        final JPanel card = new RoundedCard(pastel);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(
                CARD_TOP_PADDING, CARD_SIDE_PADDING, CARD_SIDE_PADDING, CARD_SIDE_PADDING));
        // Members who can edit rename a list by clicking its title and typing.
        // A person's own list keeps their name, so only shared lists can be renamed.
        final boolean canRename = listRenameListener != null && userCanEdit(state)
                && !personalListNames(state).contains(listName);
        card.add(new ListTitle(listName, taskIndexes.size(),
                canRename ? newName -> listRenameListener.accept(listName, newName) : null));
        for (int index : taskIndexes) {
            card.add(buildRow(index, state));
        }
        card.setPreferredSize(new Dimension(CARD_WIDTH, card.getPreferredSize().height));
        return card;
    }

    private JPanel buildRow(int index, BoardState state) {
        final TaskStatus status = valueAt(state.getTaskStatuses(), index, TaskStatus.TO_DO);
        final LocalDate deadline = valueAt(state.getTaskDeadlines(), index, null);
        final List<String> assignees = valueAt(
                state.getTaskAssignees(), index, Collections.emptyList());
        final String taskId = state.getTaskIds().get(index);

        final JPanel row = new JPanel(new BorderLayout(0, VERTICAL_GAP));
        row.setOpaque(false);
        row.setAlignmentX(LEFT_ALIGNMENT);
        row.setBorder(BorderFactory.createEmptyBorder(0, 0, ROW_BOTTOM_GAP, 0));

        final JPanel body = new RoundedCard(Color.WHITE);
        body.setLayout(new BorderLayout(0, VERTICAL_GAP));
        body.setBorder(BorderFactory.createEmptyBorder(
                ROW_PADDING, ROW_PADDING, ROW_PADDING, ROW_PADDING));

        // On a shared task, finishing your part doesn't make the task Done until
        // everyone has, so the row shows a lighter tick to say your part is done.
        final boolean myPartDone = status != TaskStatus.DONE && completedByUser.contains(taskId);
        final JLabel nameLabel = buildNameLabel(state, index, status);
        final JLabel icon = buildStatusIcon(status, myPartDone);
        final JPanel heading = new JPanel(new BorderLayout(VERTICAL_GAP, 0));
        heading.setOpaque(false);
        heading.add(icon, BorderLayout.WEST);
        heading.add(nameLabel, BorderLayout.CENTER);
        body.add(heading, BorderLayout.NORTH);

        final JLabel statusLabel = buildStatusLabel(status, myPartDone);
        final JPanel info = buildInfoPanel(statusLabel, deadline, assignees);
        body.add(info, BorderLayout.CENTER);

        // The board can redraw before the user is known, and Map.of can't look up null.
        final boolean canEdit = taskCompleteListener == null || userCanEdit(state);
        attachRowClick(canEdit, taskId,
                new Component[] {row, body, heading, nameLabel, icon, info, statusLabel});

        if (taskCompleteListener != null) {
            body.add(buildActionButtons(taskId, canEdit, assignees), BorderLayout.SOUTH);
        }
        row.add(body, BorderLayout.CENTER);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
        return row;
    }

    private JLabel buildNameLabel(BoardState state, int index, TaskStatus status) {
        final String name = escape(valueAt(state.getTaskNames(), index, "Untitled task"));
        final String title = status == TaskStatus.DONE ? "<s>" + name + "</s>" : name;
        final JLabel nameLabel = new JLabel(
                "<html><div style='width:" + TITLE_WIDTH + "px'>" + title + "</div></html>");
        nameLabel.setFont(Theme.getBodyFont(Font.BOLD, BODY_SIZE));
        nameLabel.setForeground(status == TaskStatus.DONE ? Theme.MUTED : Theme.TEXT);
        return nameLabel;
    }

    private JLabel buildStatusIcon(TaskStatus status, boolean myPartDone) {
        return new JLabel(marker(status, myPartDone));
    }

    private JLabel buildStatusLabel(TaskStatus status, boolean myPartDone) {
        String text = FilterTasksPanel.readable(status);
        if (myPartDone) {
            text = text + MY_PART_DONE_SUFFIX;
        }
        final JLabel statusLabel = new JLabel(text);
        final Color statusColor;
        if (status == TaskStatus.DONE) {
            statusColor = DONE_COLOR;
        } else if (status == TaskStatus.IN_PROGRESS) {
            statusColor = IN_PROGRESS_COLOR;
        } else {
            statusColor = Theme.MUTED;
        }
        statusLabel.setForeground(statusColor);
        statusLabel.setFont(Theme.getBodyFont(Font.BOLD, STATUS_SIZE));
        return statusLabel;
    }

    private JPanel buildInfoPanel(JLabel statusLabel, LocalDate deadline, List<String> assignees) {
        final JPanel info = new JPanel(new BorderLayout(0, INFO_GAP));
        info.setOpaque(false);
        info.add(statusLabel, BorderLayout.NORTH);
        final String details = details(deadline, assignees);
        if (!details.isEmpty()) {
            final JLabel detailsLabel = new JLabel("<html><div style='width:" + DETAILS_WIDTH + "px'>"
                    + escape(details) + "</div></html>");
            detailsLabel.setFont(Theme.getBodyFont(Font.PLAIN, SMALL_SIZE));
            detailsLabel.setForeground(Theme.MUTED);
            info.add(detailsLabel, BorderLayout.CENTER);
        }
        return info;
    }

    private void attachRowClick(boolean canEdit, String taskId, Component[] targets) {
        final MouseAdapter click = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                if (canEdit && event.getButton() != MouseEvent.BUTTON3) {
                    taskClickListener.accept(taskId);
                }
            }
        };
        for (Component component : targets) {
            component.addMouseListener(click);
            if (canEdit) {
                component.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }
        }
    }

    /**
     * Whether the logged-in user can edit this board. The board can redraw before
     * the user is known, and Map.of can't look up null.
     */
    private boolean userCanEdit(BoardState state) {
        return currentUsername != null && state.getMembers().get(currentUsername) == Permission.EDIT;
    }

    /** Opens the Move menu under the button, listing the board's lists. */
    private void openMoveMenu(JButton button, String taskId, String currentList) {
        lastMoveMenu = new MoveMenu(currentList, sharedListNames(), listName -> {
            if (!listName.equals(currentList)) {
                taskMoveListener.accept(taskId, listName);
            }
        });
        if (button.isShowing()) {
            lastMoveMenu.show(button, 0, button.getHeight());
        }
    }

    /** The board's shared lists, which are the only lists a shared task can move to. */
    private List<String> sharedListNames() {
        final BoardState state = viewModel.getState();
        final Set<String> names = new TreeSet<>(listNameOfEachTask(state));
        names.removeAll(personalListNames(state));
        return new ArrayList<>(names);
    }

    /**
     * The lists that can't be renamed or moved into: each person's own list and Unassigned,
     * worked out from the tasks with fewer than two assignees.
     */
    private static Set<String> personalListNames(BoardState state) {
        final List<String> listNames = listNameOfEachTask(state);
        final Set<String> personal = new HashSet<>();
        for (int i = 0; i < listNames.size(); i++) {
            if (valueAt(state.getTaskAssignees(), i, Collections.<String>emptyList()).size() < 2) {
                personal.add(listNames.get(i));
            }
        }
        return personal;
    }

    private JPanel buildActionButtons(String taskId, boolean canEdit, List<String> assignees) {
        // Complete gets more room than Edit and Move, so its longer label fits.
        final JPanel actions = new JPanel(new GridBagLayout());
        actions.setOpaque(false);
        final JButton edit = actionButton("Edit", Color.WHITE);
        edit.setEnabled(canEdit);
        edit.addActionListener(event -> taskClickListener.accept(taskId));
        final boolean completed = completedByUser.contains(taskId);
        final boolean assigned = currentUsername != null && assignees.contains(currentUsername);
        final JButton complete;
        if (completed && taskUndoListener != null) {
            // You already finished this task: the button stays green and clicking it again
            // marks it not done.
            complete = actionButton(COMPLETED_TEXT, Theme.MINT);
            complete.setIcon(StatusIcon.tick(TICK_SIZE, DONE_COLOR));
            complete.setIconTextGap(INFO_GAP);
            // Reopening a finished task takes its star back, so it can't happen once every
            // star on the board has been spent on stickers.
            final BoardState state = viewModel.getState();
            final int index = state.getTaskIds().indexOf(taskId);
            final boolean finished = index >= 0
                    && valueAt(state.getTaskStatuses(), index, TaskStatus.TO_DO) == TaskStatus.DONE;
            final boolean starSpent = finished && state.getStars() <= 0;
            complete.setToolTipText(starSpent ? STAR_SPENT_TEXT : "Click again to mark it not done");
            complete.setEnabled(assigned && !starSpent);
            complete.addActionListener(event -> taskUndoListener.accept(taskId));
        } else {
            complete = actionButton(completed ? COMPLETED_TEXT : COMPLETE_TEXT, Theme.MINT);
            complete.setEnabled(!completed && assigned);
            complete.addActionListener(event -> taskCompleteListener.accept(taskId));
        }
        addAction(actions, edit, 1);
        if (taskMoveListener != null) {
            final JButton move = actionButton(MOVE_TEXT, Color.WHITE);
            // A task with one person stays in their own list and a task with nobody stays in
            // Unassigned, so only tasks with two or more people can move.
            final boolean shared = assignees.size() >= 2;
            if (shared) {
                move.setToolTipText("Move this task to another shared list");
            } else if (assignees.isEmpty()) {
                move.setToolTipText("Assign people to this task before moving it");
            } else {
                move.setToolTipText("Only shared tasks can move between lists");
            }
            move.setEnabled(canEdit && shared);
            final String currentList = listNameOfEachTask(viewModel.getState())
                    .get(viewModel.getState().getTaskIds().indexOf(taskId));
            move.addActionListener(event -> openMoveMenu(move, taskId, currentList));
            addAction(actions, move, 1);
        }
        addAction(actions, complete, COMPLETE_WEIGHT);
        return actions;
    }

    /**
     * Adds a button to the row of actions. Each button's share of the width
     * follows its weight, not the length of its label.
     */
    private static void addAction(JPanel actions, JButton button, double weight) {
        button.setPreferredSize(new Dimension(0, button.getPreferredSize().height));
        button.setMinimumSize(new Dimension(0, button.getPreferredSize().height));
        final GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = actions.getComponentCount();
        constraints.weightx = weight;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        if (constraints.gridx > 0) {
            constraints.insets = new Insets(0, VERTICAL_GAP, 0, 0);
        }
        actions.add(button, constraints);
    }

    private static JButton actionButton(String text, Color background) {
        final JButton button = new JButton(text);
        button.setFont(Theme.getBodyFont(Font.BOLD, SMALL_SIZE));
        button.setForeground(Theme.TEXT);
        button.setBackground(background);
        button.setOpaque(true);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.FRAME, 1, true),
                BorderFactory.createEmptyBorder(
                        BUTTON_PADDING, BUTTON_SIDE_PADDING, BUTTON_PADDING, BUTTON_SIDE_PADDING)));
        return button;
    }

    /**
     * Scrollable container wrapping the list cards into rows.
     */
    private static final class CardsPanel extends JPanel implements Scrollable {
        CardsPanel() {
            super(new CardColumnLayout(GAP));
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle r, int orientation, int direction) {
            return SCROLL_INCREMENT;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle r, int orientation, int direction) {
            return Math.max(SCROLL_INCREMENT, r.height - SCROLL_INCREMENT);
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }

    /**
     * The drawn icon shown before a task: an empty ring, a half filled ring or a tick in
     * a circle. A task you've done your part of shows a lighter tick.
     *
     * @param status the task's status
     * @param myPartDone whether the user has finished their part of the task
     * @return the icon to show before the task name
     */
    static StatusIcon marker(TaskStatus status, boolean myPartDone) {
        final StatusIcon icon;
        if (myPartDone) {
            icon = StatusIcon.forStatus(TaskStatus.DONE, ICON_SIZE, MY_PART_DONE_COLOR);
        } else if (status == TaskStatus.DONE) {
            icon = StatusIcon.forStatus(status, ICON_SIZE, DONE_COLOR);
        } else if (status == TaskStatus.IN_PROGRESS) {
            icon = StatusIcon.forStatus(status, ICON_SIZE, IN_PROGRESS_COLOR);
        } else {
            icon = StatusIcon.forStatus(status, ICON_SIZE, Theme.MUTED);
        }
        return icon;
    }

    /**
     * Builds the small grey line under a task, like "Dec 3 · mavi, andrew".
     *
     * @param deadline the task's deadline, or null
     * @param assignees the usernames assigned to the task
     * @return the details text, or an empty string if there is nothing to show
     */
    static String details(LocalDate deadline, List<String> assignees) {
        final List<String> parts = new ArrayList<>();
        if (deadline != null) {
            parts.add(DEADLINE_FORMAT.format(deadline));
        }
        if (!assignees.isEmpty()) {
            parts.add(String.join(", ", assignees));
        }
        return String.join("  ·  ", parts);
    }

    private static <T> T valueAt(List<T> values, int index, T fallback) {
        if (index < values.size() && values.get(index) != null) {
            return values.get(index);
        }
        return fallback;
    }

    private static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    /**
     * Lays the cards out in columns. Each card goes under the column that is
     * currently shortest, so a long list doesn't leave an empty gap beside it.
     */
    static final class CardColumnLayout implements LayoutManager {
        private final int gap;

        CardColumnLayout(int gap) {
            this.gap = gap;
        }

        @Override
        public void addLayoutComponent(String name, Component comp) {
            // Nothing to remember: every card is laid out the same way.
        }

        @Override
        public void removeLayoutComponent(Component comp) {
            // Nothing to forget.
        }

        @Override
        public Dimension preferredLayoutSize(Container parent) {
            return new Dimension(parent.getWidth(), place(parent, false));
        }

        @Override
        public Dimension minimumLayoutSize(Container parent) {
            return preferredLayoutSize(parent);
        }

        @Override
        public void layoutContainer(Container parent) {
            place(parent, true);
        }

        private int place(Container parent, boolean move) {
            final Insets insets = parent.getInsets();
            final int available = resolveWidth(parent) - insets.left - insets.right - gap;
            final int columnCount = Math.max(1, available / (CARD_WIDTH + gap));
            final int[] columnHeights = new int[columnCount];
            for (Component card : parent.getComponents()) {
                final Dimension size = card.getPreferredSize();
                final int column = shortest(columnHeights);
                if (move) {
                    final int x = insets.left + gap + column * (CARD_WIDTH + gap);
                    final int y = insets.top + gap + columnHeights[column];
                    card.setBounds(x, y, Math.min(size.width, Math.max(1, available)), size.height);
                }
                columnHeights[column] += size.height + gap;
            }
            int tallest = 0;
            for (int height : columnHeights) {
                tallest = Math.max(tallest, height);
            }
            return insets.top + gap + tallest + insets.bottom;
        }

        private static int shortest(int[] columnHeights) {
            int shortest = 0;
            for (int i = 1; i < columnHeights.length; i++) {
                if (columnHeights[i] < columnHeights[shortest]) {
                    shortest = i;
                }
            }
            return shortest;
        }

        private int resolveWidth(Container parent) {
            final int width;
            if (parent.getWidth() > 0) {
                width = parent.getWidth();
            } else if (parent.getParent() == null) {
                width = CARD_WIDTH + 2 * gap;
            } else {
                width = parent.getParent().getWidth();
            }
            return width;
        }
    }

    /**
     * A card with rounded corners filled with one of the Theme pastels.
     */
    private static final class RoundedCard extends JPanel {
        private final Color fill;

        RoundedCard(Color fill) {
            this.fill = fill;
            // The fill is painted by hand below; the background just records it.
            setBackground(fill);
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            final Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, ARC, ARC);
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
}
