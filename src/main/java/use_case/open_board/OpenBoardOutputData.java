package use_case.open_board;

import entity.Permission;
import entity.TaskStatus;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * The details of the opened board, for the presenter. The task lists are parallel:
 * index i in every list is about the same task.
 */
public class OpenBoardOutputData {
    private final String boardId;
    private final String title;
    private final List<String> taskIds;
    private final List<String> taskNames;
    private final List<String> taskDescriptions;
    private final List<LocalDate> taskDeadlines;
    private final List<TaskStatus> taskStatuses;
    private final List<List<String>> taskAssignees;
    private final List<String> taskColours;
    private final Map<String, Permission> members;

    /**
     * Creates the output data.
     *
     * @param boardId the id of the board
     * @param title the board's title
     * @param taskIds the ids of the board's tasks
     * @param taskNames each task's name
     * @param taskDescriptions each task's description
     * @param taskDeadlines each task's deadline, or null if it has none
     * @param taskStatuses each task's status
     * @param taskAssignees the usernames assigned to each task
     * @param taskColours each task's colour
     * @param members the board's members and whether they can edit or only view
     */
    public OpenBoardOutputData(String boardId, String title, List<String> taskIds, List<String> taskNames,
                               List<String> taskDescriptions, List<LocalDate> taskDeadlines,
                               List<TaskStatus> taskStatuses, List<List<String>> taskAssignees,
                               List<String> taskColours, Map<String, Permission> members) {
        this.boardId = boardId;
        this.title = title;
        this.taskIds = taskIds;
        this.taskNames = taskNames;
        this.taskDescriptions = taskDescriptions;
        this.taskDeadlines = taskDeadlines;
        this.taskStatuses = taskStatuses;
        this.taskAssignees = taskAssignees;
        this.taskColours = taskColours;
        this.members = members;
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
        return List.copyOf(taskIds);
    }

    /**
     * Returns a copy of the task names.
     *
     * @return the task names
     */
    public List<String> getTaskNames() {
        return List.copyOf(taskNames);
    }

    /**
     * Returns a copy of the task descriptions.
     *
     * @return the task descriptions
     */
    public List<String> getTaskDescriptions() {
        return new ArrayList<>(taskDescriptions);
    }

    /**
     * Returns a copy of the task deadlines. A task with no deadline has null.
     *
     * @return the task deadlines
     */
    public List<LocalDate> getTaskDeadlines() {
        return new ArrayList<>(taskDeadlines);
    }

    /**
     * Returns a copy of the task statuses.
     *
     * @return the task statuses
     */
    public List<TaskStatus> getTaskStatuses() {
        return List.copyOf(taskStatuses);
    }

    /**
     * Returns a copy of the assignees of each task.
     *
     * @return the task assignees
     */
    public List<List<String>> getTaskAssignees() {
        return new ArrayList<>(taskAssignees);
    }

    /**
     * Returns a copy of the task colours.
     *
     * @return the task colours
     */
    public List<String> getTaskColours() {
        return new ArrayList<>(taskColours);
    }

    /**
     * Returns a copy of the board's members.
     *
     * @return the members and their permissions
     */
    public Map<String, Permission> getMembers() {
        return Map.copyOf(members);
    }

}
