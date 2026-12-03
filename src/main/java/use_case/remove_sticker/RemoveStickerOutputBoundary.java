package use_case.remove_sticker;

/**
 * Output boundary for the remove-sticker use case. The presenter implements this.
 */
public interface RemoveStickerOutputBoundary {
    /**
     * Shows that the sticker was removed.
     *
     * @param outputData which sticker was removed
     */
    void prepareSuccessView(RemoveStickerOutputData outputData);

    /**
     * Shows why the sticker couldn't be removed.
     *
     * @param errorMessage the message to show the user
     */
    void prepareFailView(String errorMessage);
}
