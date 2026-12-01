package use_case.open_board;

/**
 * Input for the open board use case.
 */
public class OpenBoardInputData {
    private final String username;
    private final String boardId;

    /**
     * Creates the input data.
     *
     * @param username the logged-in user's username
     * @param boardId the id of the board to open
     */
    public OpenBoardInputData(String username, String boardId) {
        this.username = username;
        this.boardId = boardId;
    }

    /**
     * Returns the username of the user opening the board.
     *
     * @return the username
     */
    public String getUsername() {
        return username;
    }

    /**
     * Returns the id of the board to open.
     *
     * @return the board id
     */
    public String getBoardId() {
        return boardId;
    }

}
