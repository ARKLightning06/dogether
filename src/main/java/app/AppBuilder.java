package app;

import data_access.CachingStickerDataAccessObject;
import data_access.CombinedStickerDataAccessObject;
import data_access.FirebaseBoardDataAccessObject;
import data_access.FirebaseUserDataAccessObject;
import data_access.GiphyStickerDataAccessObject;
import data_access.PixabayStickerDataAccessObject;
import entity.Board;
import entity.BoardFactory;
import entity.PlacedStickerFactory;
import entity.Task;
import entity.TaskFactory;
import entity.UserFactory;
import interface_adapter.ViewManagerModel;
import interface_adapter.add_sticker.AddStickerController;
import interface_adapter.add_sticker.AddStickerPresenter;
import interface_adapter.add_task.AddTaskController;
import interface_adapter.add_task.AddTaskPresenter;
import interface_adapter.board.BoardState;
import interface_adapter.board.BoardViewModel;
import interface_adapter.complete_task.CompleteTaskController;
import interface_adapter.complete_task.CompleteTaskPresenter;
import interface_adapter.move_task_to_list.MoveTaskToListController;
import interface_adapter.move_task_to_list.MoveTaskToListPresenter;
import interface_adapter.rename_list.RenameListController;
import interface_adapter.rename_list.RenameListPresenter;
import interface_adapter.undo_complete_task.UndoCompleteTaskController;
import interface_adapter.undo_complete_task.UndoCompleteTaskPresenter;
import interface_adapter.create_board.CreateBoardController;
import interface_adapter.create_board.CreateBoardPresenter;
import interface_adapter.create_board.CreateBoardState;
import interface_adapter.create_board.CreateBoardViewModel;
import interface_adapter.dashboard.DashboardState;
import interface_adapter.dashboard.DashboardViewModel;
import interface_adapter.edit_task.EditTaskController;
import interface_adapter.edit_task.EditTaskPresenter;
import interface_adapter.edit_task.EditTaskState;
import interface_adapter.edit_task.EditTaskViewModel;
import interface_adapter.filter_tasks_by_status.FilterTasksController;
import interface_adapter.filter_tasks_by_status.FilterTasksPresenter;
import interface_adapter.load_dashboard.LoadDashboardController;
import interface_adapter.load_dashboard.LoadDashboardPresenter;
import interface_adapter.login.LoginController;
import interface_adapter.login.LoginPresenter;
import interface_adapter.login.LoginViewModel;
import interface_adapter.logout.LogoutController;
import interface_adapter.logout.LogoutPresenter;
import interface_adapter.open_board.OpenBoardPresenter;
import interface_adapter.remove_sticker.RemoveStickerController;
import interface_adapter.remove_sticker.RemoveStickerPresenter;
import interface_adapter.search_sticker.SearchStickerController;
import interface_adapter.search_sticker.SearchStickerPresenter;
import interface_adapter.search_sticker.SearchStickerViewModel;
import interface_adapter.signup.SignupController;
import interface_adapter.signup.SignupPresenter;
import interface_adapter.signup.SignupViewModel;
import interface_adapter.view_completion_count.ViewCompletionCountController;
import interface_adapter.view_completion_count.ViewCompletionCountPresenter;
import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import org.jetbrains.annotations.NotNull;
import use_case.add_sticker.AddStickerInteractor;
import use_case.add_sticker.AddStickerOutputData;
import use_case.add_task.AddTaskInteractor;
import use_case.add_task.AddTaskOutputData;
import use_case.complete_task.CompleteTaskInteractor;
import use_case.complete_task.CompleteTaskOutputData;
import use_case.move_task_to_list.MoveTaskToListInteractor;
import use_case.move_task_to_list.MoveTaskToListOutputData;
import use_case.rename_list.RenameListInteractor;
import use_case.rename_list.RenameListOutputData;
import use_case.undo_complete_task.UndoCompleteTaskInteractor;
import use_case.undo_complete_task.UndoCompleteTaskOutputData;
import use_case.create_board.CreateBoardInteractor;
import use_case.create_board.CreateBoardOutputData;
import use_case.edit_task.EditTaskInteractor;
import use_case.edit_task.EditTaskOutputData;
import use_case.filter_tasks_by_status.FilterTasksInteractor;
import use_case.load_dashboard.LoadDashboardInteractor;
import use_case.login.LoginInteractor;
import use_case.login.LoginOutputData;
import use_case.logout.LogoutInteractor;
import use_case.open_board.OpenBoardInputData;
import use_case.open_board.OpenBoardInteractor;
import use_case.open_board.OpenBoardOutputBoundary;
import use_case.open_board.OpenBoardOutputData;
import use_case.remove_sticker.RemoveStickerInteractor;
import use_case.remove_sticker.RemoveStickerOutputData;
import use_case.search_sticker.SearchStickerDataAccessInterface;
import use_case.search_sticker.SearchStickerInteractor;
import use_case.signup.SignupInputBoundary;
import use_case.signup.SignupInputData;
import use_case.signup.SignupInteractor;
import use_case.view_completion_count.ViewCompletionCountInteractor;
import view.BoardView;
import view.CompletionCountPanel;
import view.CreateBoardView;
import view.DashboardView;
import view.EditTaskView;
import view.FilterTasksPanel;
import view.LoginView;
import view.ShopDialog;
import view.SignupView;
import view.StarsShopBar;
import view.StickerLayer;
import view.StickerPanel;
import view.TaskListsPanel;
import view.ViewManager;
import data_access.BoardDataAccess;
import data_access.UserDataAccess;

