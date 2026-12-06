package use_case.undo_complete_task;

import entity.TaskStatus;

/**
 * The task's status after a completion was taken back.
 */
public class UndoCompleteTaskOutputData {
    private final String taskId;
    private final TaskStatus status;

    /**
     * Creates the result of a successful undo.
     *
     * @param taskId the task id
     * @param status the task's status now
     */
    public UndoCompleteTaskOutputData(String taskId, TaskStatus status) {
        this.taskId = taskId;
        this.status = status;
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
     * Returns the task's status now.
     *
     * @return the task status
     */
    public TaskStatus getStatus() {
        return status;
    }
}
