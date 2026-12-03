package use_case.complete_task;

import entity.TaskStatus;

/**
 * Completion progress for the task, not the entire board.
 */
public class CompleteTaskOutputData {
    private final String taskId;
    private final int completedCount;
    private final int assignedCount;
    private final boolean fullyComplete;
    private final TaskStatus status;

    /**
     * Creates the result of a successful completion.
     *
     * @param taskId the completed task identifier
     * @param completedCount the number of assignees who have completed the task
     * @param assignedCount the total number of task assignees
     * @param fullyComplete whether all assignees have completed the task
     * @param status the task's updated workflow status
     */
    public CompleteTaskOutputData(String taskId, int completedCount,
                                  int assignedCount, boolean fullyComplete, TaskStatus status) {
        this.taskId = taskId;
        this.completedCount = completedCount;
        this.assignedCount = assignedCount;
        this.fullyComplete = fullyComplete;
        this.status = status;
    }


    /**
     * Returns the task identifier.
     *
     * @return the task identifier
     */
    public String getTaskId() {
        return taskId;
    }

    /**
     * Returns the number of completed assignees.
     *
     * @return the number of completed assignees
     */
    public int getCompletedCount() {
        return completedCount;
    }

    /**
     * Returns the total number of assignees.
     *
     * @return the total number of assignees
     */
    public int getAssignedCount() {
        return assignedCount;
    }

    /**
     * Returns the task's updated workflow status.
     *
     * @return the updated task status
     */
    public TaskStatus getStatus() {
        return status;
    }

    /**
     * Returns whether every assignee has completed the task.
     *
     * @return whether every assignee has completed the task
     */
    public boolean isFullyComplete() {
        return fullyComplete;
    }
}
