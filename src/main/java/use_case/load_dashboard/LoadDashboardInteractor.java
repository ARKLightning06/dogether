package use_case.load_dashboard;

import entity.Board;
import java.util.ArrayList;
import java.util.List;
import use_case.DataAccessException;

/**
 * Loads every board the user owns or is a member of, for the dashboard.
 */
public class LoadDashboardInteractor implements LoadDashboardInputBoundary {
    private final LoadDashboardDataAccessInterface dataAccess;
    private final LoadDashboardOutputBoundary presenter;

    /**
      Creates the interactor.
     @param dataAccess where the boards are loaded from
     @param presenter where the result is sent
     */

    public LoadDashboardInteractor(LoadDashboardDataAccessInterface dataAccess,
                                   LoadDashboardOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    /**
     Loads the user's boards and sends their IDs and titles to the presenter.
     @param inputData the user whose boards to load
     */
    @Override
    public void execute(LoadDashboardInputData inputData) {
        // get the user's boards;
        final List<Board> boards;
        try {
            boards = dataAccess.getBoardsForUser(inputData.getUsername());
        } catch (DataAccessException ex) {
            presenter.prepareFailView("Couldn't load boards for " + inputData.getUsername() + ". Try again.");
            return;
        }

        // collect each board's ID and title
        List<String> boardIds = new ArrayList<>();
        List<String> boardTitles = new ArrayList<>();
        for (Board board : boards) {
            boardIds.add(board.getId());
            boardTitles.add(board.getTitle());
        }

        LoadDashboardOutputData outputData = new LoadDashboardOutputData(boardIds, boardTitles);
        presenter.prepareSuccessView(outputData);
    }
}
