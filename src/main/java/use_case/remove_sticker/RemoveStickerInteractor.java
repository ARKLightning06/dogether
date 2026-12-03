package use_case.remove_sticker;

import entity.Board;
import entity.Task;
import entity.TaskStatus;
import use_case.DataAccessException;

/**
 * Use Case 3: remove a sticker from a board.
 * Anyone who can edit the board can remove any sticker on it. Since a board's stars are its
 * completed tasks minus the stickers placed, removing a sticker gives its star back.
 */
public class RemoveStickerInteractor implements RemoveStickerInputBoundary {
    private final RemoveStickerDataAccessInterface dataAccess;
    private final RemoveStickerOutputBoundary presenter;

    /**
     * Creates the interactor.
     *
     * @param dataAccess loads and saves the board
     * @param presenter shows the result
     */
    public RemoveStickerInteractor(RemoveStickerDataAccessInterface dataAccess,
                                   RemoveStickerOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(RemoveStickerInputData inputData) {
        try {
            final Board board = dataAccess.getBoard(inputData.getBoardId());
            if (board == null) {
                presenter.prepareFailView("This board no longer exists.");
                return;
            }
            if (!board.canEdit(inputData.getUsername())) {
                presenter.prepareFailView("You don't have permission to remove stickers from this board.");
                return;
            }
            if (!board.removeSticker(inputData.getPlacementId())) {
                presenter.prepareFailView("That sticker is no longer on the board.");
                return;
            }
            dataAccess.saveBoard(board);
            final int remainingStars = Math.max(0, countCompletedTasks(board) - board.getStickers().size());
            presenter.prepareSuccessView(new RemoveStickerOutputData(board.getId(),
                    inputData.getPlacementId(), remainingStars));
        } catch (DataAccessException ex) {
            presenter.prepareFailView("Couldn't remove the sticker. Try again.");
        }
    }

    /** A task counts once every assignee has finished it (status DONE). */
    private static int countCompletedTasks(Board board) {
        int count = 0;
        for (Task task : board.getTasks()) {
            if (task.getStatus() == TaskStatus.DONE) {
                count++;
            }
        }
        return count;
    }
}
