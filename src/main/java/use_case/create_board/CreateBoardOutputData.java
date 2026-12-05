package use_case.create_board;

/**
 * Output data object for the Create Board use case.
 * Encapsulates the details of the newly created board to be passed from the interactor to the presenter.
 */
public class CreateBoardOutputData {
    // Unique identifier generated for the newly created board
    private final String boardId;

    // Finalized title of the newly created board
    private final String title;

    /**
     * Constructs a CreateBoardOutputData object with the created board's ID and title.
     *
     * @param boardId The unique identifier of the created board.
     * @param title   The title of the created board.
     */
    public CreateBoardOutputData(String boardId, String title) {
        this.boardId = boardId;
        this.title = title;
    }

    /**
     * Gets the unique identifier of the newly created board.
     *
     * @return The board ID.
     */
    public String getBoardId() {
        return boardId;
    }

    /**
     * Gets the title of the newly created board.
     *
     * @return The board title.
     */
    public String getTitle() {
        return title;
    }
}
