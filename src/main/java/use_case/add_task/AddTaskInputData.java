package use_case.add_task;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The input data for the Add Task use case.
 */
public class AddTaskInputData {
    private final String username;
    private final String boardId;
    private final String name;
    private final String description;
    private final LocalDate deadline;
    private final String colour;
    private final List<String> assignees;
    private final String listName;

    /**
     * Constructs the input data for creating a task.
     *
     * @param username the username of the user creating the task
     * @param boardId the ID of the board receiving the task
     * @param name the task name
     * @param description the task description
     * @param deadline the task deadline, or null if none
     * @param colour the task colour
     * @param assignees the usernames assigned to the task
     */
    public AddTaskInputData(String username, String boardId, String name,
                            String description, LocalDate deadline, String colour,
                            List<String> assignees) {
        this(username, boardId, name, description, deadline, colour, assignees, null);
    }

    /**
     * Constructs the input data for creating a task in a chosen list.
     *
     * @param username the username of the user creating the task
     * @param boardId the ID of the board receiving the task
     * @param name the task name
     * @param description the task description
     * @param deadline the task deadline, or null if none
     * @param colour the task colour
     * @param assignees the usernames assigned to the task
     * @param listName the list to put the task in, or null for its default list
     */
    public AddTaskInputData(String username, String boardId, String name,
                            String description, LocalDate deadline, String colour,
                            List<String> assignees, String listName) {
        this.listName = listName;
        this.username = username;
        this.boardId = boardId;
        this.name = name;
        this.description = description;
        this.deadline = deadline;
        this.colour = colour;
        this.assignees = assignees == null ? null : Collections.unmodifiableList(new ArrayList<>(assignees));
    }

    /**
     * Returns the username of the user creating the task.
     *
     * @return the username
     */
    public String getUsername() {
        return username;
    }

    /**
     * Returns the board ID.
     *
     * @return the board ID
     */
    public String getBoardId() {
        return boardId;
    }

    /**
     * Returns the task name.
     *
     * @return the task name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the task description.
     *
     * @return the task description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Returns the task deadline.
     *
     * @return the deadline, or null if none
     */
    public LocalDate getDeadline() {
        return deadline;
    }

    /**
     * Returns the task colour.
     *
     * @return the colour
     */
    public String getColour() {
        return colour;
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
     * Returns the list chosen for the task.
     *
     * @return the list name, or null to leave the task in its default list
     */
    public String getListName() {
        return listName;
    }
}
