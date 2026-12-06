package interface_adapter.undo_complete_task;

import entity.TaskStatus;
import interface_adapter.board.BoardState;
import interface_adapter.board.BoardViewModel;
import java.util.ArrayList;
import java.util.List;
import use_case.undo_complete_task.UndoCompleteTaskOutputBoundary;
import use_case.undo_complete_task.UndoCompleteTaskOutputData;

/**
 * Updates the board after a completion is taken back.
 */
public class UndoCompleteTaskPresenter implements UndoCompleteTaskOutputBoundary {
    private final BoardViewModel boardViewModel;

    /**
     * Creates the presenter.
     *
     * @param boardViewModel the board view model to update
     */
    public UndoCompleteTaskPresenter(BoardViewModel boardViewModel) {
        this.boardViewModel = boardViewModel;
    }

    /**
     * Puts the task's new status on the board and clears the last
     * completion, so the star message doesn't show again.
     *
     * @param outputData the task's updated status
     */
    @Override
    public void prepareSuccessView(UndoCompleteTaskOutputData outputData) {
        final BoardState state = boardViewModel.getState();
        state.clearLastTaskCompletion();

        final int index = state.getTaskIds().indexOf(outputData.getTaskId());
        final List<TaskStatus> statuses = new ArrayList<>(state.getTaskStatuses());
        if (index >= 0 && index < statuses.size()) {
            statuses.set(index, outputData.getStatus());
            state.setTaskStatuses(statuses);
        }

        state.setError("");
        boardViewModel.firePropertyChanged();
    }

    /**
     * Shows the error on the board.
     *
     * @param error the message to show
     */
    @Override
    public void prepareFailView(String error) {
        boardViewModel.setError(error);
        boardViewModel.firePropertyChanged();
    }
}
