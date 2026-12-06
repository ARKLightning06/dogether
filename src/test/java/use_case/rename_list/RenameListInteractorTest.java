package use_case.rename_list;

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
 * Tests renaming a list, and that a failed rename leaves the saved board alone.
 */
class RenameListInteractorTest {
    private RecordingDao dao;
    private RecordingPresenter presenter;
    private RenameListInteractor interactor;
    private Board original;

    @BeforeEach
    void setUp() {
        original = new Board("b", "Board", "alice");
        original.addMember("bob", Permission.VIEW);
        original.addTask(new Task("t1", "Dishes", "", null, "#123456", List.of("alice", "bob")));
        original.addTask(new Task("t2", "Fridge", "", null, "#123456", List.of("alice", "bob")));
        original.addTask(new Task("t3", "Essay", "", null, "#123456", List.of("alice")));
        dao = new RecordingDao(original);
        presenter = new RecordingPresenter();
        interactor = new RenameListInteractor(dao, presenter);
    }

    private void rename(String username, String oldName, String newName) {
        interactor.execute(new RenameListInputData(username, "b", oldName, newName));
    }

    private void assertFailure(String message) {
        assertEquals(message, presenter.error);
        assertNull(presenter.output);
        assertEquals(0, dao.saves);
    }

    @Test
    void renamingMovesEveryTaskInTheList() {
        rename("alice", "Shared", "Kitchen");

        assertEquals("Kitchen", dao.board.getTask("t1").getListName());
        assertEquals("Kitchen", dao.board.getTask("t2").getListName());
        assertEquals("alice's list", dao.board.getTask("t3").getListName());
        assertEquals("Shared", presenter.output.getOldName());
        assertEquals("Kitchen", presenter.output.getNewName());
        assertEquals(2, presenter.output.getRenamedCount());
        assertEquals(1, dao.saves);
    }

    @Test
    void theNewNameIsTrimmed() {
        rename("alice", "Shared", "  Kitchen  ");

        assertEquals("Kitchen", presenter.output.getNewName());
    }

    @Test
    void theLoadedBoardIsNotChanged() {
        rename("alice", "Shared", "Kitchen");

        assertEquals("Shared", original.getTask("t1").getListName());
    }

    @Test
    void viewOnlyMembersCantRename() {
        rename("bob", "Shared", "Kitchen");
        assertFailure("You don't have permission to change lists.");
    }

    @Test
    void nonMembersCantRename() {
        rename("eve", "Shared", "Kitchen");
        assertFailure("You are not a member of this board.");
    }

    @Test
    void blankNameRejected() {
        rename("alice", "Shared", " ");
        assertFailure("Enter a list name.");
    }

    @Test
    void tooLongNameRejected() {
        rename("alice", "Shared", "x".repeat(Task.MAX_LIST_NAME_LENGTH + 1));
        assertFailure("List names can be at most 30 characters.");
    }

    @Test
    void personalListsCantBeRenamed() {
        rename("alice", "alice's list", "Homework");
        assertFailure("Only shared tasks can go in a named list. This one is in alice's list.");
    }

    @Test
    void unknownListRejected() {
        rename("alice", "Garden", "Kitchen");
        assertFailure("List not found.");
    }

    @Test
    void missingInputRejected() {
        interactor.execute(null);
        assertNotNull(presenter.error);
        rename("alice", null, "Kitchen");
        assertFailure("Username, board ID and list are required.");
    }

    @Test
    void missingBoardRejected() {
        dao.board = null;
        rename("alice", "Shared", "Kitchen");
        assertFailure("Board not found.");
    }

    @Test
    void loadFailureShowsAnError() {
        dao.failLoad = true;
        rename("alice", "Shared", "Kitchen");
        assertFailure("Unable to load the board.");
    }

    @Test
    void saveFailureShowsAnError() {
        dao.failSave = true;
        rename("alice", "Shared", "Kitchen");
        assertFailure("Unable to save the list.");
        assertEquals("Shared", original.getTask("t1").getListName());
    }

    private static final class RecordingDao implements RenameListDataAccessInterface {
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

    private static final class RecordingPresenter implements RenameListOutputBoundary {
        private RenameListOutputData output;
        private String error;

        @Override
        public void prepareSuccessView(RenameListOutputData outputData) {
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
