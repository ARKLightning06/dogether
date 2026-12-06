package use_case;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import data_access.InMemoryBoardDataAccessObject;
import entity.Board;
import entity.Permission;
import entity.PlacedSticker;
import entity.Sticker;
import entity.Task;
import entity.TaskStatus;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.edit_task.EditTaskInputData;
import use_case.edit_task.EditTaskInteractor;
import use_case.edit_task.EditTaskOutputBoundary;
import use_case.edit_task.EditTaskOutputData;
import use_case.undo_complete_task.UndoCompleteTaskInputData;
import use_case.undo_complete_task.UndoCompleteTaskInteractor;
import use_case.undo_complete_task.UndoCompleteTaskOutputBoundary;
import use_case.undo_complete_task.UndoCompleteTaskOutputData;

/**
 * Tests that a star spent on a sticker can't be taken back by reopening a finished
 * task, whether by undoing a completion or by adding someone to the task.
 */
class StarRulesTest {
    private InMemoryBoardDataAccessObject boards;
    private String error;

    @BeforeEach
    void setUp() {
        boards = new InMemoryBoardDataAccessObject();
        final Board board = new Board("b", "Home", "mavi");
        board.addMember("andrew", Permission.EDIT);
        final Task dishes = new Task("t1", "Wash dishes", "", null, "#FFFFFF", List.of("mavi"));
        dishes.markCompleteBy("mavi");
        board.addTask(dishes);
        boards.saveBoard(board);
    }

    /** Spends the board's one star on a sticker. */
    private void placeSticker() {
        final Board board = boards.getBoard("b");
        board.addSticker(new PlacedSticker("p1", new Sticker("s1", "Heart", "https://img/heart.png"), 0, 0, "mavi"));
        boards.saveBoard(board);
    }

    private void undo() {
        new UndoCompleteTaskInteractor(boards, new UndoCompleteTaskOutputBoundary() {
            @Override
            public void prepareSuccessView(UndoCompleteTaskOutputData outputData) {
                error = null;
            }

            @Override
            public void prepareFailView(String message) {
                error = message;
            }
        }).execute(new UndoCompleteTaskInputData("mavi", "b", "t1"));
    }

    private void addAndrew() {
        new EditTaskInteractor(boards, new EditTaskOutputBoundary() {
            @Override
            public void prepareSuccessView(EditTaskOutputData outputData) {
                error = null;
            }

            @Override
            public void prepareFailView(String message) {
                error = message;
            }
        }).execute(new EditTaskInputData("mavi", "b", "t1", "Wash dishes", "", null, "#FFFFFF",
                List.of("mavi", "andrew"), TaskStatus.DONE));
    }

    private TaskStatus savedStatus() {
        return boards.getBoard("b").getTask("t1").getStatus();
    }

    @Test
    void aFinishedTaskCanBeReopenedWhileItsStarIsUnspent() {
        undo();

        assertNull(error);
        assertEquals(TaskStatus.IN_PROGRESS, savedStatus());
    }

    @Test
    void undoCantTakeBackASpentStar() {
        placeSticker();

        undo();

        assertEquals(StarRules.STAR_SPENT_ON_UNDO, error);
        assertEquals(TaskStatus.DONE, savedStatus());
    }

    @Test
    void addingSomeoneCantTakeBackASpentStar() {
        placeSticker();

        addAndrew();

        assertEquals(StarRules.STAR_SPENT_ON_EDIT, error);
        assertEquals(List.of("mavi"), boards.getBoard("b").getTask("t1").getAssignees());
    }

    @Test
    void addingSomeoneReopensTheTaskWhileItsStarIsUnspent() {
        addAndrew();

        assertNull(error);
        assertEquals(TaskStatus.IN_PROGRESS, savedStatus());
    }

    @Test
    void finishedTasksCountTheStarsEarned() {
        assertEquals(1, StarRules.finishedTasks(boards.getBoard("b")));
    }
}
