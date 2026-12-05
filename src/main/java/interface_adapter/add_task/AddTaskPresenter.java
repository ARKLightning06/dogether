package interface_adapter.add_task;

import interface_adapter.ViewManagerModel;
import interface_adapter.board.BoardState;
import interface_adapter.board.BoardViewModel;
import interface_adapter.edit_task.EditTaskState;
import interface_adapter.edit_task.EditTaskViewModel;
import java.util.ArrayList;
import java.util.List;
import use_case.add_task.AddTaskOutputBoundary;
import use_case.add_task.AddTaskOutputData;

/**
 * Presenter for the Add Task use case.
 *
 * <p>Updates the task editor and board presentation states
 * after task creation succeeds or fails.
 */
public class AddTaskPresenter implements AddTaskOutputBoundary {
    private final EditTaskViewModel editTaskViewModel;
    private final BoardViewModel boardViewModel;
    private final ViewManagerModel viewManagerModel;

    /**
     * Constructs an Add Task presenter.
     *
     * @param editTaskViewModel the view model for the task editor
     * @param boardViewModel the view model for the board
     * @param viewManagerModel the model responsible for navigation
     */
    public AddTaskPresenter(EditTaskViewModel editTaskViewModel,
                            BoardViewModel boardViewModel,
                            ViewManagerModel viewManagerModel) {
        this.editTaskViewModel = editTaskViewModel;
        this.boardViewModel = boardViewModel;
        this.viewManagerModel = viewManagerModel;
    }

    /**
     * Updates the board and returns to the board view
     * after successful task creation.
     *
     * @param outputData the information about the created task
     */
    @Override
    public void prepareSuccessView(AddTaskOutputData outputData) {
        BoardState boardState = boardViewModel.getState();

        List<String> taskIds =
                new ArrayList<>(boardState.getTaskIds());
        List<String> taskNames =
                new ArrayList<>(boardState.getTaskNames());

        taskIds.add(outputData.getTaskId());
        taskNames.add(outputData.getName());

        boardState.setTaskIds(taskIds);
        boardState.setTaskNames(taskNames);
        boardState.setTotalCount(boardState.getTotalCount() + 1);

        boardState.setCompletionLabel(boardState.getCompletedCount() + " of "
                + boardState.getTotalCount() + " tasks completed");

        boardViewModel.firePropertyChanged();

        editTaskViewModel.setState(new EditTaskState());
        editTaskViewModel.firePropertyChanged();

        viewManagerModel.setActiveViewName(boardViewModel.getViewName());
        viewManagerModel.firePropertyChanged();
    }

    /**
     * Displays an error while preserving the task editor's input.
     *
     * @param error the message describing the creation failure
     */
    @Override
    public void prepareFailView(String error) {
        EditTaskState state = editTaskViewModel.getState();
        state.setError(error);

        editTaskViewModel.firePropertyChanged();
    }
}
