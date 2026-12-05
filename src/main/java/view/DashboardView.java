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
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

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
    private Runnable onSignOut = () -> { };

    private final JPanel cardsPanel = new JPanel(new GridLayout(0, COLUMNS, GAP, GAP));
    private final JLabel emptyLabel = new JLabel("No boards yet. Create one to get started!");
    private final JLabel errorLabel = new JLabel();
    private final JButton tryAgainButton = new PillButton("Try again", Color.WHITE, Theme.ERROR, Theme.ERROR);
    private final JButton createBoardButton = new PillButton("+  New board", Theme.TEXT, Color.WHITE, null);
    private final JButton signOutButton = new PillButton("Sign out", Color.WHITE, Theme.TEXT, Theme.FRAME);
    private final JTextField searchField = new JTextField(18);
    private final JLabel avatar = new JLabel("", SwingConstants.CENTER) {
        @Override
        protected void paintComponent(Graphics g) {
            final Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Theme.LAVENDER);
            g2.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
            g2.dispose();
            super.paintComponent(g);
        }
    };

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
        signOutButton.addActionListener(event -> onSignOut.run());
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent event) {
                showCards();
            }

            @Override
            public void removeUpdate(DocumentEvent event) {
                showCards();
            }

            @Override
            public void changedUpdate(DocumentEvent event) {
                showCards();
            }
        });

        propertyChange(null);
    }

    /** Two rows like the mockup: DoGether and the controls, then the gallery title and any message. */
    private JPanel buildTopBar() {
        final JPanel topBar = new JPanel(new BorderLayout(0, 18));
        topBar.setOpaque(false);
        topBar.add(buildNavRow(), BorderLayout.NORTH);
        topBar.add(buildTitleRow(), BorderLayout.SOUTH);
        return topBar;
    }

    /** First row: the DoGether wordmark, then search, New board, the user's initials and Sign out. */
    private JPanel buildNavRow() {
        final JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        final JLabel wordmark = new JLabel("<html><i>Do<span style='color:#D4537E'>G</span>ether</i></html>");
        wordmark.setFont(Theme.getTitleFont(30f).deriveFont(Font.PLAIN));
        wordmark.setForeground(Theme.TEXT);
        row.add(wordmark, BorderLayout.WEST);

        searchField.setFont(Theme.getBodyFont(Font.PLAIN, 14f));
        searchField.setForeground(Theme.TEXT);
        searchField.setToolTipText("Search your boards");
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.FRAME, 1, true),
                BorderFactory.createEmptyBorder(8, 14, 8, 14)));
        final JLabel searchHint = new JLabel("Search your boards");
        searchHint.setFont(Theme.getBodyFont(Font.PLAIN, 13f));
        searchHint.setForeground(Theme.MUTED);

        avatar.setFont(Theme.getBodyFont(Font.BOLD, 12f));
        avatar.setForeground(Theme.TEXT);
        avatar.setPreferredSize(new Dimension(34, 34));

        final JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        controls.setOpaque(false);
        controls.add(searchHint);
        controls.add(searchField);
        controls.add(createBoardButton);
        controls.add(avatar);
        controls.add(signOutButton);
        row.add(controls, BorderLayout.EAST);
        return row;
    }

    /** Second row: "Your board gallery" with its lavender highlight, and the empty or error message. */
    private JPanel buildTitleRow() {
        final JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        final JLabel title = new JLabel("Your board gallery") {
            @Override
            protected void paintComponent(Graphics g) {
                final Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.LAVENDER);
                final int barHeight = getHeight() / 4;
                g2.fillRoundRect(0, getHeight() - barHeight - 4, getWidth(), barHeight, barHeight, barHeight);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        title.setFont(Theme.getTitleFont(44f));
        title.setForeground(Theme.TEXT);
        row.add(title, BorderLayout.WEST);

        emptyLabel.setFont(Theme.getBodyFont(Font.PLAIN, 14f));
        emptyLabel.setForeground(Theme.MUTED);
        errorLabel.setFont(Theme.getBodyFont(Font.PLAIN, 14f));
        errorLabel.setForeground(Theme.ERROR);
        final JPanel status = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        status.setOpaque(false);
        status.add(emptyLabel);
        status.add(errorLabel);
        status.add(tryAgainButton);
        row.add(status, BorderLayout.EAST);
        return row;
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
     * Sets what happens when the user clicks Sign out.
     *
     * @param signOut runs when Sign out is clicked
     */
    public void setOnSignOut(Runnable signOut) {
        onSignOut = signOut;
    }

    /**
     * Redraws the screen from the latest DashboardState: one card per board, then the New board card.
     *
     * @param evt the change event
     */
    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        final DashboardState state = dashboardViewModel.getState();
        avatar.setText(BoardCard.initials(state.getUsername()));

        final boolean hasError = !state.getError().isEmpty();
        errorLabel.setText(state.getError());
        errorLabel.setVisible(hasError);
        tryAgainButton.setVisible(hasError);
        emptyLabel.setVisible(state.getBoardIds().isEmpty() && !hasError);

        showCards();
    }

    /**
     * Rebuilds the cards: one per board whose title matches the search box, then the New board card.
     * Each card keeps its board's colour even when the search hides others.
     */
    private void showCards() {
        final DashboardState state = dashboardViewModel.getState();
        final String query = searchField.getText().trim().toLowerCase(Locale.ROOT);

        cardsPanel.removeAll();
        for (int i = 0; i < state.getBoardIds().size(); i++) {
            final String title = state.getBoardTitles().get(i);
            if (title.toLowerCase(Locale.ROOT).contains(query)) {
                cardsPanel.add(buildCard(state, i));
            }
        }
        cardsPanel.add(buildNewBoardCard());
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

    JTextField getSearchField() {
        return searchField;
    }

    JButton getSignOutButton() {
        return signOutButton;
    }
}