/** Firebase-backed application composition root. */
public final class AppBuilder {
    /** Board persistence gateway. */
    private final BoardDataAccess boards;
    /** Account and session gateway. */
    private final UserDataAccess users;
    /** The DAI for searching stickers. */
    private final SearchStickerDataAccessInterface stickerSearch;
    /** Main application window. */
    private final JFrame frame = new JFrame("DoGether");
    /** Active view selection model. */
    private final ViewManagerModel navigation = new ViewManagerModel();
    /** Container for registered application views. */
    private final ViewManager views = new ViewManager(navigation);
    /** Current board presentation state. */
    private final BoardViewModel boardModel = new BoardViewModel();
    /** Shared task editor presentation state. */
    private final EditTaskViewModel editorModel = new EditTaskViewModel();
    /** Login presentation state. */
    private final LoginViewModel loginModel = new LoginViewModel();
    /** Registration presentation state. */
    private final SignupViewModel signupModel = new SignupViewModel();
    /** Dashboard presentation state. */
    private final DashboardViewModel dashboardModel = new DashboardViewModel();
    /** Board creation presentation state. */
    private final CreateBoardViewModel createModel = new CreateBoardViewModel();
    /** Sticker search presentation state. */
    private final SearchStickerViewModel searchModel = new SearchStickerViewModel();
    /** Coordinator for board interactions and refreshes. */
    private BoardInteractionMediator mediator;
    /** Board screen. */
    private BoardView boardView;
    /** Task list panel. */
    private TaskListsPanel taskLists;
    /** Shared add and edit task form. */
    private EditTaskView editor;
    /** Modal task editor window. */
    private JDialog editorDialog;
    /** ID of the currently selected board. */
    private String currentBoardId;
    /** Sticker placement and removal layer. */
    private StickerLayer stickerLayer;
    /** Sticker shop window. */
    private ShopDialog shopDialog;
    /** Whether the last board reload succeeded. */
    private boolean reloadSucceeded;
    /** Controller for loading the dashboard. */
    private LoadDashboardController dashboardController;
    /** Controller for ending the current session. */
    private LogoutController logoutController;

