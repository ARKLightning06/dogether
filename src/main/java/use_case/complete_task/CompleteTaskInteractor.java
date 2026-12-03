package use_case.complete_task;

import entity.Board;
import entity.Task;

/**
 * Marks a task complete for one assigned board member.
 */
public class CompleteTaskInteractor implements CompleteTaskInputBoundary {
    private final CompleteTaskDataAccessInterface dataAccess;
    private final CompleteTaskOutputBoundary presenter;

    /**
     * Creates the use case with its persistence and presentation dependencies.
     *
     * @param dataAccess the board persistence boundary
     * @param presenter the completion output boundary
     */
    public CompleteTaskInteractor(CompleteTaskDataAccessInterface dataAccess,
            CompleteTaskOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    /**
     * Validates the request, records completion on a detached board, and saves it.
     * Assignment and duplicate-completion rules are enforced by the task entity.
     * A failed save does not mutate the originally retrieved board.
     *
     * @param inputData the requesting member, board and task identifiers
     */
    @Override
    public void execute(CompleteTaskInputData inputData) {
        if (!isValidInput(inputData)) {
            presenter.prepareFailView("Username, board ID and task ID are required.");
            return;
        }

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

        final String username = inputData.getUsername();
        if (!board.hasMember(username)) {
            presenter.prepareFailView("You are not a member of this board.");
            return;
        }

        final Task task = board.getTask(inputData.getTaskId());
        if (task == null) {
            presenter.prepareFailView("Task not found.");
            return;
        }

        final Board updatedBoard = new Board(board);
        final Task updatedTask = updatedBoard.getTask(task.getId());
        try {
            updatedTask.markCompleteBy(username);
        } catch (IllegalArgumentException | IllegalStateException exception) {
            presenter.prepareFailView(exception.getMessage());
            return;
        }

        try {
            dataAccess.saveBoard(updatedBoard);
        } catch (RuntimeException exception) {
            presenter.prepareFailView("Unable to save task completion.");
            return;
        }

        presenter.prepareSuccessView(new CompleteTaskOutputData(
                updatedTask.getId(), updatedTask.getCompletedBy().size(),
                updatedTask.getAssignees().size(), updatedTask.isFullyComplete(),
                updatedTask.getStatus()));
    }

    /**
     * Checks that every identifier required by the use case is present.
     *
     * @param inputData the completion request
     * @return whether the request contains all required identifiers
     */
    private boolean isValidInput(CompleteTaskInputData inputData) {
        return inputData != null
                && inputData.getUsername() != null && !inputData.getUsername().isBlank()
                && inputData.getBoardId() != null && !inputData.getBoardId().isBlank()
                && inputData.getTaskId() != null && !inputData.getTaskId().isBlank();
    }
}
