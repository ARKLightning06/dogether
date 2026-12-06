package interface_adapter.undo_complete_task;

import use_case.undo_complete_task.UndoCompleteTaskInputBoundary;
import use_case.undo_complete_task.UndoCompleteTaskInputData;

/**
 * Passes a member's undo request to the use case.
 */
public class UndoCompleteTaskController {
    private final UndoCompleteTaskInputBoundary interactor;

    /**
     * Creates the controller.
     *
     * @param interactor the Undo Complete Task input boundary
     */
    public UndoCompleteTaskController(UndoCompleteTaskInputBoundary interactor) {
        this.interactor = interactor;
    }

    /**
     * Undoes the member's completion of a task.
     *
     * @param username the member undoing
     * @param boardId the board id
     * @param taskId the task id
     */
    public void execute(String username, String boardId, String taskId) {
        interactor.execute(new UndoCompleteTaskInputData(username, boardId, taskId));
    }
}
