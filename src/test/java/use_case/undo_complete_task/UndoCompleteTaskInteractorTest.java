package use_case.undo_complete_task;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entity.Board;
import entity.Permission;
import entity.Task;
import entity.TaskStatus;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests that a member can take back their completion, and that a failed
 * undo leaves the saved board alone.
 */
class UndoCompleteTaskInteractorTest {
    private RecordingDao dao;
    private RecordingPresenter presenter;
    private UndoCompleteTaskInteractor interactor;
    private Board original;

    @BeforeEach
    void setUp() {
        original = new Board("b", "Board", "alice");
        original.addMember("bob", Permission.VIEW);
        original.addMember("charlie", Permission.EDIT);
        original.addTask(new Task("t", "Task", "", null, "#123456", List.of("alice", "bob")));
        dao = new RecordingDao(original);
        presenter = new RecordingPresenter();
        interactor = new UndoCompleteTaskInteractor(dao, presenter);
    }

    private void undo(String username) {
        interactor.execute(new UndoCompleteTaskInputData(username, "b", "t"));
    }

    private void assertFailure() {
        assertNotNull(presenter.error);
        assertNull(presenter.output);
        assertEquals(0, dao.saves);
    }

    @Test
    void undoingYourPartTakesYouOffTheCompletedList() {
        original.getTask("t").markCompleteBy("alice");

        undo("alice");

        assertTrue(dao.board.getTask("t").getCompletedBy().isEmpty());
        assertEquals("t", presenter.output.getTaskId());
        assertEquals(1, dao.saves);
    }

    @Test
    void undoingADoneTaskMovesItBackToInProgress() {
        original.getTask("t").markCompleteBy("alice");
        original.getTask("t").markCompleteBy("bob");

        undo("bob");

        assertEquals(TaskStatus.IN_PROGRESS, dao.board.getTask("t").getStatus());
        assertEquals(TaskStatus.IN_PROGRESS, presenter.output.getStatus());
        assertEquals(Set.of("alice"), dao.board.getTask("t").getCompletedBy());
    }

    @Test
    void theLoadedBoardIsNotChanged() {
        original.getTask("t").markCompleteBy("alice");

        undo("alice");

        assertEquals(Set.of("alice"), original.getTask("t").getCompletedBy());
    }

    @Test
    void cantUndoWhatYouHaventCompleted() {
        undo("alice");
        assertFailure();
        assertEquals("User has not completed this task.", presenter.error);
    }

    @Test
    void cantUndoATaskYouArentAssignedTo() {
        undo("charlie");
        assertFailure();
    }

    @Test
    void nonMemberRejected() {
        undo("outsider");
        assertFailure();
        assertEquals("You are not a member of this board.", presenter.error);
    }

    @Test
    void missingBoardRejected() {
        dao.board = null;
        undo("alice");
        assertFailure();
        assertEquals("Board not found.", presenter.error);
    }

    @Test
    void missingTaskRejected() {
        interactor.execute(new UndoCompleteTaskInputData("alice", "b", "missing"));
        assertFailure();
        assertEquals("Task not found.", presenter.error);
    }

    @Test
    void missingInputRejected() {
        interactor.execute(null);
        assertFailure();
        interactor.execute(new UndoCompleteTaskInputData(" ", "b", "t"));
        assertFailure();
    }

    @Test
    void loadFailureShowsAnError() {
        dao.failLoad = true;
        undo("alice");
        assertFailure();
        assertEquals("Unable to load the board.", presenter.error);
    }

    @Test
    void saveFailureKeepsTheCompletion() {
        original.getTask("t").markCompleteBy("alice");
        dao.failSave = true;

        undo("alice");

        assertFailure();
        assertEquals("Unable to save the undo.", presenter.error);
        assertTrue(original.getTask("t").isCompletedBy("alice"));
    }

    private static final class RecordingDao implements UndoCompleteTaskDataAccessInterface {
        private Board board;
        private boolean failLoad;
        private boolean failSave;
        private int saves;

        RecordingDao(Board board) {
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

    private static final class RecordingPresenter implements UndoCompleteTaskOutputBoundary {
        private UndoCompleteTaskOutputData output;
        private String error;

        @Override
        public void prepareSuccessView(UndoCompleteTaskOutputData outputData) {
            output = outputData;
            error = null;
        }

        @Override
        public void prepareFailView(String message) {
            error = message;
            output = null;
        }
    }
}
