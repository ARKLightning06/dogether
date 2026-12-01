package view;

import entity.TaskStatus;
import interface_adapter.board.BoardState;
import interface_adapter.board.BoardViewModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * The whiteboard in the middle of the board screen. It groups the board's tasks
 * into their lists (for example "Shared" or "andrew's list") and draws each list
 * as a pastel card with one row per task.
 * Everything it shows comes from BoardState, so any presenter that updates the
 * task fields and fires BoardViewModel makes the whiteboard redraw.
 */
public class TaskListsPanel extends JPanel implements PropertyChangeListener {
    /** The list a task goes in when no presenter has said which list it belongs to. */
    static final String DEFAULT_LIST = "Shared";

    private static final int CARD_WIDTH = 220;
    private static final int GAP = 16;
    private static final int ARC = 18;
    private static final DateTimeFormatter DEADLINE_FORMAT =
            DateTimeFormatter.ofPattern("MMM d", Locale.ENGLISH);

    private final BoardViewModel viewModel;
    private final JPanel cards = new JPanel(new CardWrapLayout(GAP));
    private final JLabel emptyLabel = new JLabel("No tasks yet. Add one to get started!");
    private Consumer<String> taskClickListener = taskId -> { };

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
        emptyLabel.setFont(Theme.getBodyFont(Font.PLAIN, 14f));
        emptyLabel.setForeground(Theme.MUTED);
        emptyLabel.setBorder(BorderFactory.createEmptyBorder(GAP, GAP, GAP, GAP));
        add(cards, BorderLayout.CENTER);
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
     *
     * @param state the board state to read
     * @return list name to the indexes of its tasks in taskIds
     */
    static Map<String, List<Integer>> groupByList(BoardState state) {
        final Map<String, List<Integer>> lists = new LinkedHashMap<>();
        final List<String> listNames = state.getTaskListNames();
        for (int i = 0; i < state.getTaskIds().size(); i++) {
            String listName = DEFAULT_LIST;
            if (i < listNames.size() && listNames.get(i) != null && !listNames.get(i).isBlank()) {
                listName = listNames.get(i);
            }
            lists.computeIfAbsent(listName, key -> new ArrayList<>()).add(i);
        }
        return lists;
    }

    /**
     * Sets what happens when a task is clicked. Nothing happens by default.
     * Meant for Complete Task (#65): the app can pass a listener that calls its controller.
     *
     * @param listener told the id of the clicked task
     */
    public void setTaskClickListener(Consumer<String> listener) {
        this.taskClickListener = listener;
        redraw();
    }

    JPanel getCards() {
        return cards;
    }

    @Override
    protected void paintComponent(Graphics g) {
        // The dotted whiteboard background from the design.
        super.paintComponent(g);
        g.setColor(Theme.DOTS);
        for (int x = Theme.DOT_SPACING / 2; x < getWidth(); x += Theme.DOT_SPACING) {
            for (int y = Theme.DOT_SPACING / 2; y < getHeight(); y += Theme.DOT_SPACING) {
                g.fillOval(x - 1, y - 1, 3, 3);
            }
        }
    }

    private void redraw() {
        final BoardState state = viewModel.getState();
        cards.removeAll();
        final Map<String, List<Integer>> lists = groupByList(state);
        if (lists.isEmpty()) {
            cards.add(emptyLabel);
        }
        int colourIndex = 0;
        for (Map.Entry<String, List<Integer>> list : lists.entrySet()) {
            cards.add(buildCard(list.getKey(), list.getValue(), state, Theme.getPastel(colourIndex)));
            colourIndex++;
        }
        cards.revalidate();
        repaint();
    }

    private JPanel buildCard(String listName, List<Integer> taskIndexes, BoardState state, Color pastel) {
        final JPanel card = new RoundedCard(pastel);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        final JLabel header = new JLabel(listName + "  ·  " + taskIndexes.size());
        header.setFont(Theme.getTitleFont(20f));
        header.setForeground(Theme.TEXT);
        card.add(header);

        for (int index : taskIndexes) {
            card.add(buildRow(index, state));
        }

        final Dimension size = card.getPreferredSize();
        card.setPreferredSize(new Dimension(CARD_WIDTH, size.height));
        return card;
    }

