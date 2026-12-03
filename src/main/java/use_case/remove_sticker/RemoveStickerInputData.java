package use_case.remove_sticker;

/**
 * Input for the remove-sticker use case.
 */
public class RemoveStickerInputData {
    private final String boardId;
    private final String username;
    private final String placementId;

    /**
     * Creates the input data.
     *
     * @param boardId the board the sticker is on
     * @param username who is removing it
     * @param placementId which placed sticker to remove
     */
    public RemoveStickerInputData(String boardId, String username, String placementId) {
        this.boardId = boardId;
        this.username = username;
        this.placementId = placementId;
    }

    /**
     * Returns the board's id.
     *
     * @return the board id
     */
    public String getBoardId() {
        return boardId;
    }

    /**
     * Returns the username of the person removing the sticker.
     *
     * @return the username
     */
    public String getUsername() {
        return username;
    }

    /**
     * Returns the id of the placed sticker to remove.
     *
     * @return the placement id
     */
    public String getPlacementId() {
        return placementId;
    }
}
