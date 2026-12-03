package use_case.open_board;

import entity.Board;

/**
 * Data access interface for the open board use case. The interactor calls this to load the board.
 */
public interface OpenBoardDataAccessInterface {

    /**
     * Returns the board the user would like to open.
     *
     * @param boardId the board to open
     * @return the board, or null if no board has that id
     * @throws use_case.DataAccessException if the board couldn't be loaded
     */
    Board getBoard(String boardId);

}
