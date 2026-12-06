package use_case;

import entity.Board;
import entity.Task;
import entity.TaskStatus;

/**
 * The board's star rule: every finished task earns one star and every sticker placed
 * spends one. A finished task can't be reopened once its star has been spent, because
 * the board would then have more stickers than stars earned and new stars would be hidden.
 */
public final class StarRules {
    /** Shown when undoing a completion would take back a star that was already spent. */
    public static final String STAR_SPENT_ON_UNDO =
            "This task's star was already spent on a sticker, so it can't be reopened.";
    /** Shown when adding people to a finished task would take back a spent star. */
    public static final String STAR_SPENT_ON_EDIT =
            "This task's star was already spent on a sticker, so it can't be reopened by adding people.";

    private StarRules() {
    }

    /**
     * Counts the board's finished tasks, which is how many stars it has earned.
     *
     * @param board the board
     * @return the number of tasks whose status is DONE
     */
    public static int finishedTasks(Board board) {
        int done = 0;
        for (Task task : board.getTasks()) {
            if (task.getStatus() == TaskStatus.DONE) {
                done++;
            }
        }
        return done;
    }

    /**
     * Returns whether a change would take back a star that was already spent: the
     * change leaves fewer finished tasks than before, and fewer than the stickers placed.
     *
     * @param before the board before the change
     * @param after the board after the change
     * @return true if the change should be refused
     */
    public static boolean takesBackASpentStar(Board before, Board after) {
        final int doneAfter = finishedTasks(after);
        return doneAfter < finishedTasks(before) && doneAfter < after.getStickers().size();
    }
}
