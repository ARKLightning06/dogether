package use_case.complete_task;

/**
 * Input data for completing a task for an individual user.
 */
public class CompleteTaskInputData {
    private final String username;
    private final String boardId;
    private final String taskId;

    /**
     * Creates a request to record one member's completion.
     *
     * @param username the acting board member
     * @param boardId the board identifier
     * @param taskId the task identifier
     */
    public CompleteTaskInputData(String username, String boardId, String taskId) {
        this.username = username;
        this.boardId = boardId;
        this.taskId = taskId;
    }

    /**
     * Returns the acting username.
     *
     * @return the acting username
     */
    public String getUsername() {
        return username;
    }

    /**
     * Returns the board identifier.
     *
     * @return the board identifier
     */
    public String getBoardId() {
        return boardId;
    }

    /**
     * Returns the task identifier.
     *
     * @return the task identifier
     */
    public String getTaskId() {
        return taskId;
    }
}
