package use_case.complete_task;

/**
 * Output boundary for the Complete Task use case.
 */
public interface CompleteTaskOutputBoundary {
    /**
     * Reports completion after the updated board has been saved.
     *
     * @param outputData the updated task completion information
     */
    void prepareSuccessView(CompleteTaskOutputData outputData);

    /**
     * Reports an unsuccessful completion request.
     *
     * @param error a user-facing error message
     */
    void prepareFailView(String error);
}
