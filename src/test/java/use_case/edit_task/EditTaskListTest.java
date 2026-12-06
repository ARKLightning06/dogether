package use_case.edit_task;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import data_access.InMemoryBoardDataAccessObject;
import entity.Board;
import entity.Permission;
import entity.Task;
import entity.TaskStatus;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests changing the list a task is in from the task editor.
 */
class EditTaskListTest {
    private InMemoryBoardDataAccessObject boards;
    private String error;
    private EditTaskInteractor interactor;

    @BeforeEach
    void setUp() {
        boards = new InMemoryBoardDataAccessObject();
        final Board board = new Board("b", "Home", "mavi");
        board.addMember("mavi", Permission.EDIT);
        board.addMember("andrew", Permission.EDIT);
        final Task task = new Task("t1", "Wash dishes", "", null, "#FFFFFF", List.of("mavi", "andrew"));
        task.setListName("Kitchen");
        board.addTask(task);
        boards.saveBoard(board);
        interactor = new EditTaskInteractor(boards, new EditTaskOutputBoundary() {
            @Override
            public void prepareSuccessView(EditTaskOutputData outputData) {
                error = null;
            }

            @Override
            public void prepareFailView(String message) {
                error = message;
            }
        });
    }

    private void edit(List<String> assignees, String listName) {
        interactor.execute(new EditTaskInputData("mavi", "b", "t1", "Wash dishes", "", null, "#FFFFFF",
                assignees, TaskStatus.TO_DO).withListName(listName));
    }

    private String savedList() {
        return boards.getBoard("b").getTask("t1").getListName();
    }

    @Test
    void choosingAnotherListMovesTheTask() {
        edit(List.of("mavi", "andrew"), "Trash");

        assertNull(error);
        assertEquals("Trash", savedList());
    }

    @Test
    void noListKeepsTheTaskWhereItIs() {
        edit(List.of("mavi", "andrew"), null);

        assertEquals("Kitchen", savedList());
    }

    @Test
    void anEmptyListPutsItBackInShared() {
        edit(List.of("mavi", "andrew"), "");

        assertEquals("Shared", savedList());
    }

    @Test
    void leavingOnePersonPutsTheTaskInTheirList() {
        edit(List.of("andrew"), null);

        assertEquals("andrew's list", savedList());
    }

    @Test
    void aTaskWithOnePersonCantBePutInASharedList() {
        edit(List.of("andrew"), "Trash");

        assertEquals("Only shared tasks can go in a named list. This one is in andrew's list.", error);
        assertEquals("Kitchen", savedList());
    }
}
