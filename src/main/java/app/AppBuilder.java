package app;

import entity.Board;
import entity.PlacedStickerFactory;
import entity.Task;
import entity.TaskFactory;
import interface_adapter.ViewManagerModel;
import interface_adapter.add_sticker.AddStickerController;
import interface_adapter.add_sticker.AddStickerPresenter;
import interface_adapter.add_task.AddTaskController;
import interface_adapter.add_task.AddTaskPresenter;
import interface_adapter.board.BoardViewModel;
import interface_adapter.edit_task.EditTaskController;
import interface_adapter.edit_task.EditTaskPresenter;
import interface_adapter.edit_task.EditTaskState;
import interface_adapter.edit_task.EditTaskViewModel;
import interface_adapter.filter_tasks_by_status.FilterTasksController;
import interface_adapter.filter_tasks_by_status.FilterTasksPresenter;
import interface_adapter.remove_sticker.RemoveStickerController;
import interface_adapter.remove_sticker.RemoveStickerPresenter;
import interface_adapter.search_sticker.SearchStickerController;
import interface_adapter.search_sticker.SearchStickerPresenter;
import interface_adapter.search_sticker.SearchStickerViewModel;
import interface_adapter.view_completion_count.ViewCompletionCountController;
import interface_adapter.view_completion_count.ViewCompletionCountPresenter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JDialog;
import javax.swing.JFrame;
import use_case.DataAccessException;
import use_case.add_sticker.AddStickerDataAccessInterface;
import use_case.add_sticker.AddStickerInteractor;
import use_case.add_task.AddTaskDataAccessInterface;
import use_case.add_task.AddTaskInteractor;
import use_case.edit_task.EditTaskDataAccessInterface;
import use_case.edit_task.EditTaskInteractor;
import use_case.filter_tasks_by_status.FilterTasksDataAccessInterface;
import use_case.filter_tasks_by_status.FilterTasksInteractor;
import use_case.load_dashboard.LoadDashboardDataAccessInterface;
import use_case.remove_sticker.RemoveStickerDataAccessInterface;
import use_case.remove_sticker.RemoveStickerInteractor;
import use_case.search_sticker.SearchStickerDataAccessInterface;
import use_case.search_sticker.SearchStickerInteractor;
import use_case.view_completion_count.ViewCompletionCountDataAccessInterface;
import use_case.view_completion_count.ViewCompletionCountInteractor;
import view.BoardView;
import view.CompletionCountPanel;
import view.EditTaskView;
import view.FilterTasksPanel;
import view.ShopDialog;
import view.StarsShopBar;
import view.StickerLayer;
import view.StickerPanel;
import view.TaskListsPanel;
import view.ViewManager;

/**
 * Builds the app: each use case's data access, interactor, presenter, controller and view,
 * all put in one window. Every screen is added to the ViewManager, which switches between
 * them when a presenter changes the ViewManagerModel.
 *
 * <p>For now the app starts on the user's first board. Dashboard navigation, log in and
 * complete task get added here once their pieces are merged.
 */
public class AppBuilder {
    private static final int WIDTH = 1100;
    private static final int HEIGHT = 720;
    private static final int EDITOR_WIDTH = 520;
    private static final int EDITOR_HEIGHT = 640;

    private final String username;
    private final JFrame frame = new JFrame("DoGether");

    // Data access: one object, seen only through the interface each use case asks for.
    private final FilterTasksDataAccessInterface filterData;
    private final ViewCompletionCountDataAccessInterface countData;
    private final AddTaskDataAccessInterface addTaskData;
    private final EditTaskDataAccessInterface editTaskData;
    private final AddStickerDataAccessInterface addStickerData;
    private final RemoveStickerDataAccessInterface removeStickerData;
    private final LoadDashboardDataAccessInterface boardList;
    private final SearchStickerDataAccessInterface stickerSearch;

