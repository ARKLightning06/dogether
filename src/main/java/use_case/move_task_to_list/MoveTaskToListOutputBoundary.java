package use_case.move_task_to_list;

/**
 * Output boundary for the Move Task To List use case.
 */
public interface MoveTaskToListOutputBoundary {
    /**
     * Shows the board after the change was saved.
     *
     * @param outputData what changed
     */
    void prepareSuccessView(MoveTaskToListOutputData outputData);

    /**
     * Shows why the change couldn't be made.
     *
     * @param error the message to show
     */
    void prepareFailView(String error);
}
