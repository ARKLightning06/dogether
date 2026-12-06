package use_case.move_task_to_list;

import entity.Board;
import entity.Task;
import use_case.ListRules;

/**
 * Moves a task into a list, for example "Trash". Moving it into a name no other
 * task uses makes a new list.
 */
public class MoveTaskToListInteractor implements MoveTaskToListInputBoundary {
    private final MoveTaskToListDataAccessInterface dataAccess;
    private final MoveTaskToListOutputBoundary presenter;

    /**
     * Creates the use case.
     *
     * @param dataAccess the board storage
     * @param presenter the output boundary
     */
    public MoveTaskToListInteractor(MoveTaskToListDataAccessInterface dataAccess,
            MoveTaskToListOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    /**
     * Checks the request, moves the task on a copy of the board and saves it.
     * The board that was loaded is left unchanged if saving fails.
     *
     * @param inputData who is moving it, the board, the task and the list
     */
    @Override
    public void execute(MoveTaskToListInputData inputData) {
        if (inputData == null || isBlank(inputData.getUsername()) || isBlank(inputData.getBoardId())
                || isBlank(inputData.getTaskId())) {
            presenter.prepareFailView("Username, board ID and task ID are required.");
            return;
        }
        if (isBlank(inputData.getListName())) {
            presenter.prepareFailView("Enter a list name.");
            return;
        }

        final Board board = ListRules.loadForEditing(dataAccess::getBoard, inputData.getBoardId(),
                inputData.getUsername(), presenter::prepareFailView);
        if (board == null) {
            return;
        }
        if (board.getTask(inputData.getTaskId()) == null) {
            presenter.prepareFailView("Task not found.");
            return;
        }

        final Board updatedBoard = new Board(board);
        final Task task = updatedBoard.getTask(inputData.getTaskId());
        try {
            task.setListName(inputData.getListName());
        } catch (IllegalArgumentException exception) {
            presenter.prepareFailView(exception.getMessage());
            return;
        }

        try {
            dataAccess.saveBoard(updatedBoard);
        } catch (RuntimeException exception) {
            presenter.prepareFailView("Unable to move the task.");
            return;
        }

        presenter.prepareSuccessView(new MoveTaskToListOutputData(task.getId(), task.getListName()));
    }

    private static boolean isBlank(String text) {
        return text == null || text.isBlank();
    }
}
