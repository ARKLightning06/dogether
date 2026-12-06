package use_case.edit_task;

import entity.Board;
import entity.Task;
import use_case.StarRules;
import java.util.List;

/**
 * Interactor for the Edit Task use case.
 *
 * <p>Validates editing permissions, updates an existing task,
 * and saves the modified board.
 */
public class EditTaskInteractor implements EditTaskInputBoundary {
    private final EditTaskDataAccessInterface dataAccess;
    private final EditTaskOutputBoundary presenter;

    /**
     * Constructs an Edit Task interactor.
     *
     * @param dataAccess the interface for retrieving and saving boards
     * @param presenter the output boundary for reporting the result
     */
    public EditTaskInteractor(EditTaskDataAccessInterface dataAccess,
                              EditTaskOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    /**
     * Executes the Edit Task use case.
     *
     * <p>The requesting user must have editing permissions on the board,
     * and all task assignees must be members of that board.
     *
     * @param inputData the information needed to edit the task
     */
    @Override
    public void execute(EditTaskInputData inputData) {
        final Board board;

        try {
            board = dataAccess.getBoard(inputData.getBoardId());
        } catch (RuntimeException exception) {
            presenter.prepareFailView("Unable to load the board.");
            return;
        }

        if (board == null) {
            presenter.prepareFailView("Board not found.");
            return;
        }

        if (!validatePermission(board, inputData.getUsername())) {
            return;
        }

        final Task task = board.getTask(inputData.getTaskId());

        if (task == null) {
            presenter.prepareFailView("Task not found.");
            return;
        }

        final List<String> assignees = inputData.getAssignees();

        if (!validateAssignees(board, assignees)) {
            return;
        }

        final Board updatedBoard = new Board(board);
        final Task updatedTask = updatedBoard.getTask(task.getId());

        if (!updateTask(updatedTask, inputData, assignees)) {
            return;
        }
        // Adding someone to a finished task reopens it, which can't take back a spent star.
        if (StarRules.takesBackASpentStar(board, updatedBoard)) {
            presenter.prepareFailView(StarRules.STAR_SPENT_ON_EDIT);
            return;
        }

        try {
            dataAccess.saveBoard(updatedBoard);
        } catch (RuntimeException exception) {
            presenter.prepareFailView("Unable to save the updated task.");
            return;
        }

        final EditTaskOutputData outputData = new EditTaskOutputData(
                updatedTask.getId(), updatedTask.getName());

        presenter.prepareSuccessView(outputData);
    }

    /**
     * Validates whether the user has permission to edit tasks.
     *
     * @param board the selected board
     * @param username the requesting user
     * @return whether the user has editing permission
     */
    private boolean validatePermission(Board board, String username) {
        if (!board.hasMember(username) || !board.canEdit(username)) {
            presenter.prepareFailView(
                    "You do not have permission to edit tasks on this board.");
            return false;
        }

        return true;
    }

    /**
     * Validates that all task assignees are board members.
     *
     * @param board the selected board
     * @param assignees the requested task assignees
     * @return whether all assignees are valid
     */
    private boolean validateAssignees(Board board, List<String> assignees) {
        if (assignees == null) {
            presenter.prepareFailView("Task assignees cannot be null.");
            return false;
        }

        for (String username : assignees) {
            if (username == null || !board.hasMember(username)) {
                presenter.prepareFailView(
                        "All task assignees must be board members.");
                return false;
            }
        }

        return true;
    }

    /**
     * Updates the detached task using the requested changes.
     *
     * @param task the detached task to update
     * @param inputData the requested task information
     * @param assignees the validated task assignees
     * @return whether the task was successfully updated
     */
    private boolean updateTask(Task task, EditTaskInputData inputData,
                               List<String> assignees) {
        try {
            task.update(
                    inputData.getName(),
                    inputData.getDescription(),
                    inputData.getDeadline(),
                    inputData.getColour(),
                    assignees,
                    inputData.getStatus());
            // No list name means keep the task's list. Only a shared task can go
            // in a named list; the task checks that.
            if (inputData.getListName() != null) {
                task.setListName(inputData.getListName());
            }
        } catch (IllegalArgumentException | NullPointerException exception) {
            presenter.prepareFailView(exception.getMessage());
            return false;
        }

        return true;
    }
}
