package use_case.remove_sticker;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import data_access.InMemoryBoardDataAccessObject;
import entity.Board;
import entity.Permission;
import entity.PlacedSticker;
import entity.Sticker;
import entity.Task;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.DataAccessException;

/**
 * Tests for RemoveStickerInteractor (Use Case 3).
 */
class RemoveStickerInteractorTest {
    private static final String OWNER = "marina";

    private InMemoryBoardDataAccessObject data;
    private RecordingPresenter presenter;
    private RemoveStickerInteractor interactor;
    private Board board;

    @BeforeEach
    void setUp() {
        data = new InMemoryBoardDataAccessObject();
        presenter = new RecordingPresenter();
        interactor = new RemoveStickerInteractor(data, presenter);
        board = new Board("board1", "Test board", OWNER);
        final Task done = new Task("t1", "Task 1", "", null, "#FFFFFF", List.of(OWNER));
        done.markCompleteBy(OWNER);
        board.addTask(done);
        board.addSticker(new PlacedSticker("p1", new Sticker("s1", "cat", "https://example.com/cat.png"),
                10, 20, OWNER));
        data.saveBoard(board);
    }

    /** An editor removes a sticker: it's gone from the saved board and the star comes back. */
    @Test
    void editorRemovesSticker_starComesBack() {
        interactor.execute(new RemoveStickerInputData("board1", OWNER, "p1"));

        assertNull(presenter.error);
        assertEquals("p1", presenter.success.getPlacementId());
        assertEquals("board1", presenter.success.getBoardId());
        assertTrue(data.getBoard("board1").getStickers().isEmpty());
        assertEquals(1, presenter.success.getRemainingStars());
    }

    /** Anyone with edit permission can remove a sticker, not just the person who added it. */
    @Test
    void otherEditorCanRemoveSomeoneElsesSticker() {
        board.addMember("vida", Permission.EDIT);

        interactor.execute(new RemoveStickerInputData("board1", "vida", "p1"));

        assertNull(presenter.error);
        assertTrue(data.getBoard("board1").getStickers().isEmpty());
    }

    /** A view-only member can't remove stickers. */
    @Test
    void viewOnlyMember_cantRemove() {
        board.addMember("nomen", Permission.VIEW);

        interactor.execute(new RemoveStickerInputData("board1", "nomen", "p1"));

        assertEquals("You don't have permission to remove stickers from this board.", presenter.error);
        assertEquals(1, data.getBoard("board1").getStickers().size());
    }

    /** Someone who isn't on the board can't remove stickers. */
    @Test
    void nonMember_cantRemove() {
        interactor.execute(new RemoveStickerInputData("board1", "stranger", "p1"));

        assertEquals("You don't have permission to remove stickers from this board.", presenter.error);
        assertEquals(1, data.getBoard("board1").getStickers().size());
    }

    /** The board was deleted. */
    @Test
    void missingBoard_showsError() {
        interactor.execute(new RemoveStickerInputData("nope", OWNER, "p1"));

        assertEquals("This board no longer exists.", presenter.error);
        assertNull(presenter.success);
    }

    /** Someone else already removed the sticker. */
    @Test
    void stickerAlreadyGone_showsError() {
        interactor.execute(new RemoveStickerInputData("board1", OWNER, "not-there"));

        assertEquals("That sticker is no longer on the board.", presenter.error);
        assertEquals(1, data.getBoard("board1").getStickers().size());
    }

    /** Storage can't be reached. */
    @Test
    void storageFails_showsError() {
        final RemoveStickerInteractor failing = new RemoveStickerInteractor(
                new RemoveStickerDataAccessInterface() {
                    @Override
                    public Board getBoard(String boardId) {
                        throw new DataAccessException("down");
                    }

                    @Override
                    public void saveBoard(Board savedBoard) {
                        throw new DataAccessException("down");
                    }
                }, presenter);

        failing.execute(new RemoveStickerInputData("board1", OWNER, "p1"));

        assertEquals("Couldn't remove the sticker. Try again.", presenter.error);
    }

    /** Records what the interactor sent to the presenter. */
    private static final class RecordingPresenter implements RemoveStickerOutputBoundary {
        private RemoveStickerOutputData success;
        private String error;

        @Override
        public void prepareSuccessView(RemoveStickerOutputData outputData) {
            success = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            error = errorMessage;
        }
    }
}