    /**
     * Creates a Firebase-backed application builder.
     *
     * @param url the configured Firebase database URL
     */
    public AppBuilder(String url) {
        this(new FirebaseBoardDataAccessObject(url.strip()),
                new FirebaseUserDataAccessObject(url.strip(), new UserFactory()),
                defaultStickerSearch());
    }

    /**
     * Creates an application builder with injected dependencies.
     *
     * @param boards the board persistence gateway
     * @param users the account persistence gateway
     * @param stickerSearch the sticker search gateway
     */
    public AppBuilder(BoardDataAccess boards,
                      UserDataAccess users,
                      SearchStickerDataAccessInterface stickerSearch) {
        this.boards = Objects.requireNonNull(boards);
        this.users = Objects.requireNonNull(users);
        this.stickerSearch = Objects.requireNonNull(stickerSearch);
    }

    /**
     * Returns the active account username.
     *
     * @return the current username, or null when logged out
     */
    private String username() {
        return users.getCurrentUsername();
    }

    /**
     * Builds the board screen and its mediator.
     *
     * @return this builder
     */
    public AppBuilder addBoardView() {
        buildBoard();
        return this;
    }

    /**
     * Builds account and dashboard screens.
     *
     * @return this builder
     */
    public AppBuilder addAccountViews() {
        buildAccountViews();
        return this;
    }

