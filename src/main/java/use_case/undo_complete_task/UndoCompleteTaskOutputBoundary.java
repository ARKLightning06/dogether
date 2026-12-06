package use_case.undo_complete_task;

/**
 * Output boundary for the Undo Complete Task use case.
 */
public interface UndoCompleteTaskOutputBoundary {
    /**
     * Shows the task after the completion was taken back and saved.
     *
     * @param outputData the task's updated status
     */
    void prepareSuccessView(UndoCompleteTaskOutputData outputData);

    /**
     * Shows why the completion couldn't be taken back.
     *
     * @param error the message to show
     */
    void prepareFailView(String error);
}
