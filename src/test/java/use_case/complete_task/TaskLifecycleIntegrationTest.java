package use_case.complete_task;

import data_access.InMemoryBoardDataAccessObject;
import entity.Board;
import entity.Permission;
import entity.TaskFactory;
import entity.TaskStatus;
import interface_adapter.ViewManagerModel;
import interface_adapter.add_task.AddTaskController;
import interface_adapter.add_task.AddTaskPresenter;
import interface_adapter.board.BoardViewModel;
import interface_adapter.complete_task.CompleteTaskController;
import interface_adapter.complete_task.CompleteTaskPresenter;
import interface_adapter.edit_task.EditTaskController;
import interface_adapter.edit_task.EditTaskPresenter;
import interface_adapter.edit_task.EditTaskViewModel;
import java.util.List;
import org.junit.jupiter.api.Test;
import use_case.add_task.AddTaskDataAccessInterface;
import use_case.add_task.AddTaskInteractor;
import use_case.edit_task.EditTaskInteractor;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Exercises task creation, editing and completion through real controllers. */
class TaskLifecycleIntegrationTest {
    @Test
    void createEditAndComplete() {
        TestDAO dao = new TestDAO();
        Board board = new Board("b", "Board", "alice");
        board.addMember("bob", Permission.VIEW);
        dao.saveBoard(board);
        BoardViewModel model = new BoardViewModel();
        EditTaskViewModel editor = new EditTaskViewModel();
        ViewManagerModel manager = new ViewManagerModel();
        AddTaskController add = new AddTaskController(new AddTaskInteractor(dao,
                new AddTaskPresenter(editor, model, manager), new TaskFactory()));
        EditTaskController edit = new EditTaskController(new EditTaskInteractor(dao,
                new EditTaskPresenter(editor, model, manager)));
        CompleteTaskController complete = new CompleteTaskController(new CompleteTaskInteractor(dao,
                new CompleteTaskPresenter(model)));
        add.execute("alice", "b", "Original", "", null, "#123456", List.of("alice"));
        String id = dao.getBoard("b").getTasks().get(0).getId();
        edit.execute("alice", "b", id, "Edited", "Updated", null, "#654321",
                List.of("alice", "bob"), TaskStatus.IN_PROGRESS);
        assertEquals("Edited", dao.getBoard("b").getTask(id).getName());
        complete.execute("alice", "b", id);
        complete.execute("bob", "b", id);
        assertEquals(1, dao.getBoard("b").getTasks().size());
        assertEquals(TaskStatus.DONE, dao.getBoard("b").getTask(id).getStatus());
        assertEquals(id, model.getState().getLastCompletedTaskId());
        assertTrue(model.getState().isLastTaskFullyComplete());
    }

    private static final class TestDAO extends InMemoryBoardDataAccessObject
            implements AddTaskDataAccessInterface { }
}
