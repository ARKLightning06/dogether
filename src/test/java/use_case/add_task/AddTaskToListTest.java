package use_case.add_task;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import data_access.InMemoryBoardDataAccessObject;
import entity.Board;
import entity.Permission;
import entity.TaskFactory;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests choosing the list a new task goes in.
 */
class AddTaskToListTest {
    private InMemoryBoardDataAccessObject boards;
    private AddTaskOutputData added;
    private String error;
    private AddTaskInteractor interactor;

    @BeforeEach
    void setUp() {
        boards = new InMemoryBoardDataAccessObject();
        final Board board = new Board("b", "Home", "mavi");
        board.addMember("mavi", Permission.EDIT);
        board.addMember("andrew", Permission.EDIT);
        boards.saveBoard(board);
        interactor = new AddTaskInteractor(boards, new AddTaskOutputBoundary() {
            @Override
            public void prepareSuccessView(AddTaskOutputData outputData) {
                added = outputData;
            }

            @Override
            public void prepareFailView(String message) {
                error = message;
            }
        }, new TaskFactory());
    }

    private void add(List<String> assignees, String listName) {
        interactor.execute(new AddTaskInputData("mavi", "b", "Wash dishes", "", null, "#FFFFFF",
                assignees, listName));
    }

    @Test
    void aSharedTaskCanStartInAChosenList() {
        add(List.of("mavi", "andrew"), "Kitchen");

        assertNull(error);
        assertEquals("Kitchen", boards.getBoard("b").getTask(added.getTaskId()).getListName());
    }

    @Test
    void noListPutsASharedTaskInShared() {
        add(List.of("mavi", "andrew"), null);

        assertEquals("Shared", boards.getBoard("b").getTask(added.getTaskId()).getListName());
    }

    @Test
    void aTaskWithOnePersonCantStartInASharedList() {
        add(List.of("mavi"), "Kitchen");

        assertEquals("Only shared tasks can go in a named list. This one is in mavi's list.", error);
        assertNull(added);
        assertEquals(0, boards.getBoard("b").getTasks().size());
    }
}
