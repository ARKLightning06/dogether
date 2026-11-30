package use_case.load_dashboard;

import java.util.List;

/**
  Output for the load dashboard use case: the IDs and titles of the user's boards.
  Both lists are in the same order, so index i in each refers to the same board.
 */
public class LoadDashboardOutputData {
    private final List<String> boardIds;
    private final List<String> boardTitles;

    /**
     Creates the output data.
     @param boardIds the IDs of the user's boards
     @param boardTitles the titles of the user's boards, in the same order as boardIds
     */
    public LoadDashboardOutputData(List<String> boardIds, List<String> boardTitles ) {
        this.boardIds = boardIds;
        this.boardTitles = boardTitles;
    }

    /**
     Returns a copy of the board IDs, used to open a board when it's clicked.
     @return the board IDs
     */
    public List<String> getBoardIds() {
        return boardIds; }

    /**
     Returns a copy of the board titles shown on the dashboard.
     @return the board titles
     */
    public List<String> getBoardTitles() {
        return boardTitles; }
}
