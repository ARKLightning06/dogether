package view;

import interface_adapter.dashboard.DashboardState;
import interface_adapter.dashboard.DashboardViewModel;
import interface_adapter.load_dashboard.LoadDashboardController;
import java.awt.Component;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;

/**
 * The home dashboard: lists every board the user owns or is a member of,
 * with a message when they have none and a Try again button when loading fails.
 */
public class DashboardView extends JPanel implements PropertyChangeListener {
    private Runnable onCreate = () -> { };
    private java.util.function.Consumer<String> onOpen = id -> { };
    private final DashboardViewModel dashboardViewModel;
    private final LoadDashboardController loadDashboardController;

    private final DefaultListModel<String> boardListModel = new DefaultListModel<>();
    private final JList<String> boardList = new JList<>(boardListModel);
    private final JLabel emptyLabel = new JLabel("No boards yet. Create one to get started!");
    private final JLabel errorLabel = new JLabel();
    private final JButton tryAgainButton = new JButton("Try again");
    private final JButton createBoardButton = new JButton("Create board");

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

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        boardList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        final JLabel title = new JLabel("My boards");
        final JScrollPane listScroll = new JScrollPane(boardList);

        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        listScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        emptyLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        errorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        tryAgainButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        createBoardButton.setAlignmentX(Component.LEFT_ALIGNMENT);

        add(title);
        add(listScroll);
        add(emptyLabel);
        add(errorLabel);
        add(tryAgainButton);
        add(createBoardButton);

        tryAgainButton.addActionListener(e ->
                loadDashboardController.execute(dashboardViewModel.getState().getUsername()));

        createBoardButton.addActionListener(e -> onCreate.run());
        JButton open = new JButton("Open selected board");
        open.addActionListener(e -> openSelected());
        add(open);
        boardList.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int index = boardList.locationToIndex(e.getPoint());
                if (e.getClickCount() == 2 && index >= 0
                        && boardList.getCellBounds(index, index).contains(e.getPoint())) {
                    openSelected();
                }
            }
        });
        boardList.getInputMap().put(javax.swing.KeyStroke.getKeyStroke("ENTER"), "openBoard");
        boardList.getActionMap().put("openBoard", new javax.swing.AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                openSelected(); }
        });

        propertyChange(null);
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
     * Redraws the screen from the latest DashboardState.
     *
     * @param evt the change event
     */
    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        final DashboardState state = dashboardViewModel.getState();

        boardListModel.clear();
        for (String boardTitle : state.getBoardTitles()) {
            boardListModel.addElement(boardTitle);
        }

        final boolean hasError = !state.getError().isEmpty();
        final boolean hasBoards = !state.getBoardTitles().isEmpty();

        errorLabel.setText(state.getError());
        errorLabel.setVisible(hasError);
        tryAgainButton.setVisible(hasError);
        emptyLabel.setVisible(!hasBoards && !hasError);
    }

    public void setNavigation(Runnable create, java.util.function.Consumer<String> open) {
        onCreate = create;
        onOpen = open;
    }

    private void openSelected() {
        int index = boardList.getSelectedIndex();
        java.util.List<String> ids = dashboardViewModel.getState().getBoardIds();
        if (index >= 0 && index < ids.size()) {
            onOpen.accept(ids.get(index));
        }
    }

    DefaultListModel<String> getBoardListModel() {
        return boardListModel;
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
