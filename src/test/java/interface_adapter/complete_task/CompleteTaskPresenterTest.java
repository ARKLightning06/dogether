package interface_adapter.complete_task;

import entity.TaskStatus;
import interface_adapter.board.BoardState;
import interface_adapter.board.BoardViewModel;
import java.util.List;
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
        new CompleteTaskPresenter(model).prepareSuccessView(
                new CompleteTaskOutputData("t", 2, 3, false, TaskStatus.IN_PROGRESS));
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

    @Test
    void successUpdatesMatchingStatusBeforeNotification() {
        BoardViewModel model = new BoardViewModel();
        BoardState state = model.getState();
        state.setTaskIds(List.of("other", "t", "third"));
        state.setTaskStatuses(List.of(TaskStatus.TO_DO, TaskStatus.IN_PROGRESS, TaskStatus.TO_DO));
        List<TaskStatus> expected = List.of(TaskStatus.TO_DO, TaskStatus.DONE, TaskStatus.TO_DO);
        AtomicInteger events = new AtomicInteger();
        model.addPropertyChangeListener(event -> {
            assertEquals(expected, state.getTaskStatuses());
            events.incrementAndGet();
        });
        new CompleteTaskPresenter(model).prepareSuccessView(
                new CompleteTaskOutputData("t", 2, 2, true, TaskStatus.DONE));
        assertEquals(expected, state.getTaskStatuses());
        assertEquals(1, events.get());
    }

    @Test
    void missingTaskIdPreservesStatuses() {
        BoardViewModel model = new BoardViewModel();
        BoardState state = model.getState();
        state.setTaskIds(List.of("other"));
        state.setTaskStatuses(List.of(TaskStatus.TO_DO));
        new CompleteTaskPresenter(model).prepareSuccessView(
                new CompleteTaskOutputData("t", 1, 1, true, TaskStatus.DONE));
        assertEquals(List.of(TaskStatus.TO_DO), state.getTaskStatuses());
    }

    @Test
    void failurePreservesStatuses() {
        BoardViewModel model = new BoardViewModel();
        BoardState state = model.getState();
        state.setTaskIds(List.of("t"));
        state.setTaskStatuses(List.of(TaskStatus.IN_PROGRESS));
        new CompleteTaskPresenter(model).prepareFailView("Denied");
        assertEquals(List.of(TaskStatus.IN_PROGRESS), state.getTaskStatuses());
    }
}
