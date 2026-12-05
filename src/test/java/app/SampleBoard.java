package app;

import entity.Board;
import entity.Permission;
import entity.Task;
import entity.TaskFactory;
import entity.TaskStatus;
import java.time.LocalDate;
import java.util.List;

/**
 * A sample board with a few tasks, used when the app runs without Firebase.
 */
final class SampleBoard {
    /** The sample board's id. */
    static final String ID = "demo-board";

    private SampleBoard() {
    }

    /**
     * Creates the sample board, owned by the given user, with two teammates and six tasks:
     * two done, one in progress and three to do.
     *
     * @param user the user who owns the board
     * @return the sample board
     */
    static Board create(String user) {
        final Board board = new Board(ID, "CSC207 Study Group", user);
        board.addMember(user, Permission.EDIT);
        board.addMember("andrew", Permission.EDIT);
        board.addMember("marina", Permission.EDIT);

        final TaskFactory tasks = new TaskFactory();
        final LocalDate today = LocalDate.now();
        final Task readme = tasks.create("Finish README", "Use cases section", today.plusDays(1),
                "#F9D5E2", List.of(user, "andrew", "marina"));
        final Task uml = tasks.create("Update UML diagram", "", today.plusDays(2), "#D3E6F9", List.of("andrew"));
        final Task filterTests = tasks.create("Write filter tests", "", today.plusDays(3), "#C9EEDD", List.of(user));
        final Task buildTask = tasks.create("Build board view", "", today.plusDays(4), "#DEDAFB", List.of(user));
        final Task stickers = tasks.create("Pick sticker packs", "", today.plusDays(5), "#FBE3B2", List.of("marina"));
        final Task room = tasks.create("Book study room", "", today, "#FBE3B2", List.of(user, "andrew"));
        for (Task task : List.of(readme, uml, filterTests, buildTask, stickers, room)) {
            board.addTask(task);
        }
        filterTests.markCompleteBy(user);
        room.markCompleteBy(user);
        room.markCompleteBy("andrew");
        buildTask.update(buildTask.getName(), buildTask.getDescription(), buildTask.getDeadline(),
                buildTask.getColour(), buildTask.getAssignees(), TaskStatus.IN_PROGRESS);
        return board;
    }
}
