package app;

import static org.junit.jupiter.api.Assertions.assertEquals;

import entity.Board;
import entity.PlacedStickerFactory;
import entity.Sticker;
import entity.Task;
import entity.TaskFactory;
import interface_adapter.board.BoardState;
import interface_adapter.board.BoardViewModel;
import java.awt.Point;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Tests that BoardLoader copies a board into BoardViewModel and works out its stars
 * the same way the sticker use cases do.
 */
class BoardLoaderTest {
    private static final String USER = "mavi";

    private static Task doneTask(String name) {
        final Task task = new TaskFactory().create(name, "", LocalDate.now(), "#FFFFFF", List.of(USER));
        task.markCompleteBy(USER);
        return task;
    }

    @Test
    void oneStarPerFinishedTask() {
        final Board board = new Board("b1", "Board", USER);
        board.addTask(doneTask("a"));
        board.addTask(doneTask("b"));
        board.addTask(new TaskFactory().create("not done", "", LocalDate.now(), "#FFFFFF", List.of(USER)));

        assertEquals(2, BoardLoader.starsLeft(board));
    }

    @Test
    void eachStickerCostsAStar() {
        final Board board = new Board("b1", "Board", USER);
        board.addTask(doneTask("a"));
        board.addTask(doneTask("b"));
        board.addSticker(new PlacedStickerFactory().create(new Sticker("s1", "cat", "url"), 0, 0, USER));

        assertEquals(1, BoardLoader.starsLeft(board));
    }

    @Test
    void neverGoesBelowZero() {
        final Board board = new Board("b1", "Board", USER);
        board.addSticker(new PlacedStickerFactory().create(new Sticker("s1", "cat", "url"), 0, 0, USER));

        assertEquals(0, BoardLoader.starsLeft(board));
    }

    @Test
    void openBoardFillsTheViewModel() {
        final Board board = new Board("b1", "Chores", USER);
        board.addTask(doneTask("Dishes"));
        board.addTask(new TaskFactory().create("Trash", "", LocalDate.now(), "#FFFFFF", List.of(USER, "andrew")));
        final BoardViewModel viewModel = new BoardViewModel();

        BoardLoader.openBoard(board, viewModel);

        final BoardState state = viewModel.getState();
        assertEquals("b1", state.getBoardId());
        assertEquals("Chores", state.getTitle());
        assertEquals(List.of("Dishes", "Trash"), state.getTaskNames());
        assertEquals(List.of("mavi's list", "Shared"), state.getTaskListNames());
        assertEquals(1, state.getStars());
    }

    @Test
    void openBoardShowsTheSavedStickers() {
        final Board board = new Board("b1", "Chores", USER);
        board.addTask(doneTask("Dishes"));
        board.addSticker(new PlacedStickerFactory().create(new Sticker("s1", "cat", "cat.png"), 40, 60, USER));
        final BoardViewModel viewModel = new BoardViewModel();

        BoardLoader.openBoard(board, viewModel);

        final BoardState state = viewModel.getState();
        assertEquals(1, state.getPlacementIds().size());
        assertEquals(List.of("cat.png"), state.getImageUrls());
        assertEquals(List.of(new Point(40, 60)), state.getPositions());
    }
}
