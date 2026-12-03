package app;

import data_access.CachingStickerDataAccessObject;
import data_access.CombinedStickerDataAccessObject;
import data_access.GiphyStickerDataAccessObject;
import data_access.InMemoryBoardDataAccessObject;
import data_access.PixabayStickerDataAccessObject;
import entity.Board;
import entity.PlacedStickerFactory;
import entity.Permission;
import entity.Task;
import entity.TaskFactory;
import entity.TaskStatus;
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
import interface_adapter.search_sticker.SearchStickerController;
import interface_adapter.search_sticker.SearchStickerPresenter;
import interface_adapter.search_sticker.SearchStickerViewModel;
import interface_adapter.view_completion_count.ViewCompletionCountController;
import interface_adapter.view_completion_count.ViewCompletionCountPresenter;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import use_case.add_sticker.AddStickerInteractor;
import use_case.add_task.AddTaskInteractor;
import use_case.edit_task.EditTaskInteractor;
import use_case.filter_tasks_by_status.FilterTasksInteractor;
import use_case.search_sticker.SearchStickerInteractor;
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

/**
 * Opens the board view on a sample board kept in memory, so it can be shown
 * before log in, the dashboard and Open board are connected.
 * Everything except sticker search works offline. Sticker search needs the
 * GIPHY_API_KEY and PIXABAY_API_KEY environment variables.
 */
public final class BoardViewDemo {
    private static final String USER = "mavi";
    private static final String BOARD_ID = "demo-board";

    // Data: one sample board saved in memory instead of Firebase.
    private final InMemoryBoardDataAccessObject boards = new InMemoryBoardDataAccessObject();

    // View models shared between presenters and views.
    private final BoardViewModel boardViewModel = new BoardViewModel();
    private final EditTaskViewModel editTaskViewModel = new EditTaskViewModel();
    private final ViewManagerModel viewManagerModel = new ViewManagerModel();
    private final SearchStickerViewModel searchViewModel = new SearchStickerViewModel();

    // Use cases:
    private final FilterTasksController filterController = new FilterTasksController(
            new FilterTasksInteractor(new FilterTasksPresenter(boardViewModel), boards));
    private final ViewCompletionCountController countController = new ViewCompletionCountController(
            new ViewCompletionCountInteractor(boards, new ViewCompletionCountPresenter(boardViewModel)));
    private final AddStickerController addStickerController = new AddStickerController(
            new AddStickerInteractor(boards, new AddStickerPresenter(boardViewModel),
                    new PlacedStickerFactory()));
    private final AddTaskController addTaskController = new AddTaskController(
            new AddTaskInteractor(boards,
                    new AddTaskPresenter(editTaskViewModel, boardViewModel, viewManagerModel),
                    new TaskFactory()));
    private final EditTaskController editTaskController = new EditTaskController(
            new EditTaskInteractor(boards,
                    new EditTaskPresenter(editTaskViewModel, boardViewModel, viewManagerModel)));
    private final SearchStickerController searchController = new SearchStickerController(
            new SearchStickerInteractor(new CachingStickerDataAccessObject(
                    new CombinedStickerDataAccessObject(List.of(
                            new PixabayStickerDataAccessObject(System.getenv("PIXABAY_API_KEY")),
                            new GiphyStickerDataAccessObject(System.getenv("GIPHY_API_KEY"))))),
                    new SearchStickerPresenter(searchViewModel)));

    private BoardViewDemo() {
        boards.saveBoard(sampleBoard());
    }

    /**
     * Builds every use case the board view needs and opens it.
     *
     * @param args not used
     */
    public static void main(String[] args) {
        final BoardViewDemo demo = new BoardViewDemo();
        SwingUtilities.invokeLater(demo::openWindow);
    }

