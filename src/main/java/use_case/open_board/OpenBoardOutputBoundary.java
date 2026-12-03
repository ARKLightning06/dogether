package use_case.open_board;

/**
 * Output boundary for the open board use case. The presenter implements this.
 */
public interface OpenBoardOutputBoundary {

    /**
     * Shows the opened board.
     *
     * @param outputData the details of the opened board
     */
    void prepareSuccessView(OpenBoardOutputData outputData);

    /**
     * Shows an error when the board couldn't be opened.
     *
     * @param errorMessage the message to show the user
     */
    void prepareFailView(String errorMessage);

}
