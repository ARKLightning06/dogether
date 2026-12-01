package use_case.remove_sticker;

/**
 * What the board needs after a sticker is removed.
 */
public class RemoveStickerOutputData {
    private final String boardId;
    private final String placementId;
    private final int remainingStars;

    /**
     * Creates the output data.
     *
     * @param boardId the board the sticker was on
     * @param placementId the removed sticker's placement id
     * @param remainingStars the board's stars after the removal
     */
    public RemoveStickerOutputData(String boardId, String placementId, int remainingStars) {
        this.boardId = boardId;
        this.placementId = placementId;
        this.remainingStars = remainingStars;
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
     * Returns the removed sticker's placement id.
     *
     * @return the placement id
     */
    public String getPlacementId() {
        return placementId;
    }

    /**
     * Returns how many stars the board has left to spend.
     *
     * @return the remaining stars
     */
    public int getRemainingStars() {
        return remainingStars;
    }
}
