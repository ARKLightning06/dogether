package use_case.open_board;

import entity.TaskStatus;
import java.time.LocalDate;
import java.util.List;

/**
 * The details of one task on the opened board, so the interactor can pass the board's tasks
 * to the output data as one list instead of seven separate ones.
 */
public class OpenBoardTaskData {
    private final String id;
    private final String name;
    private final String description;
    private final LocalDate deadline;
    private final TaskStatus status;
    private final List<String> assignees;
    private final String colour;
    private final String listName;

    /**
     * Creates the details of one task.
     *
     * @param id the task's id
     * @param name the task's name
     * @param description the task's description
     * @param deadline the task's deadline, or null if it has none
     * @param status the task's status
     * @param assignees the usernames assigned to the task
     * @param colour the task's colour
     */
    public OpenBoardTaskData(String id, String name, String description, LocalDate deadline,
                             TaskStatus status, List<String> assignees, String colour) {
        this(id, name, description, deadline, status, assignees, colour, null);
    }

    /**
     * Creates the details of one task, including the list it is in.
     *
     * @param id the task's id
     * @param name the task's name
     * @param description the task's description
     * @param deadline the task's deadline, or null if it has none
     * @param status the task's status
     * @param assignees the usernames assigned to the task
     * @param colour the task's colour
     * @param listName the name of the task's list, or null to work it out from the assignees
     */
    public OpenBoardTaskData(String id, String name, String description, LocalDate deadline,
                             TaskStatus status, List<String> assignees, String colour, String listName) {
        this.listName = listName;
        this.id = id;
        this.name = name;
        this.description = description;
        this.deadline = deadline;
        this.status = status;
        this.assignees = assignees;
        this.colour = colour;
    }

    /**
     * Returns the task's id.
     *
     * @return the id
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the task's name.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the task's description.
     *
     * @return the description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Returns the task's deadline.
     *
     * @return the deadline, or null if it has none
     */
    public LocalDate getDeadline() {
        return deadline;
    }

    /**
     * Returns the task's status.
     *
     * @return the status
     */
    public TaskStatus getStatus() {
        return status;
    }

    /**
     * Returns the usernames assigned to the task.
     *
     * @return the assignees
     */
    public List<String> getAssignees() {
        return assignees;
    }

    /**
     * Returns the task's colour.
     *
     * @return the colour
     */
    public String getColour() {
        return colour;
    }

    /**
     * Returns the name of the task's list.
     *
     * @return the list name, or null if it should be worked out from the assignees
     */
    public String getListName() {
        return listName;
    }
}
