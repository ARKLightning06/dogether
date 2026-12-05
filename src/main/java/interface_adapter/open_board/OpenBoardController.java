package interface_adapter.open_board;

import use_case.open_board.OpenBoardInputBoundary;
import use_case.open_board.OpenBoardInputData;

/**
 * Controller for the open board use case: turns "this user picked this board" into input data.
 */
public class OpenBoardController {
    private final OpenBoardInputBoundary interactor;

    /**
     * Creates the controller.
     *
     * @param interactor the open board use case
     */
    public OpenBoardController(OpenBoardInputBoundary interactor) {
        this.interactor = interactor;
    }

    /**
     * Opens a board for a user.
     *
     * @param username the logged-in user
     * @param boardId the board they picked
     */
    public void execute(String username, String boardId) {
        interactor.execute(new OpenBoardInputData(username, boardId));
    }
}
