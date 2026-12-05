package use_case.open_board;

/**
 * The details of one sticker placed on the opened board.
 */
public class OpenBoardStickerData {
    private final String placementId;
    private final String imageUrl;
    private final int x;
    private final int y;

    /**
     * Creates the details of one placed sticker.
     *
     * @param placementId the id of this placement on the board
     * @param imageUrl the address of the sticker's picture
     * @param x the sticker's x position on the board
     * @param y the sticker's y position on the board
     */
    public OpenBoardStickerData(String placementId, String imageUrl, int x, int y) {
        this.placementId = placementId;
        this.imageUrl = imageUrl;
        this.x = x;
        this.y = y;
    }

    /**
     * Returns the id of this placement.
     *
     * @return the placement id
     */
    public String getPlacementId() {
        return placementId;
    }

    /**
     * Returns the address of the sticker's picture.
     *
     * @return the image url
     */
    public String getImageUrl() {
        return imageUrl;
    }

    /**
     * Returns the sticker's x position.
     *
     * @return the x position
     */
    public int getX() {
        return x;
    }

    /**
     * Returns the sticker's y position.
     *
     * @return the y position
     */
    public int getY() {
        return y;
    }
}
