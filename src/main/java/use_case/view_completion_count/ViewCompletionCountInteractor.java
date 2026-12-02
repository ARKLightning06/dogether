package use_case.view_completion_count;

import entity.Board;
import entity.Task;
import use_case.DataAccessException;

/**
 * Interactor for the ViewCompletionCount use case.
 * Counts tasks assigned to the user and how many they have completed.
 */
public class ViewCompletionCountInteractor implements ViewCompletionCountInputBoundary {
    private final ViewCompletionCountDataAccessInterface dataAccess;
    private final ViewCompletionCountOutputBoundary presenter;

    public ViewCompletionCountInteractor(ViewCompletionCountDataAccessInterface dataAccess,
                                         ViewCompletionCountOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(ViewCompletionCountInputData in) {
        final Board board;
        try {
            board = dataAccess.getBoard(in.getBoardId());
        } catch (DataAccessException ex) {
            presenter.prepareFailView("Couldn't load the board. Try again.");
            return;
        }
        if (board == null) {
            presenter.prepareFailView("Board not found");
            return;
        }
        if (!board.hasMember(in.getUsername())) {
            presenter.prepareFailView("Access denied: you are not a member of this board.");
            return;
        }
        int total = 0;
        int completed = 0;
        for (Task task : board.getTasks()) {
            if (task.isAssignedTo(in.getUsername())) {
                total++;
                if (task.isCompletedBy(in.getUsername())) {
                    completed++;
                }
            }
        }
        ViewCompletionCountOutputData out = new ViewCompletionCountOutputData(total, completed);
        presenter.prepareSuccessView(out);
    }
}

