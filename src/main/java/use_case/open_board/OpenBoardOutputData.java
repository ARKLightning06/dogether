package use_case.open_board;

import entity.Permission;
import entity.TaskStatus;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The details of the opened board, for the presenter. The task getters return parallel lists:
 * index i in every list is about the same task.
 */
public class OpenBoardOutputData {
    private final String boardId;
    private final String title;
    private final List<OpenBoardTaskData> tasks;
    private final Map<String, Permission> members;
    private final List<OpenBoardStickerData> stickers;
    private final int stars;

    /**
     * Creates the output data.
     *
     * @param boardId the id of the board
     * @param title the board's title
     * @param tasks the details of each task on the board, in board order
     * @param members the board's members and whether they can edit or only view
     * @param stickers the stickers placed on the board
     * @param stars the board stars left to spend (finished tasks minus stickers placed)
     */
    public OpenBoardOutputData(String boardId, String title, List<OpenBoardTaskData> tasks,
                               Map<String, Permission> members, List<OpenBoardStickerData> stickers,
                               int stars) {
        this.boardId = boardId;
        this.title = title;
        this.tasks = new ArrayList<>(tasks);
        this.members = members;
        this.stickers = new ArrayList<>(stickers);
        this.stars = stars;
    }

    /**
     * Returns the id of the board.
     *
     * @return the board id
     */
    public String getBoardId() {
        return boardId;
    }

    /**
     * Returns the board's title.
     *
     * @return the title
     */
    public String getTitle() {
        return title;
    }

    /**
     * Returns a copy of the task ids.
     *
     * @return the task ids
     */
    public List<String> getTaskIds() {
        final List<String> ids = new ArrayList<>();
        for (OpenBoardTaskData task : tasks) {
            ids.add(task.getId());
        }
        return ids;
    }

    /**
     * Returns a copy of the task names.
     *
     * @return the task names
     */
    public List<String> getTaskNames() {
        final List<String> names = new ArrayList<>();
        for (OpenBoardTaskData task : tasks) {
            names.add(task.getName());
        }
        return names;
    }

    /**
     * Returns a copy of the task descriptions.
     *
     * @return the task descriptions
     */
    public List<String> getTaskDescriptions() {
        final List<String> descriptions = new ArrayList<>();
        for (OpenBoardTaskData task : tasks) {
            descriptions.add(task.getDescription());
        }
        return descriptions;
    }

    /**
     * Returns a copy of the task deadlines. A task with no deadline has null.
     *
     * @return the task deadlines
     */
    public List<LocalDate> getTaskDeadlines() {
        final List<LocalDate> deadlines = new ArrayList<>();
        for (OpenBoardTaskData task : tasks) {
            deadlines.add(task.getDeadline());
        }
        return deadlines;
    }

    /**
     * Returns a copy of the task statuses.
     *
     * @return the task statuses
     */
    public List<TaskStatus> getTaskStatuses() {
        final List<TaskStatus> statuses = new ArrayList<>();
        for (OpenBoardTaskData task : tasks) {
            statuses.add(task.getStatus());
        }
        return statuses;
    }

    /**
     * Returns a copy of the assignees of each task.
     *
     * @return the task assignees
     */
    public List<List<String>> getTaskAssignees() {
        final List<List<String>> assignees = new ArrayList<>();
        for (OpenBoardTaskData task : tasks) {
            assignees.add(task.getAssignees());
        }
        return assignees;
    }

    /**
     * Returns the list each task is in, in task order. An entry is null when the
     * list should be worked out from the task's assignees.
     *
     * @return the task list names
     */
    public List<String> getTaskListNames() {
        final List<String> listNames = new ArrayList<>();
        for (OpenBoardTaskData task : tasks) {
            listNames.add(task.getListName());
        }
        return listNames;
    }

    /**
     * Returns a copy of the task colours.
     *
     * @return the task colours
     */
    public List<String> getTaskColours() {
        final List<String> colours = new ArrayList<>();
        for (OpenBoardTaskData task : tasks) {
            colours.add(task.getColour());
        }
        return colours;
    }

    /**
     * Returns a copy of the board's members.
     *
     * @return the members and their permissions
     */
    public Map<String, Permission> getMembers() {
        // A HashMap, not Map.copyOf: the board screen looks up the current user before it knows who
        // that is, and Map.copyOf throws on get(null) where a HashMap just returns null.
        return new HashMap<>(members);
    }

    /**
     * Returns the stickers placed on the board.
     *
     * @return a copy of the stickers, in the order they were placed
     */
    public List<OpenBoardStickerData> getStickers() {
        return new ArrayList<>(stickers);
    }

    /**
     * Returns the board stars left to spend on stickers.
     *
     * @return the stars
     */
    public int getStars() {
        return stars;
    }
}
