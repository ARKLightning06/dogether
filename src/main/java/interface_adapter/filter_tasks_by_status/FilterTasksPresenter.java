package interface_adapter.filter_tasks_by_status;

import interface_adapter.board.BoardViewModel;
import use_case.filter_tasks_by_status.FilterTasksOutputBoundary;
import use_case.filter_tasks_by_status.FilterTasksOutputData;

/**
 * Presenter for the FilterTasks use case.
 * Converts output data into the shared BoardViewModel for the view.
 */
public class FilterTasksPresenter implements FilterTasksOutputBoundary {
    private final BoardViewModel boardViewModel;

    public FilterTasksPresenter(BoardViewModel boardViewModel) {
        this.boardViewModel = boardViewModel;
    }

    @Override
    public void prepareSuccessView(FilterTasksOutputData out) {
        // Filter results go in their own fields, so the board's full task list
        // (taskIds, taskNames and the lists parallel to them) stays untouched.
        // The board then shows only the visible tasks; nothing is removed.
        boardViewModel.setVisibleTaskIds(out.getTaskIds());
        boardViewModel.setVisibleTaskNames(out.getTaskNames());
        boardViewModel.setFiltered(true);
        boardViewModel.setError("");
        boardViewModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String error) {
        boardViewModel.setError(error);
        boardViewModel.firePropertyChanged();
    }
}
