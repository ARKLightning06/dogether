package interface_adapter.undo_complete_task;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import entity.TaskStatus;
import interface_adapter.board.BoardState;
import interface_adapter.board.BoardViewModel;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import use_case.undo_complete_task.UndoCompleteTaskInputData;
import use_case.undo_complete_task.UndoCompleteTaskOutputData;

/**
 * Tests the board state after an undo, and that the controller sends the right input.
 */
class UndoCompleteTaskPresenterTest {
    @Test
    void successPutsTheNewStatusOnTheBoard() {
        final BoardViewModel model = new BoardViewModel();
        final BoardState state = model.getState();
        state.setTaskIds(List.of("a", "t"));
        state.setTaskStatuses(List.of(TaskStatus.TO_DO, TaskStatus.DONE));
        state.setLastTaskCompletion("t", 2, 2, true);
        state.setError("old error");
        final AtomicInteger events = new AtomicInteger();
        model.addPropertyChangeListener(event -> events.incrementAndGet());

        new UndoCompleteTaskPresenter(model).prepareSuccessView(
                new UndoCompleteTaskOutputData("t", TaskStatus.IN_PROGRESS));

        assertEquals(List.of(TaskStatus.TO_DO, TaskStatus.IN_PROGRESS), state.getTaskStatuses());
        assertNull(state.getLastCompletedTaskId());
        assertEquals("", state.getError());
        assertEquals(1, events.get());
    }

    @Test
    void failureShowsTheError() {
        final BoardViewModel model = new BoardViewModel();

        new UndoCompleteTaskPresenter(model).prepareFailView("Task not found.");

        assertEquals("Task not found.", model.getState().getError());
    }

    @Test
    void controllerSendsWhoIsUndoingAndWhichTask() {
        final UndoCompleteTaskInputData[] sent = new UndoCompleteTaskInputData[1];

        new UndoCompleteTaskController(in -> sent[0] = in).execute("alice", "b", "t");

        assertEquals("alice", sent[0].getUsername());
        assertEquals("b", sent[0].getBoardId());
        assertEquals("t", sent[0].getTaskId());
    }
}
