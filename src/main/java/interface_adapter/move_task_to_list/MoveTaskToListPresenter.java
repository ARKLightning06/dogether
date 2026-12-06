package interface_adapter.move_task_to_list;

import interface_adapter.board.BoardState;
import interface_adapter.board.BoardViewModel;
import java.util.ArrayList;
import java.util.List;
import use_case.move_task_to_list.MoveTaskToListOutputBoundary;
import use_case.move_task_to_list.MoveTaskToListOutputData;

/**
 * Shows a moved task in its new list on the board.
 */
public class MoveTaskToListPresenter implements MoveTaskToListOutputBoundary {
    private final BoardViewModel boardViewModel;

    /**
     * Creates the presenter.
     *
     * @param boardViewModel the board view model to update
     */
    public MoveTaskToListPresenter(BoardViewModel boardViewModel) {
        this.boardViewModel = boardViewModel;
    }

    /**
     * Puts the task's new list name on the board.
     *
     * @param outputData the task and its new list
     */
    @Override
    public void prepareSuccessView(MoveTaskToListOutputData outputData) {
        final BoardState state = boardViewModel.getState();
        final int index = state.getTaskIds().indexOf(outputData.getTaskId());
        final List<String> listNames = new ArrayList<>(state.getTaskListNames());
        if (index >= 0 && index < listNames.size()) {
            listNames.set(index, outputData.getListName());
            state.setTaskListNames(listNames);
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
