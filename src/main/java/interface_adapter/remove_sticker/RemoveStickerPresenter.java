package interface_adapter.remove_sticker;

import interface_adapter.board.BoardViewModel;
import java.awt.Point;
import java.util.ArrayList;
import java.util.List;
import use_case.remove_sticker.RemoveStickerOutputBoundary;
import use_case.remove_sticker.RemoveStickerOutputData;

/**
 * Takes a removed sticker out of the shared board view model, or shows an error.
 */
public class RemoveStickerPresenter implements RemoveStickerOutputBoundary {
    private final BoardViewModel viewModel;

    /**
     * Creates the presenter.
     *
     * @param viewModel the shared board view model
     */
    public RemoveStickerPresenter(BoardViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(RemoveStickerOutputData outputData) {
        final List<String> placementIds = new ArrayList<>(viewModel.getState().getPlacementIds());
        final List<String> imageUrls = new ArrayList<>(viewModel.getState().getImageUrls());
        final List<Point> positions = new ArrayList<>(viewModel.getState().getPositions());
        final int index = placementIds.indexOf(outputData.getPlacementId());
        if (index >= 0) {
            placementIds.remove(index);
            if (index < imageUrls.size()) {
                imageUrls.remove(index);
            }
            if (index < positions.size()) {
                positions.remove(index);
            }
        }
        viewModel.setPlacementIds(placementIds);
        viewModel.setImageUrls(imageUrls);
        viewModel.setPositions(positions);
        viewModel.setStars(outputData.getRemainingStars());
        viewModel.setError("");
        viewModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        viewModel.setError(errorMessage);
        viewModel.firePropertyChanged();
    }
}
