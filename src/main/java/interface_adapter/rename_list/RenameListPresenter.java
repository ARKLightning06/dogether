package interface_adapter.rename_list;

import interface_adapter.board.BoardState;
import interface_adapter.board.BoardViewModel;
import java.util.ArrayList;
import java.util.List;
import use_case.rename_list.RenameListOutputBoundary;
import use_case.rename_list.RenameListOutputData;

/**
 * Shows the new list name on the board.
 */
public class RenameListPresenter implements RenameListOutputBoundary {
    private final BoardViewModel boardViewModel;

    /**
     * Creates the presenter.
     *
     * @param boardViewModel the board view model to update
     */
    public RenameListPresenter(BoardViewModel boardViewModel) {
        this.boardViewModel = boardViewModel;
    }

    /**
     * Swaps the old list name for the new one on every task in the list.
     *
     * @param outputData the old and new names
     */
    @Override
    public void prepareSuccessView(RenameListOutputData outputData) {
        final BoardState state = boardViewModel.getState();
        final List<String> listNames = new ArrayList<>(state.getTaskListNames());
        listNames.replaceAll(name -> name.equals(outputData.getOldName()) ? outputData.getNewName() : name);
        state.setTaskListNames(listNames);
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
