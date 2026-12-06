package use_case.rename_list;

/**
 * Output boundary for the Rename List use case.
 */
public interface RenameListOutputBoundary {
    /**
     * Shows the board after the change was saved.
     *
     * @param outputData what changed
     */
    void prepareSuccessView(RenameListOutputData outputData);

    /**
     * Shows why the change couldn't be made.
     *
     * @param error the message to show
     */
    void prepareFailView(String error);
}