    // View models shared between presenters and views.
    private final ViewManagerModel viewManagerModel = new ViewManagerModel();
    private final ViewManager viewManager = new ViewManager(viewManagerModel);
    private final BoardViewModel boardViewModel = new BoardViewModel();
    private final EditTaskViewModel editTaskViewModel = new EditTaskViewModel();
    private final SearchStickerViewModel searchViewModel = new SearchStickerViewModel();

    private BoardView boardView;
    private EditTaskView taskEditor;
    private JDialog editorDialog;
    private String currentBoardId;

    /**
     * Creates the builder. The board storage can be Firebase or in memory, as long as it
     * implements every data access interface the board's use cases need.
     *
     * @param boards where boards are loaded from and saved to
     * @param stickerSearch where sticker search results come from
     * @param username the user the app is opened for (fixed until log in is connected)
     * @param <T> the board storage class
     */
    public <T extends FilterTasksDataAccessInterface & ViewCompletionCountDataAccessInterface
            & AddTaskDataAccessInterface & EditTaskDataAccessInterface & AddStickerDataAccessInterface
            & RemoveStickerDataAccessInterface & LoadDashboardDataAccessInterface> AppBuilder(
            T boards, SearchStickerDataAccessInterface stickerSearch, String username) {
        this.filterData = boards;
        this.countData = boards;
        this.addTaskData = boards;
        this.editTaskData = boards;
        this.addStickerData = boards;
        this.removeStickerData = boards;
        this.boardList = boards;
        this.stickerSearch = stickerSearch;
        this.username = username;
    }

    /**
     * Adds the board screen with everything on it: the progress bar, the filter, the task
     * lists, the stickers and sticker shop, and the task editor for adding and editing tasks.
     *
     * @return this builder
     */
    public AppBuilder addBoardView() {
        final StickerLayer stickerLayer = buildStickerLayer();
        final ShopDialog shop = new ShopDialog(frame, buildStickerPanel(), stickerLayer);
        editorDialog = buildTaskEditor();

        boardView = new BoardView(boardViewModel, new StarsShopBar(shop),
                new CompletionCountPanel(boardViewModel, new ViewCompletionCountController(
                        new ViewCompletionCountInteractor(countData,
                                new ViewCompletionCountPresenter(boardViewModel)))),
                new FilterTasksPanel(boardViewModel, new FilterTasksController(
                        new FilterTasksInteractor(new FilterTasksPresenter(boardViewModel), filterData))),
                new TaskListsPanel(boardViewModel), stickerLayer,
                () -> openTaskEditor(null));
        boardView.setCurrentUsername(username);
        boardView.setTaskClickListener(this::openTaskEditor);

        // When the task editor saves, its presenter switches back to the board:
        // close the editor and reload the board so the change shows. Only while the
        // editor is open, so opening the board itself doesn't load it twice.
        viewManagerModel.addPropertyChangeListener(event -> {
            if (BoardView.VIEW_NAME.equals(viewManagerModel.getActiveViewName()) && editorDialog.isVisible()) {
                editorDialog.setVisible(false);
                reloadBoard();
            }
        });

        viewManager.addView(boardView, BoardView.VIEW_NAME);
        return this;
    }

    /**
     * Opens the user's first board and puts every added screen in the window.
     *
     * @return the window, ready to show
     * @throws IllegalStateException if no screen was added
     */
    public JFrame build() {
        if (boardView == null) {
            throw new IllegalStateException("Add a screen before building the app.");
        }
        openFirstBoard();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setContentPane(viewManager.getViews());
        frame.setSize(WIDTH, HEIGHT);
        frame.setLocationRelativeTo(null);
        return frame;
    }

