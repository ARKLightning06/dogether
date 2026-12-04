package app;

import data_access.*;
import entity.*;
import interface_adapter.ViewManagerModel;
import interface_adapter.add_task.*;
import interface_adapter.edit_task.*;
import interface_adapter.complete_task.*;
import interface_adapter.add_sticker.*;
import interface_adapter.remove_sticker.*;
import interface_adapter.search_sticker.*;
import interface_adapter.filter_tasks_by_status.*;
import interface_adapter.view_completion_count.*;
import interface_adapter.board.*;
import interface_adapter.login.*;
import interface_adapter.signup.*;
import interface_adapter.logout.*;
import interface_adapter.dashboard.*;
import interface_adapter.load_dashboard.*;
import interface_adapter.create_board.*;
import use_case.add_task.*;
import use_case.edit_task.*;
import use_case.complete_task.*;
import use_case.add_sticker.*;
import use_case.remove_sticker.*;
import use_case.search_sticker.*;
import use_case.filter_tasks_by_status.*;
import use_case.view_completion_count.*;
import use_case.login.*;
import use_case.signup.*;
import use_case.logout.*;
import use_case.load_dashboard.*;
import use_case.create_board.*;
import use_case.open_board.*;
import use_case.DataAccessException;
import view.*;
import javax.swing.*;
import java.awt.BorderLayout;
import java.util.*;
import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.nio.charset.StandardCharsets;

/** Firebase-backed application composition root. */
public final class AppBuilder {
    private final FirebaseBoardDataAccessObject boards;
    private final FirebaseUserDataAccessObject users;
    private final String dbUrl;
    private final JFrame frame = new JFrame("DoGether");
    private final ViewManagerModel navigation = new ViewManagerModel();
    private final ViewManager views = new ViewManager(navigation);
    private final BoardViewModel boardModel = new BoardViewModel();
    private final EditTaskViewModel editorModel = new EditTaskViewModel();
    private final LoginViewModel loginModel = new LoginViewModel();
    private final SignupViewModel signupModel = new SignupViewModel();
    private final DashboardViewModel dashboardModel = new DashboardViewModel();
    private final CreateBoardViewModel createModel = new CreateBoardViewModel();
    private final SearchStickerViewModel searchModel = new SearchStickerViewModel();
    private BoardInteractionMediator mediator;
    private BoardView boardView;
    private TaskListsPanel taskLists;
    private EditTaskView editor;
    private JDialog editorDialog;
    private String currentBoardId;
    private StickerLayer stickerLayer;
    private ShopDialog shopDialog;
    private boolean reloadSucceeded;
    private LoadDashboardController dashboardController;
    private LogoutController logoutController;

    public AppBuilder(String url) {
        dbUrl = url.strip();
        boards = new FirebaseBoardDataAccessObject(dbUrl);
        users = new FirebaseUserDataAccessObject(dbUrl, new UserFactory());
    }

    private String username() { return users.getCurrentUsername(); }

    /** Builds the board screen and its mediator. */
    public AppBuilder addBoardView() {
        buildBoard();
        return this;
    }

    /** Builds account and dashboard screens. */
    public AppBuilder addAccountViews() {
        buildAccountViews();
        return this;
    }

    /** Returns the assembled application window. */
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

    private void show(String name) {
        navigation.setActiveViewName(name);
        navigation.firePropertyChanged();
    }

