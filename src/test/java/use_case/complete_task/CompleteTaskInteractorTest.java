package use_case.complete_task;

import entity.Board;
import entity.Permission;
import entity.Task;
import entity.TaskStatus;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tests completion rules and persistence failure safety. */
class CompleteTaskInteractorTest {
    private RecordingDAO dao;
    private RecordingPresenter presenter;
    private CompleteTaskInteractor interactor;
    private Board original;

    @BeforeEach
    void setUp() {
        original = new Board("b", "Board", "alice");
        original.addMember("bob", Permission.VIEW);
        original.addMember("charlie", Permission.EDIT);
        original.addTask(new Task("t", "Task", "", null, "#123456", List.of("alice", "bob")));
        original.addTask(new Task("other", "Other", "", null, "#123456", List.of()));
        dao = new RecordingDAO(original);
        presenter = new RecordingPresenter();
        interactor = new CompleteTaskInteractor(dao, presenter);
    }

    private void execute(String username) {
        interactor.execute(new CompleteTaskInputData(username, "b", "t"));
    }

    private void assertFailure() {
        assertNotNull(presenter.error);
        assertNull(presenter.output);
        assertEquals(0, dao.saves);
        assertTrue(original.getTask("t").getCompletedBy().isEmpty());
    }

    @Test
    void partialCompletion() {
        execute("alice");
        assertEquals(Set.of("alice"), dao.board.getTask("t").getCompletedBy());
        assertEquals("t", presenter.output.getTaskId());
        assertEquals(1, presenter.output.getCompletedCount());
        assertEquals(2, presenter.output.getAssignedCount());
        assertFalse(presenter.output.isFullyComplete());
        assertEquals(1, dao.saves);
        assertTrue(original.getTask("t").getCompletedBy().isEmpty());
    }

    @Test
    void viewMemberCanComplete() {
        execute("bob");
        assertTrue(dao.board.getTask("t").isCompletedBy("bob"));
        assertNull(presenter.error);
    }

    @Test
    void lastAssigneeCompletesTask() {
        original.getTask("t").markCompleteBy("alice");
        execute("bob");
        assertTrue(presenter.output.isFullyComplete());
        assertEquals(2, presenter.output.getCompletedCount());
        assertEquals(TaskStatus.DONE, dao.board.getTask("t").getStatus());
    }

    @Test
    void duplicateRejected() {
        original.getTask("t").markCompleteBy("alice");
        execute("alice");
        assertNotNull(presenter.error);
        assertNull(presenter.output);
        assertEquals(0, dao.saves);
        assertEquals(Set.of("alice"), original.getTask("t").getCompletedBy());
    }

    @Test
    void unassignedMemberRejected() {
        execute("charlie");
        assertFailure();
    }

    @Test
    void nonMemberRejected() {
        execute("outsider");
        assertFailure();
    }

    @Test
    void emptyAssignmentRejected() {
        interactor.execute(new CompleteTaskInputData("alice", "b", "other"));
        assertFailure();
    }

    @Test
    void missingBoardRejected() {
        dao.board = null;
        execute("alice");
        assertFailure();
    }

    @Test
    void missingTaskRejected() {
        interactor.execute(new CompleteTaskInputData("alice", "b", "missing"));
        assertFailure();
    }

    @Test
    void nullInputRejected() {
        interactor.execute(null);
        assertFailure();
    }

    @Test
    void nullUsernameRejected() {
        execute(null);
        assertFailure();
    }

    @Test
    void blankBoardRejected() {
        interactor.execute(new CompleteTaskInputData("alice", " ", "t"));
        assertFailure();
    }

    @Test
    void nullTaskIdRejected() {
        interactor.execute(new CompleteTaskInputData("alice", "b", null));
        assertFailure();
    }

    @Test
    void loadFailure() {
        dao.failLoad = true;
        execute("alice");
        assertFailure();
    }

    @Test
    void saveFailurePreservesOriginal() {
        dao.failSave = true;
        execute("alice");
        assertFailure();
        assertSame(original, dao.board);
        assertEquals(TaskStatus.TO_DO, original.getTask("t").getStatus());
    }

    @Test
    void retryAfterFailure() {
        dao.failSave = true;
        execute("alice");
        assertFailure();
        dao.failSave = false;
        presenter.error = null;
        execute("alice");
        assertEquals(1, dao.saves);
        assertEquals(Set.of("alice"), dao.board.getTask("t").getCompletedBy());
    }

    @Test
    void preservesOtherTaskAndMembers() {
        execute("alice");
        assertEquals(original.getMembers(), dao.board.getMembers());
        assertEquals(2, dao.board.getTasks().size());
        assertEquals("Other", dao.board.getTask("other").getName());
        assertTrue(dao.board.getTask("other").getCompletedBy().isEmpty());
    }

    private static final class RecordingDAO implements CompleteTaskDataAccessInterface {
        private Board board;
        private boolean failLoad;
        private boolean failSave;
        private int saves;

        RecordingDAO(Board board) {
            this.board = board;
        }

        @Override
        public Board getBoard(String boardId) {
            if (failLoad) {
                throw new RuntimeException("load failed");
            }
            return board;
        }

        @Override
        public void saveBoard(Board updated) {
            if (failSave) {
                throw new RuntimeException("save failed");
            }
            board = updated;
            saves++;
        }
    }

    private static final class RecordingPresenter implements CompleteTaskOutputBoundary {
        private CompleteTaskOutputData output;
        private String error;

        @Override
        public void prepareSuccessView(CompleteTaskOutputData result) {
            output = result;
        }

        @Override
        public void prepareFailView(String message) {
            error = message;
        }
    }
}
