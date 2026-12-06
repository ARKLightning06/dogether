package interface_adapter.move_task_to_list;

import use_case.move_task_to_list.MoveTaskToListInputBoundary;
import use_case.move_task_to_list.MoveTaskToListInputData;

/**
 * Passes a member's move request to the use case.
 */
public class MoveTaskToListController {
    private final MoveTaskToListInputBoundary interactor;

    /**
     * Creates the controller.
     *
     * @param interactor the Move Task To List input boundary
     */
    public MoveTaskToListController(MoveTaskToListInputBoundary interactor) {
        this.interactor = interactor;
    }

    /**
     * Moves a task into a list.
     *
     * @param username the member moving it
     * @param boardId the board id
     * @param taskId the task id
     * @param listName the list to move it into
     */
    public void execute(String username, String boardId, String taskId, String listName) {
        interactor.execute(new MoveTaskToListInputData(username, boardId, taskId, listName));
    }
}