    private void buildAccountViews() {
        dashboardController = new LoadDashboardController(new LoadDashboardInteractor(boards,
                new LoadDashboardPresenter(dashboardModel, navigation)));
        logoutController = new LogoutController(new LogoutInteractor(users,
                new LogoutPresenter(dashboardModel, loginModel, navigation)));
        LoginPresenter loginPresenter = new LoginPresenter(loginModel, dashboardModel, navigation) {
            @Override public void prepareSuccessView(LoginOutputData out) {
                loginModel.getState().setError("");
                super.prepareSuccessView(out);
                loadDashboard();
            }
        };
        LoginInteractor login = new LoginInteractor(users, loginPresenter);
        LoginView loginView = new LoginView(loginModel);
        loginView.setLoginController(new LoginController(input -> {
            try { login.execute(input); }
            catch (RuntimeException ex) { loginPresenter.prepareFailView("Login failed: " + ex.getMessage()); }
        }));
        loginView.setGoToSignup(() -> show(SignupViewModel.VIEW_NAME));
        views.addView(loginView, loginView.getViewName());

        SignupPresenter signupPresenter = new SignupPresenter(signupModel, loginModel, navigation);
        SignupInteractor signup = new SignupInteractor(users, signupPresenter, new UserFactory());
        SignupView signupView = new SignupView(signupModel);
        signupView.setSignupController(new SignupController(new SignupInputBoundary() {
            @Override public void execute(SignupInputData input) {
                try { signup.execute(input); }
                catch (RuntimeException ex) { signupPresenter.prepareFailView("Signup failed: " + ex.getMessage()); }
            }
            @Override public void switchToLoginView() { signup.switchToLoginView(); }
        }));
        views.addView(signupView, signupView.getViewName());

        CreateBoardPresenter createPresenter = new CreateBoardPresenter(createModel, boardModel, navigation) {
            @Override public void prepareSuccessView(CreateBoardOutputData out) {
                createModel.setState(new CreateBoardState());
                createModel.firePropertyChanged();
                openBoard(out.getBoardId());
            }
        };
        CreateBoardInteractor create = new CreateBoardInteractor(new CreationStorage(), createPresenter, new BoardFactory());
        CreateBoardView createView = new CreateBoardView(createModel, new CreateBoardController(input -> {
            try { create.execute(input); }
            catch (RuntimeException ex) { createPresenter.prepareFailView("Board creation failed: " + ex.getMessage()); }
        }));
        views.addView(wrap(createView, "Back to dashboard", this::loadDashboard), CreateBoardViewModel.VIEW_NAME);
        DashboardView dashboard = new DashboardView(dashboardModel, dashboardController);
        dashboard.setNavigation(() -> {
            createView.setCurrentUsername(username());
            show(CreateBoardViewModel.VIEW_NAME);
        }, this::openBoard);
        views.addView(wrap(dashboard, "Log out", this::logout), DashboardViewModel.VIEW_NAME);
    }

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

    private void logout() {
        leaveBoard();
        dashboardModel.setState(new DashboardState());
        boardModel.setState(new BoardState());
        editReset();
        boardModel.firePropertyChanged();
        logoutController.execute();
    }

    private void loadDashboard() {
        if (username() == null) { show(LoginViewModel.VIEW_NAME); return; }
        leaveBoard();
        dashboardModel.getState().setUsername(username());
        dashboardController.execute(username());
    }

    private void leaveBoard() {
        currentBoardId = null;
        if (shopDialog != null) shopDialog.setVisible(false);
        if (stickerLayer != null) stickerLayer.resetPendingPlacement();
    }

    private void openBoard(String id) {
        if (username() == null) return;
        String previous = currentBoardId;
        currentBoardId = id;
        mediator.mutationSucceeded();
        if (reloadSucceeded) show(BoardView.VIEW_NAME);
        else currentBoardId = previous;
    }

