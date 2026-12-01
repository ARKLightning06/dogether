package use_case.remove_sticker;

/**
 * Input boundary for the remove-sticker use case. The controller calls this.
 */
public interface RemoveStickerInputBoundary {
    /**
     * Removes a sticker from a board.
     *
     * @param inputData the board, the user and the sticker to remove
     */
    void execute(RemoveStickerInputData inputData);
}
