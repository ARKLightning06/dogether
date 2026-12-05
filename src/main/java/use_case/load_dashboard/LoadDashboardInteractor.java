package use_case.load_dashboard;

import entity.Board;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import entity.Task;
import entity.TaskStatus;
import use_case.DataAccessException;

/**
 * Loads every board the user owns or is a member of, for the dashboard.
 */
public class LoadDashboardInteractor implements LoadDashboardInputBoundary {
    private final LoadDashboardDataAccessInterface dataAccess;
    private final LoadDashboardOutputBoundary presenter;

    /**
     * Creates the interactor.
     *
     * @param dataAccess where the boards are loaded from
     * @param presenter where the result is sent
     */
    public LoadDashboardInteractor(LoadDashboardDataAccessInterface dataAccess,
                                   LoadDashboardOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    /**
     * Loads the user's boards and sends what each board's card shows to the presenter: its ID,
     * title, task counts, stars left, up to 3 unfinished tasks and its members. Sends an error
     * instead if the boards can't be loaded.
     *
     * @param inputData the user whose boards to load
     */
    @Override
    public void execute(LoadDashboardInputData inputData) {
        // get the user's boards
        final List<Board> boards;
        try {
            boards = dataAccess.getBoardsForUser(inputData.getUsername());
        } catch (DataAccessException ex) {
            presenter.prepareFailView("Couldn't load boards for " + inputData.getUsername() + ". Try again.");
            return;
        }

        // collect what each board's card shows, one entry per board in every list
        final List<String> boardIds = new ArrayList<>();
        final List<String> boardTitles = new ArrayList<>();
        final List<Integer> doneCounts = new ArrayList<>();
        final List<Integer> totalCounts = new ArrayList<>();
        final List<Integer> boardStars = new ArrayList<>();
        final List<List<String>> previewTasks = new ArrayList<>();
        final List<List<String>> memberNames = new ArrayList<>();
        final List<String> nextTaskNames = new ArrayList<>();
        final List<LocalDate> nextDeadlines = new ArrayList<>();
        for (Board board : boards) {
            boardIds.add(board.getId());
            boardTitles.add(board.getTitle());

            int done = 0;
            final List<String> preview = new ArrayList<>();
            // count finished tasks, and keep the first 3 unfinished ones for the card
            for (Task task : board.getTasks()) {
                if (task.getStatus() == TaskStatus.DONE) {
                    done++;
                } else if (preview.size() < 3) {
                    preview.add(task.getName());
                }
            }

            doneCounts.add(done);
            totalCounts.add(board.getTasks().size());
            // one finished task earns one star, and each sticker on the board spent one
            boardStars.add(Math.max(0, done - board.getStickers().size()));
            previewTasks.add(preview);
            memberNames.add(new ArrayList<>(board.getMembers().keySet()));

            final Task next = nextTask(board);
            if (next == null) {
                nextTaskNames.add("");
                nextDeadlines.add(null);
            } else {
                nextTaskNames.add(next.getName());
                nextDeadlines.add(next.getDeadline());
            }
        }

        final LoadDashboardOutputData outputData = new LoadDashboardOutputData(boardIds, boardTitles,
                doneCounts, totalCounts, boardStars, previewTasks, memberNames, nextTaskNames, nextDeadlines);
        presenter.prepareSuccessView(outputData);
    }

    /**
     * Finds the unfinished task with the earliest deadline, which the card shows as "next up".
     *
     * @param board the board to look in
     * @return that task, or null if no unfinished task has a deadline
     */
    private static Task nextTask(Board board) {
        Task next = null;
        for (Task task : board.getTasks()) {
            if (task.getStatus() == TaskStatus.DONE || task.getDeadline() == null) {
                continue;
            }
            if (next == null || task.getDeadline().isBefore(next.getDeadline())) {
                next = task;
            }
        }
        return next;
    }
}
