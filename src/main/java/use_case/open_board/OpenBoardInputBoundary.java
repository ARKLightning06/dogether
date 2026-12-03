package use_case.open_board;

/**
 * Input boundary for the open board use case. The controller calls this.
 */
public interface OpenBoardInputBoundary {

    /**
     * Opens the board for the given user.
     *
     * @param inputData the user and the board they picked
     */
    void execute(OpenBoardInputData inputData);
}
