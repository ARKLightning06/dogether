package app;

import static org.junit.jupiter.api.Assertions.assertEquals;

import entity.Board;
import entity.PlacedStickerFactory;
import entity.Sticker;
import entity.Task;
import entity.TaskFactory;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Tests that the demo works out the board's stars the same way the sticker use cases do.
 */
class BoardViewDemoTest {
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

        assertEquals(2, BoardViewDemo.starsLeft(board));
    }

    @Test
    void eachStickerCostsAStar() {
        final Board board = new Board("b1", "Board", USER);
        board.addTask(doneTask("a"));
        board.addTask(doneTask("b"));
        board.addSticker(new PlacedStickerFactory().create(new Sticker("s1", "cat", "url"), 0, 0, USER));

        assertEquals(1, BoardViewDemo.starsLeft(board));
    }

    @Test
    void neverGoesBelowZero() {
        final Board board = new Board("b1", "Board", USER);
        board.addSticker(new PlacedStickerFactory().create(new Sticker("s1", "cat", "url"), 0, 0, USER));

        assertEquals(0, BoardViewDemo.starsLeft(board));
    }
}
