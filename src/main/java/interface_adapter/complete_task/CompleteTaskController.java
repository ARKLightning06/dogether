package interface_adapter.complete_task;

import use_case.complete_task.CompleteTaskInputBoundary;
import use_case.complete_task.CompleteTaskInputData;

/**
 * Adapts a board member's completion request to the use case.
 */
public class CompleteTaskController {
    private final CompleteTaskInputBoundary interactor;

    /**
     * Creates a controller for the supplied use case.
     *
     * @param interactor the Complete Task input boundary
     */
    public CompleteTaskController(CompleteTaskInputBoundary interactor) {
        this.interactor = interactor;
    }

    /**
     * Converts the view request into use-case input data.
     *
     * @param username the acting board member
     * @param boardId the board identifier
     * @param taskId the task identifier
     */
    public void execute(String username, String boardId, String taskId) {
        interactor.execute(new CompleteTaskInputData(username, boardId, taskId));
    }
}
