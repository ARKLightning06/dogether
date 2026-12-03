package interface_adapter.remove_sticker;

import use_case.remove_sticker.RemoveStickerInputBoundary;
import use_case.remove_sticker.RemoveStickerInputData;

/**
 * Turns "remove this sticker" from the board view into input data for the use case.
 */
public class RemoveStickerController {
    private final RemoveStickerInputBoundary interactor;

    /**
     * Creates the controller.
     *
     * @param interactor the remove-sticker use case
     */
    public RemoveStickerController(RemoveStickerInputBoundary interactor) {
        this.interactor = interactor;
    }

    /**
     * Removes a sticker from a board.
     *
     * @param boardId the board
     * @param username who is removing it
     * @param placementId which placed sticker to remove
     */
    public void execute(String boardId, String username, String placementId) {
        interactor.execute(new RemoveStickerInputData(boardId, username, placementId));
    }
}
