package app;

import entity.Board;
import entity.Task;
import entity.TaskStatus;
import interface_adapter.board.BoardViewModel;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Stands in for Vida's Open board presenter until it exists: copies a board into
 * BoardViewModel the way the board view expects. A task with one assignee goes in
 * that person's list, and a task with several goes in "Shared".
 */
final class BoardLoader {
    private BoardLoader() {
    }

    /**
     * Fills the board view model with the board's title, tasks, members and stars.
     *
     * @param board the board to show
     * @param viewModel the board view model to fill
     */
    static void openBoard(Board board, BoardViewModel viewModel) {
        final List<String> ids = new ArrayList<>();
        final List<String> names = new ArrayList<>();
        final List<String> lists = new ArrayList<>();
        final List<LocalDate> deadlines = new ArrayList<>();
        final List<TaskStatus> statuses = new ArrayList<>();
        final List<List<String>> assignees = new ArrayList<>();
        for (Task task : board.getTasks()) {
            ids.add(task.getId());
            names.add(task.getName());
            if (task.getAssignees().size() == 1) {
                lists.add(task.getAssignees().get(0) + "'s list");
            } else {
                lists.add("Shared");
            }
            deadlines.add(task.getDeadline());
            statuses.add(task.getStatus());
            assignees.add(task.getAssignees());
        }
        viewModel.setBoardId(board.getId());
        viewModel.setTitle(board.getTitle());
        viewModel.setTaskIds(ids);
        viewModel.setTaskNames(names);
        viewModel.setTaskListNames(lists);
        viewModel.setTaskDeadlines(deadlines);
        viewModel.setTaskStatuses(statuses);
        viewModel.setTaskAssignees(assignees);
        viewModel.setMembers(board.getMembers());
        viewModel.setStars(starsLeft(board));
        viewModel.setError("");
        viewModel.firePropertyChanged();
    }

    /**
     * Works out the board's stars the same way the sticker use cases do:
     * one star per finished task (status DONE), minus one per sticker placed.
     *
     * @param board the board
     * @return the stars left to spend, never below 0
     */
    static int starsLeft(Board board) {
        int done = 0;
        for (Task task : board.getTasks()) {
            if (task.getStatus() == TaskStatus.DONE) {
                done++;
            }
        }
        return Math.max(0, done - board.getStickers().size());
    }
}
