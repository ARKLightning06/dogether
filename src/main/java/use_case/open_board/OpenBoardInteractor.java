package use_case.open_board;

import entity.Board;
import entity.Task;
import use_case.DataAccessException;

import java.util.ArrayList;
import java.util.List;

/**
 * Opens the board a user picked from the dashboard, after checking it exists and that
 * they're still a member.
 */
public class OpenBoardInteractor implements OpenBoardInputBoundary {
    private final OpenBoardDataAccessInterface dataAccess;
    private final OpenBoardOutputBoundary presenter;

    /**
     * Creates the interactor.
     *
     * @param dataAccess loads the board
     * @param presenter shows the board or an error
     */
    public OpenBoardInteractor(OpenBoardDataAccessInterface dataAccess, OpenBoardOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    /**
     * Loads the board and sends its details to the presenter, or an error if it can't be
     * loaded, doesn't exist, or the user isn't a member.
     *
     * @param inputData the user and the board they picked
     */
    @Override
    public void execute(OpenBoardInputData inputData) {
        final Board board;
        try {
            board = dataAccess.getBoard(inputData.getBoardId());
        } catch (DataAccessException e) {
            presenter.prepareFailView("Couldn't open board. Try again.");
            return;
        }

        if (board == null) {
            presenter.prepareFailView("Board not found.");
            return;
        }

        if (!board.hasMember(inputData.getUsername())) {
            presenter.prepareFailView("You are not a member of this board.");
            return;
        }

        final List<OpenBoardTaskData> tasks = new ArrayList<>();
        for (Task task : board.getTasks()) {
            tasks.add(new OpenBoardTaskData(task.getId(), task.getName(), task.getDescription(),
                    task.getDeadline(), task.getStatus(), task.getAssignees(), task.getColour()));
        }

        final OpenBoardOutputData outputData = new OpenBoardOutputData(
                board.getId(), board.getTitle(), tasks, board.getMembers());
        presenter.prepareSuccessView(outputData);
    }
}