    private void openWindow() {
        final JFrame frame = new JFrame("DoGether");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Views. The sticker layer also receives the sticker picked in the shop.
        final StickerLayer stickerLayer = new StickerLayer(boardViewModel, addStickerController, () -> USER);
        final ShopDialog shop = new ShopDialog(frame,
                new StickerPanel(searchViewModel, searchController), stickerLayer);
        final JDialog editorDialog = buildTaskEditor(frame);

        final BoardView boardView = new BoardView(boardViewModel, new StarsShopBar(shop),
                new CompletionCountPanel(boardViewModel, countController),
                new FilterTasksPanel(boardViewModel, filterController),
                new TaskListsPanel(boardViewModel), stickerLayer,
                () -> openTaskEditor(editorDialog, null));
        boardView.setCurrentUsername(USER);
        // Clicking a task opens the same editor, filled in with that task.
        boardView.setTaskClickListener(taskId -> openTaskEditor(editorDialog, taskId));

        // When the task editor saves, its presenter switches back to the board:
        // close the editor and reload the board so the new task shows in its list.
        viewManagerModel.addPropertyChangeListener(event -> {
            if (BoardView.VIEW_NAME.equals(viewManagerModel.getActiveViewName())) {
                editorDialog.setVisible(false);
                openBoard(boards.getBoard(BOARD_ID), boardViewModel);
                boardView.refresh();
            }
        });

        openBoard(boards.getBoard(BOARD_ID), boardViewModel);
        boardView.refresh();

        frame.setContentPane(boardView);
        frame.setSize(1100, 720);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    /**
     * Opens Mostafa's task editor. With no task id it starts blank ("Add Task");
     * with a task id it loads that task, which puts the editor in "Edit Task" mode.
     *
     * @param dialog the popup the editor lives in
     * @param taskId the task to edit, or null to add a new task
     */
    private void openTaskEditor(JDialog dialog, String taskId) {
        final EditTaskState state = new EditTaskState();
        final Task task;
        if (taskId == null) {
            task = null;
        } else {
            task = boards.getBoard(BOARD_ID).getTask(taskId);
        }
        if (task == null) {
            dialog.setTitle("Add a task");
        } else {
            state.setTaskId(task.getId());
            state.setName(task.getName());
            state.setDescription(task.getDescription());
            state.setDeadline(task.getDeadline());
            state.setColour(task.getColour());
            state.setAssignees(new ArrayList<>(task.getAssignees()));
            state.setStatus(task.getStatus());
            dialog.setTitle("Edit task");
        }
        editTaskViewModel.setState(state);
        editTaskViewModel.firePropertyChanged();
        dialog.setVisible(true);
    }

    private JDialog buildTaskEditor(JFrame frame) {
        // Mostafa's task editor, opened in a popup by "+ Add task".
        final EditTaskView editor = new EditTaskView(editTaskViewModel, addTaskController, editTaskController);
        editor.setEditorContext(USER, BOARD_ID, List.of(USER, "andrew", "marina"));
        final JDialog dialog = new JDialog(frame, "Add a task", true);
        dialog.setContentPane(editor);
        dialog.setSize(520, 640);
        dialog.setLocationRelativeTo(frame);
        return dialog;
    }

    /**
     * Stands in for Vida's Open board presenter until it exists: copies the board
     * into BoardViewModel the way the board view expects. A task with one assignee
     * goes in that person's list, and a task with several goes in "Shared".
     *
     * @param board the board to show
     * @param viewModel the board view model to fill
     */
    static void openBoard(Board board, BoardViewModel viewModel) {
        final List<String> ids = new ArrayList<>();
        final List<String> names = new ArrayList<>();
        final List<String> lists = new ArrayList<>();
        final List<LocalDate> deadlines = new ArrayList<>();
        final List<TaskStatus> statuses = new ArrayList<>();
        final List<List<String>> assignees = new ArrayList<>();
        for (Task task : board.getTasks()) {
            ids.add(task.getId());
            names.add(task.getName());
            if (task.getAssignees().size() == 1) {
                lists.add(task.getAssignees().get(0) + "'s list");
            } else {
                lists.add("Shared");
            }
            deadlines.add(task.getDeadline());
            statuses.add(task.getStatus());
            assignees.add(task.getAssignees());
        }
        viewModel.setBoardId(board.getId());
        viewModel.setTitle(board.getTitle());
        viewModel.setTaskIds(ids);
        viewModel.setTaskNames(names);
        viewModel.setTaskListNames(lists);
        viewModel.setTaskDeadlines(deadlines);
        viewModel.setTaskStatuses(statuses);
        viewModel.setTaskAssignees(assignees);
        viewModel.setMembers(board.getMembers());
        viewModel.setStars(starsLeft(board));
        viewModel.firePropertyChanged();
    }

    /**
     * Works out the board's stars the same way the sticker use cases do:
     * one star per finished task (status DONE), minus one per sticker placed.
     *
     * @param board the board
     * @return the stars left to spend, never below 0
     */
    static int starsLeft(Board board) {
        int done = 0;
        for (Task task : board.getTasks()) {
            if (task.getStatus() == TaskStatus.DONE) {
                done++;
            }
        }
        return Math.max(0, done - board.getStickers().size());
    }

    private static Board sampleBoard() {
        final Board board = new Board(BOARD_ID, "CSC207 Study Group", USER);
        board.addMember(USER, Permission.EDIT);
        board.addMember("andrew", Permission.EDIT);
        board.addMember("marina", Permission.EDIT);

        final TaskFactory tasks = new TaskFactory();
        final LocalDate today = LocalDate.now();
        final Task readme = tasks.create("Finish README", "Use cases section", today.plusDays(1),
                "#F9D5E2", List.of(USER, "andrew", "marina"));
        final Task uml = tasks.create("Update UML diagram", "", today.plusDays(2), "#D3E6F9", List.of("andrew"));
        final Task filterTests = tasks.create("Write filter tests", "", today.plusDays(3), "#C9EEDD", List.of(USER));
        final Task buildTask = tasks.create("Build board view", "", today.plusDays(4), "#DEDAFB", List.of(USER));
        final Task stickers = tasks.create("Pick sticker packs", "", today.plusDays(5), "#FBE3B2", List.of("marina"));
        final Task room = tasks.create("Book study room", "", today, "#FBE3B2", List.of(USER, "andrew"));
        for (Task task : List.of(readme, uml, filterTests, buildTask, stickers, room)) {
            board.addTask(task);
        }
        filterTests.markCompleteBy(USER);
        room.markCompleteBy(USER);
        room.markCompleteBy("andrew");
        buildTask.update(buildTask.getName(), buildTask.getDescription(), buildTask.getDeadline(),
                buildTask.getColour(), buildTask.getAssignees(), TaskStatus.IN_PROGRESS);
        return board;
    }
}
