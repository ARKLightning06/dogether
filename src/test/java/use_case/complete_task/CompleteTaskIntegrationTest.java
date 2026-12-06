package use_case.complete_task;

import data_access.InMemoryBoardDataAccessObject;
import entity.Board;
import entity.Permission;
import entity.Task;
import entity.TaskStatus;
import interface_adapter.board.BoardViewModel;
import interface_adapter.complete_task.CompleteTaskController;
import interface_adapter.complete_task.CompleteTaskPresenter;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Exercises the real Complete Task architecture with in-memory persistence. */
class CompleteTaskIntegrationTest {
    private InMemoryBoardDataAccessObject dao;
    private BoardViewModel model;
    private CompleteTaskController controller;

    @BeforeEach
    void setUp() {
        dao = new InMemoryBoardDataAccessObject();
        Board board = new Board("b", "Board", "alice");
        board.addMember("bob", Permission.VIEW);
        board.addTask(new Task("t", "Task", "", null, "#123456", List.of("alice", "bob")));
        dao.saveBoard(board);
        model = new BoardViewModel();
        model.getState().setTaskIds(List.of("t"));
        model.getState().setTaskStatuses(List.of(TaskStatus.TO_DO));
        controller = new CompleteTaskController(new CompleteTaskInteractor(dao, new CompleteTaskPresenter(model)));
    }

    @Test
    void twoMembersCompleteTask() {
        controller.execute("alice", "b", "t");
        assertEquals(1, model.getState().getLastTaskCompletedCount());
        assertFalse(model.getState().isLastTaskFullyComplete());
        assertEquals(List.of(TaskStatus.IN_PROGRESS), model.getState().getTaskStatuses());
        controller.execute("bob", "b", "t");
        assertEquals(TaskStatus.DONE, dao.getBoard("b").getTask("t").getStatus());
        assertEquals(2, model.getState().getLastTaskCompletedCount());
        assertTrue(model.getState().isLastTaskFullyComplete());
        assertEquals(List.of(TaskStatus.DONE), model.getState().getTaskStatuses());
    }

    @Test
    void duplicateDoesNotChangeStorage() {
        controller.execute("alice", "b", "t");
        Board saved = dao.getBoard("b");
        controller.execute("alice", "b", "t");
        assertSame(saved, dao.getBoard("b"));
        assertEquals(1, saved.getTask("t").getCompletedBy().size());
        assertFalse(model.getState().getError().isBlank());
        assertNull(model.getState().getLastCompletedTaskId());
    }
}