    private void buildBoard() {
        CompleteTaskController complete = new CompleteTaskController(new CompleteTaskInteractor(boards,
                new CompleteTaskPresenter(boardModel) {
                    @Override public void prepareSuccessView(CompleteTaskOutputData out) {
                        super.prepareSuccessView(out);
                        mediator.mutationSucceeded();
                    }
                }));
        AddTaskController add = new AddTaskController(new AddTaskInteractor(boards,
                new AddTaskPresenter(editorModel, boardModel, navigation) {
                    @Override public void prepareSuccessView(AddTaskOutputData out) {
                        editReset(); mediator.editorSaved();
                    }
                }, new TaskFactory()));
        EditTaskController edit = new EditTaskController(new EditTaskInteractor(boards,
                new EditTaskPresenter(editorModel, boardModel, navigation) {
                    @Override public void prepareSuccessView(EditTaskOutputData out) {
                        editReset(); mediator.editorSaved();
                    }
                }));
        editor = new EditTaskView(editorModel, add, edit);
        editorDialog = new JDialog(frame, "Task", true);
        editorDialog.setContentPane(editor);
        editorDialog.setSize(540, 680);

        AddStickerController addSticker = new AddStickerController(new AddStickerInteractor(boards,
                new AddStickerPresenter(boardModel) {
                    @Override public void prepareSuccessView(AddStickerOutputData out) {
                        SwingUtilities.invokeLater(() -> {
                            if (Objects.equals(currentBoardId, out.getBoardId())) mediator.mutationSucceeded();
                        });
                    }
                    @Override public void prepareFailView(String error) {
                        SwingUtilities.invokeLater(() -> { if (currentBoardId != null) showError(error); });
                    }
                }, new PlacedStickerFactory()));
        StickerLayer layer = new StickerLayer(boardModel, addSticker, this::username);
        stickerLayer = layer;
        layer.setRemoveStickerController(new RemoveStickerController(new RemoveStickerInteractor(boards,
                new RemoveStickerPresenter(boardModel) {
                    @Override public void prepareSuccessView(RemoveStickerOutputData out) {
                        SwingUtilities.invokeLater(() -> {
                            if (Objects.equals(currentBoardId, out.getBoardId())) mediator.mutationSucceeded();
                        });
                    }
                    @Override public void prepareFailView(String error) {
                        SwingUtilities.invokeLater(() -> { if (currentBoardId != null) showError(error); });
                    }
                })));
        ShopDialog shop = new ShopDialog(frame, new StickerPanel(searchModel,
                new SearchStickerController(new SearchStickerInteractor(stickerSearch(),
                        new SearchStickerPresenter(searchModel)))), layer);
        shopDialog = shop;
        taskLists = new TaskListsPanel(boardModel);
        boardView = new BoardView(boardModel, new StarsShopBar(shop),
                new CompletionCountPanel(boardModel, new ViewCompletionCountController(
                        new ViewCompletionCountInteractor(boards, new ViewCompletionCountPresenter(boardModel)))),
                new FilterTasksPanel(boardModel, new FilterTasksController(new FilterTasksInteractor(
                        new FilterTasksPresenter(boardModel), boards))), taskLists, layer,
                () -> mediator.addTaskRequested());
        mediator = new BoardInteractionMediator(this::openEditor,
                id -> complete.execute(username(), currentBoardId, id),
                () -> editorDialog.setVisible(false), this::reloadBoard,
                () -> { if (reloadSucceeded) boardView.refresh(); });
        boardView.setTaskClickListener(mediator::editTaskRequested);
        taskLists.setTaskCompleteListener(mediator::completeTaskRequested);
        JPanel root = wrap(boardView, "Back to dashboard", this::loadDashboard);
        views.addView(root, BoardView.VIEW_NAME);
    }

    private void editReset() {
        editorModel.setState(new EditTaskState());
        editorModel.firePropertyChanged();
    }

    private void reloadBoard() {
        reloadSucceeded = false;
        if (currentBoardId == null || username() == null) return;
        // Capture one board snapshot for both the Open Board authorization and full rendering.
        final Board snapshot;
        try { snapshot = boards.getBoard(currentBoardId); }
        catch (RuntimeException ex) { showError("Unable to reload board."); return; }
        new OpenBoardInteractor(id -> snapshot, new OpenBoardOutputBoundary() {
            @Override public void prepareSuccessView(OpenBoardOutputData out) {
                boardView.setCurrentUsername(username());
                Set<String> completed = new HashSet<>();
                for (Task task : snapshot.getTasks()) {
                    if (task.isCompletedBy(username())) completed.add(task.getId());
                }
                if (!Objects.equals(boardModel.getState().getBoardId(), snapshot.getId())) {
                    boardModel.setState(new BoardState());
                }
                BoardLoader.openBoard(snapshot, boardModel);
                taskLists.setPersonalCompletion(username(), completed);
                editor.setEditorContext(username(), snapshot.getId(), snapshot.getMembers().keySet());
                reloadSucceeded = true;
            }
            @Override public void prepareFailView(String error) { showError(error); }
        }).execute(new OpenBoardInputData(username(), currentBoardId));
    }