    /**
     * Assembles the application window and selects the login screen.
     *
     * @return the assembled application window
     */
    public JFrame build() {
        if (boardView == null || dashboardController == null) {
            throw new IllegalStateException("Add board and account views before building.");
        }
        frame.setContentPane(views.getViews());
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1200, 800);
        frame.setLocationRelativeTo(null);
        show(LoginViewModel.VIEW_NAME);
        return frame;
    }

    /**
     * Selects a registered view.
     *
     * @param name the view name
     */
    private void show(String name) {
        navigation.setActiveViewName(name);
        navigation.firePropertyChanged();
    }

    /**
     * Wires account controllers and registers account screens.
     */
    private void buildAccountViews() {
        dashboardController = new LoadDashboardController(new LoadDashboardInteractor(boards,
                new LoadDashboardPresenter(dashboardModel, navigation)));
        logoutController = new LogoutController(new LogoutInteractor(users,
                new LogoutPresenter(dashboardModel, loginModel, navigation)));
        buildLoginView();
        buildSignupView();
        final CreateBoardView createView = buildCreateBoardView();
        buildDashboardView(createView);
    }

    /**
     * Connects login and loads the dashboard after authentication.
     */
    private void buildLoginView() {
        LoginPresenter loginPresenter = new LoginPresenter(loginModel, dashboardModel, navigation) {
            /** {@inheritDoc} */
            @Override
            public void prepareSuccessView(LoginOutputData out) {
                loginModel.getState().setError("");
                super.prepareSuccessView(out);
                loadDashboard();
            }
        };
        LoginInteractor login = new LoginInteractor(users, loginPresenter);
        LoginView loginView = new LoginView(loginModel);
        loginView.setLoginController(new LoginController(input -> {
            try {
                login.execute(input);
            } catch (RuntimeException ex) {
                loginPresenter.prepareFailView("Login failed: " + ex.getMessage());
            }
        }));
        loginView.setGoToSignup(() -> show(SignupViewModel.VIEW_NAME));
        views.addView(loginView, loginView.getViewName());

    }

    /**
     * Connects account registration and login navigation.
     */
    private void buildSignupView() {
        SignupPresenter signupPresenter = new SignupPresenter(signupModel, loginModel, navigation);
        SignupInteractor signup = new SignupInteractor(users, signupPresenter, new UserFactory());
        SignupView signupView = new SignupView(signupModel);
        signupView.setSignupController(new SignupController(new SignupInputBoundary() {
            /** {@inheritDoc} */
            @Override
            public void execute(SignupInputData input) {
                try {
                    signup.execute(input);
                } catch (RuntimeException ex) {
                    signupPresenter.prepareFailView("Signup failed: " + ex.getMessage());
                }
            }
            /** {@inheritDoc} */
            @Override
            public void switchToLoginView() {
                signup.switchToLoginView();
            }
        }));
        views.addView(signupView, signupView.getViewName());

    }

    /**
     * Connects board creation and opens newly created boards.
     *
     * @return the board creation view
     */
    private CreateBoardView buildCreateBoardView() {
        CreateBoardPresenter createPresenter = new CreateBoardPresenter(createModel, boardModel, navigation) {
            /** {@inheritDoc} */
            @Override
            public void prepareSuccessView(CreateBoardOutputData out) {
                createModel.setState(new CreateBoardState());
                createModel.firePropertyChanged();
                openBoard(out.getBoardId());
            }
        };
        CreateBoardInteractor create = new CreateBoardInteractor(
                boards,
                createPresenter,
                new BoardFactory());
        CreateBoardView createView = new CreateBoardView(createModel, new CreateBoardController(input -> {
            try {
                create.execute(input);
            } catch (RuntimeException ex) {
                createPresenter.prepareFailView("Board creation failed: " + ex.getMessage());
            }
        }));
        views.addView(wrap(createView, "Back to dashboard", this::loadDashboard), CreateBoardViewModel.VIEW_NAME);
        return createView;
    }

    /**
     * Registers dashboard navigation and logout.
     *
     * @param createView the board creation view
     */
    private void buildDashboardView(CreateBoardView createView) {
        DashboardView dashboard = new DashboardView(dashboardModel, dashboardController);
        dashboard.setNavigation(() -> {
            createView.setCurrentUsername(username());
            show(CreateBoardViewModel.VIEW_NAME);
        }, this::openBoard);
        dashboard.setOnSignOut(this::logout);
        views.addView(dashboard, DashboardViewModel.VIEW_NAME);
    }

    /**
     * Wraps a view with a navigation button.
     *
     * @param component the content to display
     * @param label the button label
     * @param action the navigation action
     * @return the containing panel
     */
    private JPanel wrap(JComponent component, String label, Runnable action) {
        JPanel panel = new JPanel(new BorderLayout());
        JButton button = new JButton(label);
        button.addActionListener(e -> action.run());
        JPanel bar = new JPanel();
        bar.add(button);
        panel.add(bar, BorderLayout.NORTH);
        panel.add(component, BorderLayout.CENTER);
        return panel;
    }

    /**
     * Clears board and editor state before logging out.
     */
    private void logout() {
        leaveBoard();
        dashboardModel.setState(new DashboardState());
        boardModel.setState(new BoardState());
        editReset();
        boardModel.firePropertyChanged();
        logoutController.execute();
    }

    /**
     * Loads the dashboard for the authenticated user.
     */
    private void loadDashboard() {
        if (username() == null) {
            show(LoginViewModel.VIEW_NAME);
            return;
        }
        leaveBoard();
        dashboardModel.getState().setUsername(username());
        try {
            dashboardController.execute(username());
        } catch (RuntimeException ex) {
            // Whatever went wrong, go back to the dashboard and say so, instead of leaving
            // the user on a board that has already been closed.
            dashboardModel.getState().setError("Couldn't load your boards. Try again.");
            dashboardModel.firePropertyChanged();
            show(DashboardViewModel.VIEW_NAME);
        }
    }

    /**
     * Clears the active board and pending sticker placement.
     */
    private void leaveBoard() {
        currentBoardId = null;
        if (shopDialog != null) {
            shopDialog.setVisible(false);
        }
        if (stickerLayer != null) {
            stickerLayer.resetPendingPlacement();
        }
    }

    /**
     * Requests a board reload and restores the previous selection on failure.
     *
     * @param id the selected board ID
     */
    private void openBoard(String id) {
        if (username() == null) {
            return;
        }
        String previous = currentBoardId;
        currentBoardId = id;
        mediator.mutationSucceeded();
        if (reloadSucceeded) {
            show(BoardView.VIEW_NAME);
        } else {
            currentBoardId = previous;
        }
    }

    /**
     * Assembles the board, task editor, sticker shop and mediator.
     */
    private void buildBoard() {
        final CompleteTaskController complete = buildCompleteTaskController();
        buildTaskEditor();
        buildStickerShop();
        buildBoardScreen(complete);
    }

    /**
     * Wires task completion to refresh the board after success.
     *
     * @return the completion controller
     */
    private CompleteTaskController buildCompleteTaskController() {
        return new CompleteTaskController(new CompleteTaskInteractor(boards,
                new CompleteTaskPresenter(boardModel) {
                    /** {@inheritDoc} */
                    @Override
                    public void prepareSuccessView(CompleteTaskOutputData out) {
                        super.prepareSuccessView(out);
                        mediator.mutationSucceeded();
                    }
                }));
    }

    /**
     * Wires undoing a completion to refresh the board after success.
     *
     * @return the undo controller
     */
    private UndoCompleteTaskController buildUndoCompleteTaskController() {
        return new UndoCompleteTaskController(new UndoCompleteTaskInteractor(boards,
                new UndoCompleteTaskPresenter(boardModel) {
                    /** {@inheritDoc} */
                    @Override
                    public void prepareSuccessView(UndoCompleteTaskOutputData out) {
                        super.prepareSuccessView(out);
                        mediator.mutationSucceeded();
                    }
                }));
    }

    /**
     * Wires renaming a list to refresh the board after success.
     *
     * @return the rename list controller
     */
    private RenameListController buildRenameListController() {
        return new RenameListController(new RenameListInteractor(boards,
                new RenameListPresenter(boardModel) {
                    /** {@inheritDoc} */
                    @Override
                    public void prepareSuccessView(RenameListOutputData out) {
                        super.prepareSuccessView(out);
                        mediator.mutationSucceeded();
                    }
                }));
    }

    /**
     * Wires moving a task to another list to refresh the board after success.
     *
     * @return the move task controller
     */
    private MoveTaskToListController buildMoveTaskToListController() {
        return new MoveTaskToListController(new MoveTaskToListInteractor(boards,
                new MoveTaskToListPresenter(boardModel) {
                    /** {@inheritDoc} */
                    @Override
                    public void prepareSuccessView(MoveTaskToListOutputData out) {
                        super.prepareSuccessView(out);
                        mediator.mutationSucceeded();
                    }
                }));
    }

    /**
     * Connects add and edit task use cases to the shared editor.
     */
    private void buildTaskEditor() {
        AddTaskController add = new AddTaskController(new AddTaskInteractor(boards,
                new AddTaskPresenter(editorModel, boardModel, navigation) {
                    /** {@inheritDoc} */
                    @Override
                    public void prepareSuccessView(AddTaskOutputData out) {
                        editReset();
                        mediator.editorSaved();
                    }
                }, new TaskFactory()));
        EditTaskController edit = new EditTaskController(new EditTaskInteractor(boards,
                new EditTaskPresenter(editorModel, boardModel, navigation) {
                    /** {@inheritDoc} */
                    @Override
                    public void prepareSuccessView(EditTaskOutputData out) {
                        editReset();
                        mediator.editorSaved();
                    }
                }));
        editor = new EditTaskView(editorModel, add, edit);
        editorDialog = new JDialog(frame, "Task", true);
        editorDialog.setContentPane(editor);
        editorDialog.setSize(600, 680);

    }

    /**
     * Connects sticker search, placement and removal.
     */
    private void buildStickerShop() {
        StickerLayer layer = getStickerLayer();
        stickerLayer = layer;
        layer.setRemoveStickerController(new RemoveStickerController(new RemoveStickerInteractor(boards,
                new RemoveStickerPresenter(boardModel) {
                    /** {@inheritDoc} */
                    @Override
                    public void prepareSuccessView(RemoveStickerOutputData out) {
                        SwingUtilities.invokeLater(() -> {
                            if (Objects.equals(currentBoardId, out.getBoardId())) {
                                mediator.mutationSucceeded();
                            }
                        });
                    }
                    /** {@inheritDoc} */
                    @Override
                    public void prepareFailView(String error) {
                        SwingUtilities.invokeLater(() -> {
                            if (currentBoardId != null) {
                                showError(error);
                            }
                        });
                    }
                })));
        shopDialog = new ShopDialog(frame, new StickerPanel(searchModel,
                new SearchStickerController(new SearchStickerInteractor(stickerSearch,
                        new SearchStickerPresenter(searchModel)))), layer);
    }

    @NotNull
    private StickerLayer getStickerLayer() {
        AddStickerController addSticker = new AddStickerController(new AddStickerInteractor(boards,
                new AddStickerPresenter(boardModel) {
                    /** {@inheritDoc} */
                    @Override
                    public void prepareSuccessView(AddStickerOutputData out) {
                        SwingUtilities.invokeLater(() -> {
                            if (Objects.equals(currentBoardId, out.getBoardId())) {
                                mediator.mutationSucceeded();
                            }
                        });
                    }
                    /** {@inheritDoc} */
                    @Override
                    public void prepareFailView(String error) {
                        SwingUtilities.invokeLater(() -> {
                            if (currentBoardId != null) {
                                showError(error);
                            }
                        });
                    }
                }, new PlacedStickerFactory()));
        return new StickerLayer(boardModel, addSticker, this::username);
    }

    /**
     * Registers the board screen and connects mediator callbacks.
     *
     * @param complete the task completion controller
     */
    private void buildBoardScreen(CompleteTaskController complete) {
        taskLists = new TaskListsPanel(boardModel);
        boardView = new BoardView(boardModel, new StarsShopBar(shopDialog),
                new CompletionCountPanel(boardModel, new ViewCompletionCountController(
                        new ViewCompletionCountInteractor(boards,
                                new ViewCompletionCountPresenter(boardModel)))),
                new FilterTasksPanel(boardModel, new FilterTasksController(new FilterTasksInteractor(
                        new FilterTasksPresenter(boardModel), boards))), taskLists, stickerLayer,
                () -> mediator.addTaskRequested());
        mediator = new BoardInteractionMediator(this::openEditor,
                id -> complete.execute(username(), currentBoardId, id),
                () -> editorDialog.setVisible(false), this::reloadBoard,
                () -> {
                    if (reloadSucceeded) {
                        boardView.refresh();
                    }
                });
        boardView.setTaskClickListener(mediator::editTaskRequested);
        taskLists.setTaskCompleteListener(mediator::completeTaskRequested);
        final UndoCompleteTaskController undo = buildUndoCompleteTaskController();
        taskLists.setTaskUndoListener(id -> undo.execute(username(), currentBoardId, id));
        final RenameListController rename = buildRenameListController();
        taskLists.setListRenameListener((oldName, newName) ->
                rename.execute(username(), currentBoardId, oldName, newName));
        final MoveTaskToListController move = buildMoveTaskToListController();
        taskLists.setTaskMoveListener((id, listName) ->
                move.execute(username(), currentBoardId, id, listName));
        JPanel root = wrap(boardView, "Back to dashboard", this::loadDashboard);
        views.addView(root, BoardView.VIEW_NAME);
    }

    /**
     * Resets the shared task editor state.
     */
    private void editReset() {
        editorModel.setState(new EditTaskState());
        editorModel.firePropertyChanged();
    }

    /**
     * Loads a single board snapshot and authorizes access before rendering.
     */
    private void reloadBoard() {
        reloadSucceeded = false;
        if (currentBoardId == null || username() == null) {
            return;
        }
        // Capture one board snapshot for both the Open Board authorization and full rendering.
        final Board snapshot;
        try {
            snapshot = boards.getBoard(currentBoardId);
        } catch (RuntimeException ex) {
            showError("Unable to reload board.");
            return;
        }
        new OpenBoardInteractor(id -> snapshot, new OpenBoardOutputBoundary() {
            /** {@inheritDoc} */
            @Override
            public void prepareSuccessView(OpenBoardOutputData out) {
                boardView.setCurrentUsername(username());
                Set<String> completed = new HashSet<>();
                for (Task task : snapshot.getTasks()) {
                    if (task.isCompletedBy(username())) {
                        completed.add(task.getId());
                    }
                }
                new OpenBoardPresenter(boardModel, dashboardModel).prepareSuccessView(out);
                taskLists.setPersonalCompletion(username(), completed);
                editor.setEditorContext(username(), snapshot.getId(), snapshot.getMembers().keySet());
                editor.setSharedLists(sharedListNames(snapshot));
                reloadSucceeded = true;
            }
            /** {@inheritDoc} */
            @Override
            public void prepareFailView(String error) {
                showError(error);
            }
        }).execute(new OpenBoardInputData(username(), currentBoardId));
    }

    /**
     * Opens the task editor after checking board editing permissions.
     *
     * @param taskId the existing task ID, or null to add a task
     */
    private void openEditor(String taskId) {
        try {
            Board board = boards.getBoard(currentBoardId);
            if (board == null) {
                showError("Board no longer exists.");
                return;
            }

            Task task = taskId == null ? null : board.getTask(taskId);
            if (taskId != null && task == null) {
                showError("Task no longer exists.");
                return;
            }
            EditTaskState state = new EditTaskState();
            if (task != null) {
                state.setTaskId(task.getId());
                state.setName(task.getName());
                state.setDescription(task.getDescription());
                state.setDeadline(task.getDeadline());
                state.setColour(task.getColour());
                state.setAssignees(new ArrayList<>(task.getAssignees()));
                state.setStatus(task.getStatus());
                if (task.isShared() && task.hasChosenListName()) {
                    state.setListName(task.getListName());
                }
            }
            editor.setEditorContext(username(), board.getId(), board.getMembers().keySet());
            editor.setSharedLists(sharedListNames(board));
            editorModel.setState(state);
            editorModel.firePropertyChanged();
            editorDialog.setTitle(task == null ? "Add task" : "Edit task");
            editorDialog.setLocationRelativeTo(frame);
            editorDialog.setVisible(true);
        } catch (RuntimeException ex) {
            showError("Unable to open task editor.");
        }
    }

    /**
     * Returns the names of the board's shared lists, which a shared task can go in.
     *
     * @param board the board
     * @return the shared lists' names
     */
    private static Set<String> sharedListNames(Board board) {
        final Set<String> names = new TreeSet<>();
        for (Task task : board.getTasks()) {
            if (task.isShared()) {
                names.add(task.getListName());
            }
        }
        return names;
    }

    /**
     * Publishes a board error and displays it outside the board screen.
     *
     * @param error the error message
     */
    private void showError(String error) {
        boardModel.setError(error);
        boardModel.firePropertyChanged();
        if (!BoardView.VIEW_NAME.equals(views.getCurrentViewName())) {
            JOptionPane.showMessageDialog(frame, error);
        }
    }

    /**
     * Combines and caches sticker search providers.
     *
     * @return the configured sticker search gateway
     */
    private static SearchStickerDataAccessInterface defaultStickerSearch() {
        return new CachingStickerDataAccessObject(
                new CombinedStickerDataAccessObject(List.of(
                        new PixabayStickerDataAccessObject(System.getenv("PIXABAY_API_KEY")),
                        new GiphyStickerDataAccessObject(System.getenv("GIPHY_API_KEY")))));
    }

}
