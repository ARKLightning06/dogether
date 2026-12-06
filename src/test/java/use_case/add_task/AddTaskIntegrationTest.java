package use_case.add_task;

import interface_adapter.ViewManagerModel;
import interface_adapter.board.BoardViewModel;
import interface_adapter.edit_task.EditTaskViewModel;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import data_access.InMemoryBoardDataAccessObject;
import entity.Board;
import interface_adapter.edit_task.EditTaskController;
import interface_adapter.edit_task.EditTaskPresenter;
import use_case.edit_task.EditTaskInteractor;
import entity.Permission;
import entity.Task;
import entity.TaskFactory;
import entity.TaskStatus;
import interface_adapter.add_task.AddTaskController;
import interface_adapter.add_task.AddTaskPresenter;
import java.time.LocalDate;

/** Integration tests for the Add Task use case. */
class AddTaskIntegrationTest {
    private InMemoryBoardDataAccessObject dao;
    private AddTaskController controller;
    private EditTaskViewModel editor;
    private BoardViewModel boardModel;
    private ViewManagerModel navigation;

    @BeforeEach
    void setUp() {
        Board board = new Board("board1", "Test board", "alice");
        board.addMember("bob", Permission.EDIT);
        dao = new InMemoryBoardDataAccessObject();
        dao.saveBoard(board);
        editor = new EditTaskViewModel();
        boardModel = new BoardViewModel();
        boardModel.setBoardId(board.getId());
        navigation = new ViewManagerModel();
        navigation.setActiveViewName(editor.getViewName());
        AddTaskPresenter presenter = new AddTaskPresenter(editor, boardModel, navigation);
        controller = new AddTaskController(new AddTaskInteractor(dao, presenter,
                new TaskFactory()));
    }

    @Test
    void successfulCreationUpdatesPersistenceAndViewModels() {
        LocalDate deadline = LocalDate.of(2026, 12, 5);
        editor.getState().setName("New task");
        controller.execute("alice", "board1", "New task", "Description", deadline,
                "#D4537E", List.of("bob"));
        List<Task> tasks = dao.getBoard("board1").getTasks();
        assertEquals(1, tasks.size());
        Task task = tasks.get(0);
        assertEquals("New task", task.getName());
        assertEquals("Description", task.getDescription());
        assertEquals(deadline, task.getDeadline());
        assertEquals("#D4537E", task.getColour());
        assertEquals(List.of("bob"), task.getAssignees());
        assertEquals(TaskStatus.TO_DO, task.getStatus());
        assertEquals(List.of(task.getId()), boardModel.getState().getTaskIds());
        assertEquals(List.of(task.getName()), boardModel.getState().getTaskNames());
        assertEquals(1, boardModel.getState().getTotalCount());
        assertEquals("", editor.getState().getName());
        assertEquals(boardModel.getViewName(), navigation.getActiveViewName());
    }

    @Test
    void invalidColourPreservesDraftAndKeepsEditorOpen() {
        editor.getState().setName("Draft");
        editor.getState().setColour("#GGGGGG");
        controller.execute("alice", "board1", "Draft", "", null,
                "#GGGGGG", List.of());
        assertTrue(dao.getBoard("board1").getTasks().isEmpty());
        assertTrue(boardModel.getState().getTaskIds().isEmpty());
        assertEquals("Draft", editor.getState().getName());
        assertEquals("#GGGGGG", editor.getState().getColour());
        assertEquals("Enter a valid colour.", editor.getState().getError());
        assertEquals(editor.getViewName(), navigation.getActiveViewName());
    }

    @Test
    void multipleCreationsPreservePreviouslySavedTasks() {
        controller.execute("alice", "board1", "First", "", null,
                "#FFFFFF", List.of());
        controller.execute("alice", "board1", "Second", "", null,
                "#FFFFFF", List.of("bob"));
        List<Task> tasks = dao.getBoard("board1").getTasks();
        assertEquals(2, tasks.size());
        assertEquals("First", tasks.get(0).getName());
        assertEquals("Second", tasks.get(1).getName());
        assertNotEquals(tasks.get(0).getId(), tasks.get(1).getId());
        assertEquals(List.of("First", "Second"), boardModel.getState().getTaskNames());
        assertEquals(2, boardModel.getState().getTotalCount());
    }

    @Test
    void createdTaskCanBeEditedUsingGeneratedId() {
        controller.execute("alice", "board1", "Original", "", null,
                "#FFFFFF", List.of("bob"));
        String taskId = dao.getBoard("board1").getTasks().get(0).getId();
        assertEquals(List.of(taskId), boardModel.getState().getTaskIds());

        EditTaskPresenter editPresenter = new EditTaskPresenter(editor, boardModel, navigation);
        EditTaskController editController = new EditTaskController(
                new EditTaskInteractor(dao, editPresenter));
        editor.getState().setTaskId(taskId);
        navigation.setActiveViewName(editor.getViewName());
        LocalDate deadline = LocalDate.of(2026, 12, 10);
        editController.execute("alice", "board1", taskId, "Updated", "New description",
                deadline, "#D4537E", List.of("alice", "bob"), TaskStatus.IN_PROGRESS);

        Board saved = dao.getBoard("board1");
        assertEquals(1, saved.getTasks().size());
        Task task = saved.getTask(taskId);
        assertNotNull(task);
        assertEquals("Updated", task.getName());
        assertEquals("New description", task.getDescription());
        assertEquals(deadline, task.getDeadline());
        assertEquals("#D4537E", task.getColour());
        assertEquals(List.of("alice", "bob"), task.getAssignees());
        assertEquals(TaskStatus.IN_PROGRESS, task.getStatus());
        assertEquals(List.of(taskId), boardModel.getState().getTaskIds());
        assertEquals(List.of("Updated"), boardModel.getState().getTaskNames());
        assertEquals(1, boardModel.getState().getTotalCount());
        assertEquals(boardModel.getViewName(), navigation.getActiveViewName());
    }
}