    private void openEditor(String taskId) {
        try {
            Board board = boards.getBoard(currentBoardId);
            if (board == null || !board.canEdit(username())) { showError("You cannot edit this board."); return; }
            Task task = taskId == null ? null : board.getTask(taskId);
            if (taskId != null && task == null) { showError("Task no longer exists."); return; }
            EditTaskState state = new EditTaskState();
            if (task != null) {
                state.setTaskId(task.getId()); state.setName(task.getName());
                state.setDescription(task.getDescription()); state.setDeadline(task.getDeadline());
                state.setColour(task.getColour()); state.setAssignees(new ArrayList<>(task.getAssignees()));
                state.setStatus(task.getStatus());
            }
            editor.setEditorContext(username(), board.getId(), board.getMembers().keySet());
            editorModel.setState(state);
            editorModel.firePropertyChanged();
            editorDialog.setTitle(task == null ? "Add task" : "Edit task");
            editorDialog.setLocationRelativeTo(frame);
            editorDialog.setVisible(true);
        } catch (RuntimeException ex) { showError("Unable to open task editor."); }
    }

    private void showError(String error) {
        boardModel.setError(error);
        boardModel.firePropertyChanged();
        if (!BoardView.VIEW_NAME.equals(views.getCurrentViewName())) {
            JOptionPane.showMessageDialog(frame, error);
        }
    }

    private static SearchStickerDataAccessInterface stickerSearch() {
        return new CachingStickerDataAccessObject(new CombinedStickerDataAccessObject(List.of(
                new PixabayStickerDataAccessObject(System.getenv("PIXABAY_API_KEY")),
                new GiphyStickerDataAccessObject(System.getenv("GIPHY_API_KEY")))));
    }

    /** Bridges the existing Create Board port to Firebase without altering the shared DAO. */
    private final class CreationStorage implements CreateBoardDataAccessInterface {
        private final HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
        @Override public boolean userExists(String name) { return users.existsByUsername(name); }
        @Override public void saveBoard(Board board) { boards.saveBoard(board); }
        @Override public void saveInvitation(Invitation invitation) {
            String key = Base64.getUrlEncoder().withoutPadding().encodeToString(
                    invitation.getInviteeUsername().getBytes(StandardCharsets.UTF_8));
            String body = "{\"boardId\":" + quote(invitation.getBoardId()) + ",\"inviteeUsername\":"
                    + quote(invitation.getInviteeUsername()) + ",\"permission\":" + quote(invitation.getPermission().name()) + "}";
            HttpRequest request = HttpRequest.newBuilder(URI.create(dbUrl.strip().replaceAll("(?U)[\\s/]+$", "") + "/invitations/"
                    + invitation.getBoardId() + "/" + key + ".json"))
                    .timeout(Duration.ofSeconds(15)).header("Content-Type", "application/json")
                    .PUT(HttpRequest.BodyPublishers.ofString(body)).build();
            try {
                int status = client.send(request, HttpResponse.BodyHandlers.discarding()).statusCode();
                if (status < 200 || status >= 300) throw new DataAccessException("Invitation save failed: " + status);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt(); throw new DataAccessException("Invitation save interrupted", ex);
            } catch (java.io.IOException ex) { throw new DataAccessException("Invitation save failed", ex); }
        }
    }

    private static String quote(String value) {
        StringBuilder result = new StringBuilder("\"");
        for (char c : value.toCharArray()) {
            if (c == '"' || c == '\\') result.append('\\').append(c);
            else if (c < 32) result.append(String.format("\\u%04x", (int) c));
            else result.append(c);
        }
        return result.append('"').toString();
    }
}
