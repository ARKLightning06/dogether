package use_case.add_sticker;

/**
 * What the board needs to draw the newly saved sticker.
 */
public class AddStickerOutputData {
    private final String boardId;
    private final String placementId;
    private final String imageUrl;
    private final int x;
    private final int y;
    private final int remainingStars;

    public AddStickerOutputData(String boardId, String placementId, String imageUrl, int x, int y,
                                int remainingStars) {
        this.boardId = boardId;
        this.placementId = placementId;
        this.imageUrl = imageUrl;
        this.x = x;
        this.y = y;
        this.remainingStars = remainingStars;
    }

    public String getBoardId() {
        return boardId;
    }

    public String getPlacementId() {
        return placementId;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    /**
     * Returns how many stars the board has left to spend after this sticker.
     *
     * @return the remaining stars
     */
    public int getRemainingStars() {
        return remainingStars;
    }
}
