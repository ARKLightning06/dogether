package use_case.move_task_to_list;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import entity.Board;
import entity.Permission;
import entity.Task;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests moving a task into a list, and that a failed move leaves the saved board alone.
 */
class MoveTaskToListInteractorTest {
    private RecordingDao dao;
    private RecordingPresenter presenter;
    private MoveTaskToListInteractor interactor;
    private Board original;

    @BeforeEach
    void setUp() {
        original = new Board("b", "Board", "alice");
        original.addMember("bob", Permission.VIEW);
        original.addTask(new Task("t1", "Take out bins", "", null, "#123456", List.of("alice", "bob")));
        original.addTask(new Task("t2", "Essay", "", null, "#123456", List.of("alice")));
        dao = new RecordingDao(original);
        presenter = new RecordingPresenter();
        interactor = new MoveTaskToListInteractor(dao, presenter);
    }

    private void move(String username, String taskId, String listName) {
        interactor.execute(new MoveTaskToListInputData(username, "b", taskId, listName));
    }

    private void assertFailure(String message) {
        assertEquals(message, presenter.error);
        assertNull(presenter.output);
        assertEquals(0, dao.saves);
    }

    @Test
    void movingIntoANewNameMakesANewList() {
        move("alice", "t1", "Trash");

        assertEquals("Trash", dao.board.getTask("t1").getListName());
        assertEquals("t1", presenter.output.getTaskId());
        assertEquals("Trash", presenter.output.getListName());
        assertEquals(1, dao.saves);
        assertEquals("Shared", original.getTask("t1").getListName());
    }

    @Test
    void aTaskWithOnePersonCantMoveToASharedList() {
        move("alice", "t2", "Kitchen");
        assertFailure("Only shared tasks can go in a named list. This one is in alice's list.");
    }

    @Test
    void sharedTasksCantMoveIntoSomeonesOwnList() {
        move("alice", "t1", "bob's list");
        assertFailure("Names ending in \"'s list\" are for personal lists.");
    }

    @Test
    void viewOnlyMembersCantMoveTasks() {
        move("bob", "t1", "Trash");
        assertFailure("You don't have permission to change lists.");
    }

    @Test
    void missingTaskRejected() {
        move("alice", "missing", "Trash");
        assertFailure("Task not found.");
    }

    @Test
    void blankListNameRejected() {
        move("alice", "t1", "");
        assertFailure("Enter a list name.");
    }

    @Test
    void tooLongListNameRejected() {
        move("alice", "t1", "x".repeat(Task.MAX_LIST_NAME_LENGTH + 1));
        assertFailure("List names can be at most 30 characters.");
    }

    @Test
    void missingInputRejected() {
        interactor.execute(null);
        assertNotNull(presenter.error);
        move("alice", null, "Trash");
        assertFailure("Username, board ID and task ID are required.");
    }

    @Test
    void saveFailureShowsAnError() {
        dao.failSave = true;
        move("alice", "t1", "Trash");
        assertFailure("Unable to move the task.");
    }

    private static final class RecordingDao implements MoveTaskToListDataAccessInterface {
        private Board board;
        private boolean failSave;
        private int saves;

        RecordingDao(Board board) {
            this.board = board;
        }

        @Override
        public Board getBoard(String boardId) {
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

    private static final class RecordingPresenter implements MoveTaskToListOutputBoundary {
        private MoveTaskToListOutputData output;
        private String error;

        @Override
        public void prepareSuccessView(MoveTaskToListOutputData outputData) {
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
