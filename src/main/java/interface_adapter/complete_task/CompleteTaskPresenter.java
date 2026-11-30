package interface_adapter.complete_task;

import interface_adapter.board.BoardState;
import interface_adapter.board.BoardViewModel;
import use_case.complete_task.CompleteTaskOutputBoundary;
import use_case.complete_task.CompleteTaskOutputData;

/**
 * Updates the board after a task completion request.
 */
public class CompleteTaskPresenter implements CompleteTaskOutputBoundary {
    private final BoardViewModel boardViewModel;

    /**
     * Creates a presenter sharing the current board view model.
     *
     * @param boardViewModel the board view model to update
     */
    public CompleteTaskPresenter(BoardViewModel boardViewModel) {
        this.boardViewModel = boardViewModel;
    }

    /**
     * Stores task-specific progress without replacing personal board-wide counts.
     *
     * @param outputData the persisted completion result
     */
    @Override
    public void prepareSuccessView(CompleteTaskOutputData outputData) {
        final BoardState state = boardViewModel.getState();
        state.setLastTaskCompletion(outputData.getTaskId(),
                outputData.getCompletedCount(), outputData.getAssignedCount(),
                outputData.isFullyComplete());
        state.setError("");
        boardViewModel.firePropertyChanged();
    }

    /**
     * Clears the previous completion result and notifies the view of the error.
     *
     * @param error the user-facing error message
     */
    @Override
    public void prepareFailView(String error) {
        boardViewModel.getState().clearLastTaskCompletion();
        boardViewModel.setError(error);
        boardViewModel.firePropertyChanged();
    }
}
