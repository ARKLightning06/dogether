package interface_adapter.complete_task;

import interface_adapter.board.BoardState;
import interface_adapter.board.BoardViewModel;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import use_case.complete_task.CompleteTaskOutputData;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

/** Checks state changes and observer notifications. */
class CompleteTaskPresenterTest {
    @Test
    void successKeepsPersonalCountsSeparate() {
        BoardViewModel model = new BoardViewModel();
        BoardState state = model.getState();
        state.setCompletedCount(4);
        state.setTotalCount(5);
        state.setError("old error");
        AtomicInteger events = new AtomicInteger();
        model.addPropertyChangeListener(event -> events.incrementAndGet());
        new CompleteTaskPresenter(model).prepareSuccessView(new CompleteTaskOutputData("t", 2, 3, false));
        assertEquals("t", state.getLastCompletedTaskId());
        assertEquals(2, state.getLastTaskCompletedCount());
        assertEquals(3, state.getLastTaskAssignedCount());
        assertFalse(state.isLastTaskFullyComplete());
        assertEquals(4, state.getCompletedCount());
        assertEquals(5, state.getTotalCount());
        assertEquals("", state.getError());
        assertEquals(1, events.get());
    }

    @Test
    void failureClearsOldResult() {
        BoardViewModel model = new BoardViewModel();
        BoardState state = model.getState();
        state.setLastTaskCompletion("t", 2, 2, true);
        AtomicInteger events = new AtomicInteger();
        model.addPropertyChangeListener(event -> events.incrementAndGet());
        new CompleteTaskPresenter(model).prepareFailView("Denied");
        assertNull(state.getLastCompletedTaskId());
        assertEquals(0, state.getLastTaskCompletedCount());
        assertEquals(0, state.getLastTaskAssignedCount());
        assertFalse(state.isLastTaskFullyComplete());
        assertEquals("Denied", state.getError());
        assertEquals(1, events.get());
    }
}
