package use_case.load_dashboard;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Output for the load dashboard use case: everything the dashboard cards show for each board.
 * Every list is in the same order, so index i in each list is about the same board.
 */
public class LoadDashboardOutputData {
    private final List<String> boardIds;
    private final List<String> boardTitles;
    private final List<Integer> doneCounts;
    private final List<Integer> totalCounts;
    private final List<Integer> boardStars;
    private final List<List<String>> previewTasks;
    private final List<List<String>> memberNames;
    private final List<String> nextTaskNames;
    private final List<LocalDate> nextDeadlines;

    /**
     * Creates the output data.
     *
     * @param boardIds the IDs of the user's boards
     * @param boardTitles the titles of the user's boards
     * @param doneCounts how many tasks are done on each board
     * @param totalCounts how many tasks each board has
     * @param boardStars the stars each board has left to spend on stickers
     * @param previewTasks up to 3 unfinished task names for each board
     * @param memberNames the usernames of each board's members
     * @param nextTaskNames the unfinished task with the earliest deadline on each board, or "" if none
     * @param nextDeadlines that task's deadline, or null if none
     */
    public LoadDashboardOutputData(List<String> boardIds, List<String> boardTitles, List<Integer> doneCounts,
                                   List<Integer> totalCounts, List<Integer> boardStars,
                                   List<List<String>> previewTasks, List<List<String>> memberNames,
                                   List<String> nextTaskNames, List<LocalDate> nextDeadlines) {
        this.boardIds = boardIds;
        this.boardTitles = boardTitles;
        this.doneCounts = doneCounts;
        this.totalCounts = totalCounts;
        this.boardStars = boardStars;
        this.previewTasks = previewTasks;
        this.memberNames = memberNames;
        this.nextTaskNames = nextTaskNames;
        this.nextDeadlines = nextDeadlines;
    }

    /**
     * Returns the board IDs, used to open a board when it's clicked.
     *
     * @return a copy of the board IDs
     */
    public List<String> getBoardIds() {
        return List.copyOf(boardIds);
    }

    /**
     * Returns the board titles shown on the dashboard.
     *
     * @return a copy of the board titles
     */
    public List<String> getBoardTitles() {
        return List.copyOf(boardTitles);
    }

    /**
     * Returns how many tasks are done on each board.
     *
     * @return a copy of the done counts
     */
    public List<Integer> getDoneCounts() {
        return List.copyOf(doneCounts);
    }

    /**
     * Returns how many tasks each board has.
     *
     * @return a copy of the total counts
     */
    public List<Integer> getTotalCounts() {
        return List.copyOf(totalCounts);
    }

    /**
     * Returns the stars each board has left to spend on stickers.
     *
     * @return a copy of the stars
     */
    public List<Integer> getBoardStars() {
        return List.copyOf(boardStars);
    }

    /**
     * Returns up to 3 unfinished task names for each board, shown on its card.
     *
     * @return a copy of the preview task names
     */
    public List<List<String>> getPreviewTasks() {
        return List.copyOf(previewTasks);
    }

    /**
     * Returns the usernames of each board's members, shown as initials on its card.
     *
     * @return a copy of the member names
     */
    public List<List<String>> getMemberNames() {
        return List.copyOf(memberNames);
    }

    /**
     * Returns the unfinished task with the earliest deadline on each board, or "" if a board has none.
     *
     * @return a copy of the next task names
     */
    public List<String> getNextTaskNames() {
        return List.copyOf(nextTaskNames);
    }

    /**
     * Returns the deadline of each board's next task, or null if a board has none.
     *
     * @return a copy of the next deadlines (it can hold nulls, so it isn't List.copyOf)
     */
    public List<LocalDate> getNextDeadlines() {
        return new ArrayList<>(nextDeadlines);
    }
}
