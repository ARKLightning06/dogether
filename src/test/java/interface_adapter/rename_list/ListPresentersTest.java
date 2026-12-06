package interface_adapter.rename_list;

import static org.junit.jupiter.api.Assertions.assertEquals;

import interface_adapter.board.BoardViewModel;
import interface_adapter.move_task_to_list.MoveTaskToListController;
import interface_adapter.move_task_to_list.MoveTaskToListPresenter;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.move_task_to_list.MoveTaskToListInputData;
import use_case.move_task_to_list.MoveTaskToListOutputData;
import use_case.rename_list.RenameListInputData;
import use_case.rename_list.RenameListOutputData;

/**
 * Tests the rename list and move task presenters and controllers.
 */
class ListPresentersTest {
    private BoardViewModel model;

    @BeforeEach
    void setUp() {
        model = new BoardViewModel();
        model.setTaskIds(List.of("t1", "t2", "t3"));
        model.setTaskListNames(List.of("Shared", "mavi's list", "Shared"));
    }

    @Test
    void renamingChangesEveryTaskInThatList() {
        new RenameListPresenter(model).prepareSuccessView(new RenameListOutputData("Shared", "Kitchen", 2));

        assertEquals(List.of("Kitchen", "mavi's list", "Kitchen"), model.getState().getTaskListNames());
    }

    @Test
    void movingChangesOnlyThatTask() {
        new MoveTaskToListPresenter(model).prepareSuccessView(new MoveTaskToListOutputData("t2", "Trash"));

        assertEquals(List.of("Shared", "Trash", "Shared"), model.getState().getTaskListNames());
    }

    @Test
    void failuresShowTheError() {
        new RenameListPresenter(model).prepareFailView("List not found.");
        assertEquals("List not found.", model.getState().getError());

        new MoveTaskToListPresenter(model).prepareFailView("Task not found.");
        assertEquals("Task not found.", model.getState().getError());
    }

    @Test
    void controllersSendTheRequest() {
        final RenameListInputData[] renamed = new RenameListInputData[1];
        new RenameListController(in -> renamed[0] = in).execute("mavi", "b", "Shared", "Kitchen");
        assertEquals("Shared", renamed[0].getOldName());
        assertEquals("Kitchen", renamed[0].getNewName());
        assertEquals("mavi", renamed[0].getUsername());
        assertEquals("b", renamed[0].getBoardId());

        final MoveTaskToListInputData[] moved = new MoveTaskToListInputData[1];
        new MoveTaskToListController(in -> moved[0] = in).execute("mavi", "b", "t1", "Trash");
        assertEquals("t1", moved[0].getTaskId());
        assertEquals("Trash", moved[0].getListName());
    }
}
