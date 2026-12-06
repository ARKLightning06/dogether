package use_case.move_task_to_list;

/**
 * Input data for moving a task into a list.
 */
public class MoveTaskToListInputData {
    private final String username;
    private final String boardId;
    private final String taskId;
    private final String listName;

    /**
     * Creates the data.
     *
     * @param username the member moving the task
     * @param boardId the board id
     * @param taskId the task id
     * @param listName the list to move it into
     */
    public MoveTaskToListInputData(String username, String boardId, String taskId, String listName) {
        this.username = username;
        this.boardId = boardId;
        this.taskId = taskId;
        this.listName = listName;
    }

    /**
     * Returns the member moving the task.
     *
     * @return the member moving the task
     */
    public String getUsername() {
        return username;
    }

    /**
     * Returns the board id.
     *
     * @return the board id
     */
    public String getBoardId() {
        return boardId;
    }

    /**
     * Returns the task id.
     *
     * @return the task id
     */
    public String getTaskId() {
        return taskId;
    }

    /**
     * Returns the list to move it into.
     *
     * @return the list to move it into
     */
    public String getListName() {
        return listName;
    }
}
