package use_case.undo_complete_task;

/**
 * Input data for taking back one member's completion of a task.
 */
public class UndoCompleteTaskInputData {
    private final String username;
    private final String boardId;
    private final String taskId;

    /**
     * Creates a request to undo one member's completion.
     *
     * @param username the member undoing their completion
     * @param boardId the board id
     * @param taskId the task id
     */
    public UndoCompleteTaskInputData(String username, String boardId, String taskId) {
        this.username = username;
        this.boardId = boardId;
        this.taskId = taskId;
    }

    /**
     * Returns the member undoing their completion.
     *
     * @return the username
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
}
