package use_case.undo_complete_task;

import entity.Board;
import entity.Task;
import use_case.StarRules;

/**
 * Takes back an assigned member's completion of a task, so a task marked
 * complete by mistake can be reopened. A DONE task goes back to IN_PROGRESS.
 */
public class UndoCompleteTaskInteractor implements UndoCompleteTaskInputBoundary {
    private final UndoCompleteTaskDataAccessInterface dataAccess;
    private final UndoCompleteTaskOutputBoundary presenter;

    /**
     * Creates the use case.
     *
     * @param dataAccess the board storage
     * @param presenter the output boundary
     */
    public UndoCompleteTaskInteractor(UndoCompleteTaskDataAccessInterface dataAccess,
            UndoCompleteTaskOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    /**
     * Checks the request, undoes the completion on a copy of the board and saves it.
     * The board that was loaded is left unchanged if saving fails.
     *
     * @param inputData who is undoing, and which board and task
     */
    @Override
    public void execute(UndoCompleteTaskInputData inputData) {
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

        if (board.getTask(inputData.getTaskId()) == null) {
            presenter.prepareFailView("Task not found.");
            return;
        }

        final Board updatedBoard = new Board(board);
        final Task updatedTask = updatedBoard.getTask(inputData.getTaskId());
        try {
            updatedTask.unmarkCompleteBy(username);
        } catch (IllegalArgumentException | IllegalStateException exception) {
            presenter.prepareFailView(exception.getMessage());
            return;
        }
        if (StarRules.takesBackASpentStar(board, updatedBoard)) {
            presenter.prepareFailView(StarRules.STAR_SPENT_ON_UNDO);
            return;
        }

        try {
            dataAccess.saveBoard(updatedBoard);
        } catch (RuntimeException exception) {
            presenter.prepareFailView("Unable to save the undo.");
            return;
        }

        presenter.prepareSuccessView(new UndoCompleteTaskOutputData(
                updatedTask.getId(), updatedTask.getStatus()));
    }

    private static boolean isValidInput(UndoCompleteTaskInputData inputData) {
        return inputData != null
                && inputData.getUsername() != null && !inputData.getUsername().isBlank()
                && inputData.getBoardId() != null && !inputData.getBoardId().isBlank()
                && inputData.getTaskId() != null && !inputData.getTaskId().isBlank();
    }
}
