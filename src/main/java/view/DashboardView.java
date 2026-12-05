package view;

import interface_adapter.dashboard.DashboardState;
import interface_adapter.dashboard.DashboardViewModel;
import interface_adapter.load_dashboard.LoadDashboardController;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;

/**
 * The home dashboard, drawn as a board gallery: one mini whiteboard card per board the user owns or
 * is a member of, plus a New board card. Shows a message when there are no boards, and an error with
 * a Try again button when loading fails.
 */
public class DashboardView extends JPanel implements PropertyChangeListener {
    private static final int COLUMNS = 3;
    private static final int GAP = 24;

    private final DashboardViewModel dashboardViewModel;
    private final LoadDashboardController loadDashboardController;
    private Runnable onCreate = () -> { };
    private Consumer<String> onOpen = id -> { };

    private final JPanel cardsPanel = new JPanel(new GridLayout(0, COLUMNS, GAP, GAP));
    private final JLabel emptyLabel = new JLabel("No boards yet. Create one to get started!");
    private final JLabel errorLabel = new JLabel();
    private final JButton tryAgainButton = new JButton("Try again");
    private final JButton createBoardButton = new JButton("+ New board");

    /**
     * Creates the dashboard screen.
     *
     * @param dashboardViewModel the view model this screen listens to
     * @param loadDashboardController reloads the user's boards
     */
    public DashboardView(DashboardViewModel dashboardViewModel,
                         LoadDashboardController loadDashboardController) {
        this.dashboardViewModel = dashboardViewModel;
        this.loadDashboardController = loadDashboardController;
        dashboardViewModel.addPropertyChangeListener(this);

        setLayout(new BorderLayout(0, 16));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));
        add(buildTopBar(), BorderLayout.NORTH);

        cardsPanel.setOpaque(false);
        final JPanel cardsHolder = new JPanel(new BorderLayout());
        cardsHolder.setOpaque(false);
        cardsHolder.add(cardsPanel, BorderLayout.NORTH);
        final JScrollPane scroll = new JScrollPane(cardsHolder);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);

        tryAgainButton.addActionListener(event ->
                loadDashboardController.execute(dashboardViewModel.getState().getUsername()));
        createBoardButton.addActionListener(event -> onCreate.run());

        propertyChange(null);
    }

    /** The title on the left, and the message, error, Try again and New board on the right. */
    private JPanel buildTopBar() {
        final JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        final JLabel title = new JLabel("Your board gallery");
        title.setFont(Theme.getTitleFont(40f));
        title.setForeground(Theme.TEXT);
        topBar.add(title, BorderLayout.WEST);

        emptyLabel.setFont(Theme.getBodyFont(Font.PLAIN, 14f));
        emptyLabel.setForeground(Theme.MUTED);
        errorLabel.setFont(Theme.getBodyFont(Font.PLAIN, 14f));
        errorLabel.setForeground(Theme.ERROR);
        styleButton(createBoardButton, Theme.TEXT, Color.WHITE);
        styleButton(tryAgainButton, Color.WHITE, Theme.ERROR);

        final JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        actions.setOpaque(false);
        actions.add(emptyLabel);
        actions.add(errorLabel);
        actions.add(tryAgainButton);
        actions.add(createBoardButton);
        topBar.add(actions, BorderLayout.EAST);
        return topBar;
    }

    private static void styleButton(JButton button, Color background, Color text) {
        button.setFont(Theme.getBodyFont(Font.BOLD, 14f));
        button.setBackground(background);
        button.setForeground(text);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    /**
     * Returns this screen's name, so the ViewManager can find it.
     *
     * @return the view name
     */
    public String getViewName() {
        return DashboardViewModel.VIEW_NAME;
    }

    /**
     * Sets what happens when the user creates or opens a board.
     *
     * @param create runs when New board is clicked
     * @param open told the id of the board that was clicked
     */
    public void setNavigation(Runnable create, Consumer<String> open) {
        onCreate = create;
        onOpen = open;
    }

    /**
     * Redraws the screen from the latest DashboardState: one card per board, then the New board card.
     *
     * @param evt the change event
     */
    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        final DashboardState state = dashboardViewModel.getState();
        final List<String> ids = state.getBoardIds();

        cardsPanel.removeAll();
        for (int i = 0; i < ids.size(); i++) {
            cardsPanel.add(buildCard(state, i));
        }
        cardsPanel.add(buildNewBoardCard());

        final boolean hasError = !state.getError().isEmpty();
        errorLabel.setText(state.getError());
        errorLabel.setVisible(hasError);
        tryAgainButton.setVisible(hasError);
        emptyLabel.setVisible(ids.isEmpty() && !hasError);

        cardsPanel.revalidate();
        cardsPanel.repaint();
    }

    /** The card for the board at position i in the state's lists. */
    private BoardCard buildCard(DashboardState state, int i) {
        final String boardId = state.getBoardIds().get(i);
        return new BoardCard(state.getBoardTitles().get(i), i,
                valueAt(state.getBoardStars(), i, 0),
                valueAt(state.getPreviewTasks(), i, List.of()),
                valueAt(state.getMemberNames(), i, List.of()),
                valueAt(state.getDoneCounts(), i, 0),
                valueAt(state.getTotalCounts(), i, 0),
                nextUp(valueAt(state.getNextTaskNames(), i, ""), valueAt(state.getNextDeadlines(), i, null)),
                () -> onOpen.accept(boardId));
    }

    /**
     * Writes the next deadline the way the mockup does: "Take out trash · today", "Milk · Nov 25".
     *
     * @param task the next task's name, or "" for none
     * @param deadline its deadline, or null for none
     * @return the text for the card, or "" when there is no next deadline
     */
    static String nextUp(String task, LocalDate deadline) {
        if (task.isEmpty() || deadline == null) {
            return "";
        }
        final LocalDate today = LocalDate.now();
        final String when;
        if (deadline.equals(today)) {
            when = "today";
        } else if (deadline.equals(today.plusDays(1))) {
            when = "tomorrow";
        } else {
            when = deadline.format(DateTimeFormatter.ofPattern("MMM d", Locale.ENGLISH));
        }
        return task + " · " + when;
    }

    /** Returns list[i], or the fallback when the list is shorter (for example a state built by hand). */
    private static <T> T valueAt(List<T> list, int i, T fallback) {
        if (i < list.size()) {
            return list.get(i);
        }
        return fallback;
    }

    /** A dashed "+ New board" card at the end of the gallery. */
    private JPanel buildNewBoardCard() {
        final JPanel card = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                final Graphics2D g2 = (Graphics2D) g;
                g2.setColor(Theme.FRAME);
                g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                        1f, new float[] {8f, 6f}, 0f));
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 15, 26, 26);
            }
        };
        card.setOpaque(false);
        card.setPreferredSize(new Dimension(340, 262));
        final JLabel label = new JLabel("+  New board", SwingConstants.CENTER);
        label.setFont(Theme.getBodyFont(Font.PLAIN, 18f));
        label.setForeground(Theme.MUTED);
        card.add(label, BorderLayout.CENTER);
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                onCreate.run();
            }
        });
        return card;
    }

    JPanel getCardsPanel() {
        return cardsPanel;
    }

    JLabel getEmptyLabel() {
        return emptyLabel;
    }

    JLabel getErrorLabel() {
        return errorLabel;
    }

    JButton getTryAgainButton() {
        return tryAgainButton;
    }
}
