package use_case.move_task_to_list;

/**
 * The task that was moved and the list it is in now.
 */
public class MoveTaskToListOutputData {
    private final String taskId;
    private final String listName;

    /**
     * Creates the data.
     *
     * @param taskId the task id
     * @param listName the name of the list it is in now
     */
    public MoveTaskToListOutputData(String taskId, String listName) {
        this.taskId = taskId;
        this.listName = listName;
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
     * Returns the name of the list it is in now.
     *
     * @return the name of the list it is in now
     */
    public String getListName() {
        return listName;
    }
}