    /**
     * Loads the user's boards and shows the first one, or an error if there are none
     * or they can't be loaded.
     */
    void openFirstBoard() {
        final List<Board> boards;
        try {
            boards = boardList.getBoardsForUser(username);
        } catch (DataAccessException ex) {
            showError("Couldn't load your boards. Try again.");
            return;
        }
        if (boards.isEmpty()) {
            showError("You don't have any boards yet.");
            return;
        }
        currentBoardId = boards.get(0).getId();
        reloadBoard();
        viewManagerModel.setActiveViewName(BoardView.VIEW_NAME);
        viewManagerModel.firePropertyChanged();
    }

    /**
     * Opens the task editor. With no task id it starts blank ("Add Task"); with a task id
     * it loads that task, which puts the editor in "Edit Task" mode.
     *
     * @param taskId the task to edit, or null to add a new task
     */
    void openTaskEditor(String taskId) {
        final EditTaskState state = new EditTaskState();
        Task task = null;
        if (taskId != null && currentBoardId != null) {
            try {
                task = filterData.getBoard(currentBoardId).getTask(taskId);
            } catch (DataAccessException ex) {
                showError("Couldn't load the task. Try again.");
                return;
            }
        }
        if (task == null) {
            editorDialog.setTitle("Add a task");
        } else {
            state.setTaskId(task.getId());
            state.setName(task.getName());
            state.setDescription(task.getDescription());
            state.setDeadline(task.getDeadline());
            state.setColour(task.getColour());
            state.setAssignees(new ArrayList<>(task.getAssignees()));
            state.setStatus(task.getStatus());
            editorDialog.setTitle("Edit task");
        }
        editTaskViewModel.setState(state);
        editTaskViewModel.firePropertyChanged();
        editorDialog.setVisible(true);
    }

    BoardViewModel getBoardViewModel() {
        return boardViewModel;
    }

    EditTaskViewModel getEditTaskViewModel() {
        return editTaskViewModel;
    }

    ViewManager getViewManager() {
        return viewManager;
    }

    JDialog getEditorDialog() {
        return editorDialog;
    }

    private void reloadBoard() {
        if (currentBoardId == null) {
            return;
        }
        final Board board;
        try {
            board = filterData.getBoard(currentBoardId);
        } catch (DataAccessException ex) {
            showError("Couldn't load the board. Try again.");
            return;
        }
        if (board == null) {
            showError("Board not found.");
            return;
        }
        BoardLoader.openBoard(board, boardViewModel);
        taskEditor.setEditorContext(username, board.getId(), board.getMembers().keySet());
        boardView.refresh();
    }

    private void showError(String message) {
        boardViewModel.setError(message);
        boardViewModel.firePropertyChanged();
    }

    private StickerLayer buildStickerLayer() {
        final StickerLayer stickerLayer = new StickerLayer(boardViewModel, new AddStickerController(
                new AddStickerInteractor(addStickerData, new AddStickerPresenter(boardViewModel),
                        new PlacedStickerFactory())), () -> username);
        stickerLayer.setRemoveStickerController(new RemoveStickerController(
                new RemoveStickerInteractor(removeStickerData, new RemoveStickerPresenter(boardViewModel))));
        return stickerLayer;
    }

    private StickerPanel buildStickerPanel() {
        return new StickerPanel(searchViewModel, new SearchStickerController(
                new SearchStickerInteractor(stickerSearch, new SearchStickerPresenter(searchViewModel))));
    }

    private JDialog buildTaskEditor() {
        taskEditor = new EditTaskView(editTaskViewModel,
                new AddTaskController(new AddTaskInteractor(addTaskData,
                        new AddTaskPresenter(editTaskViewModel, boardViewModel, viewManagerModel),
                        new TaskFactory())),
                new EditTaskController(new EditTaskInteractor(editTaskData,
                        new EditTaskPresenter(editTaskViewModel, boardViewModel, viewManagerModel))));
        final JDialog dialog = new JDialog(frame, "Add a task", true);
        dialog.setContentPane(taskEditor);
        dialog.setSize(EDITOR_WIDTH, EDITOR_HEIGHT);
        dialog.setLocationRelativeTo(frame);
        return dialog;
    }
}
