package interface_adapter.remove_sticker;

import static org.junit.jupiter.api.Assertions.assertEquals;

import interface_adapter.board.BoardState;
import interface_adapter.board.BoardViewModel;
import java.awt.Point;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.remove_sticker.RemoveStickerOutputData;

/**
 * Tests for RemoveStickerPresenter.
 */
class RemoveStickerPresenterTest {
    private BoardViewModel viewModel;
    private RemoveStickerPresenter presenter;
    private BoardState received;

    @BeforeEach
    void setUp() {
        viewModel = new BoardViewModel();
        viewModel.setPlacementIds(List.of("p1", "p2"));
        viewModel.setImageUrls(List.of("a.png", "b.png"));
        viewModel.setPositions(List.of(new Point(1, 2), new Point(3, 4)));
        viewModel.addPropertyChangeListener(event -> received = (BoardState) event.getNewValue());
        presenter = new RemoveStickerPresenter(viewModel);
    }

    /** The removed sticker disappears from all three lists and the stars update. */
    @Test
    void success_removesStickerAndUpdatesStars() {
        presenter.prepareSuccessView(new RemoveStickerOutputData("board1", "p1", 2));

        assertEquals(List.of("p2"), received.getPlacementIds());
        assertEquals(List.of("b.png"), received.getImageUrls());
        assertEquals(List.of(new Point(3, 4)), received.getPositions());
        assertEquals(2, received.getStars());
        assertEquals("", received.getError());
    }

    /** An error is shown and the stickers stay. */
    @Test
    void fail_showsErrorAndKeepsStickers() {
        presenter.prepareFailView("Couldn't remove the sticker. Try again.");

        assertEquals("Couldn't remove the sticker. Try again.", received.getError());
        assertEquals(List.of("p1", "p2"), received.getPlacementIds());
    }
}