    private JPanel buildRow(int index, BoardState state) {
        final TaskStatus status = valueAt(state.getTaskStatuses(), index, TaskStatus.TO_DO);
        final LocalDate deadline = valueAt(state.getTaskDeadlines(), index, null);
        final List<String> assignees = valueAt(state.getTaskAssignees(), index, Collections.emptyList());

        final JPanel row = new JPanel();
        row.setOpaque(false);
        row.setLayout(new BoxLayout(row, BoxLayout.Y_AXIS));
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.LINE),
                BorderFactory.createEmptyBorder(8, 0, 6, 0)));

        // Clicking a row passes the task's id on, for Complete Task to use once it exists.
        final String taskId = state.getTaskIds().get(index);
        row.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        row.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                taskClickListener.accept(taskId);
            }
        });

        // Done tasks are crossed out and greyed, so finished work stays visible.
        final String name = escape(state.getTaskNames().get(index));
        final JLabel nameLabel = new JLabel();
        nameLabel.setFont(Theme.getBodyFont(Font.PLAIN, 14f));
        if (status == TaskStatus.DONE) {
            nameLabel.setText("<html>" + marker(status) + "  <s>" + name + "</s></html>");
            nameLabel.setForeground(Theme.MUTED);
        } else {
            nameLabel.setText("<html>" + marker(status) + "  " + name + "</html>");
            nameLabel.setForeground(Theme.TEXT);
        }
        row.add(nameLabel);

        final String details = details(deadline, assignees);
        if (!details.isEmpty()) {
            final JLabel detailsLabel = new JLabel(details);
            detailsLabel.setFont(Theme.getBodyFont(Font.PLAIN, 11f));
            detailsLabel.setForeground(Theme.MUTED);
            detailsLabel.setBorder(BorderFactory.createEmptyBorder(2, 18, 0, 0));
            row.add(detailsLabel);
        }
        return row;
    }

    /**
     * A small symbol for each status: an empty circle, a half circle or a tick.
     *
     * @param status the task's status
     * @return the symbol to show before the task name
     */
    static String marker(TaskStatus status) {
        if (status == TaskStatus.DONE) {
            return "✓";
        }
        if (status == TaskStatus.IN_PROGRESS) {
            return "◐";
        }
        return "○";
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
     * Lays the cards out left to right, starting a new row when the next card
     * doesn't fit, with every card in a row lined up at the top.
     * (FlowLayout would centre the cards vertically and cut off the extra rows.)
     */
    static final class CardWrapLayout implements LayoutManager {
        private final int gap;

        CardWrapLayout(int gap) {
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

        /**
         * Works out where each card goes, and moves the cards there if asked.
         *
         * @param parent the panel holding the cards
         * @param move whether to actually move the cards
         * @return the total height the cards need
         */
        private int place(Container parent, boolean move) {
            final Insets insets = parent.getInsets();
            final int right = Math.max(parent.getWidth() - insets.right, 1);
            int x = insets.left + gap;
            int y = insets.top + gap;
            int rowHeight = 0;
            for (Component card : parent.getComponents()) {
                final Dimension size = card.getPreferredSize();
                if (x > insets.left + gap && x + size.width > right) {
                    x = insets.left + gap;
                    y += rowHeight + gap;
                    rowHeight = 0;
                }
                if (move) {
                    card.setBounds(x, y, size.width, size.height);
                }
                x += size.width + gap;
                rowHeight = Math.max(rowHeight, size.height);
            }
            return y + rowHeight + gap + insets.bottom;
        }
    }

    /**
     * A card with rounded corners filled with one of the Theme pastels.
     */
    private static final class RoundedCard extends JPanel {
        private final Color fill;

        RoundedCard(Color fill) {
            this.fill = fill;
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
}
