package interface_adapter.board;

import java.awt.Point;
import java.util.Collections;
import java.util.List;

/**
 * State shown on the board screen. Presenters fill it in through
 * BoardViewModel, and the board view reads it when it redraws.
 */
public class BoardState {
    private String boardId = "";
    private String title = "";
    private List<String> taskIds = Collections.emptyList();
    private List<String> taskNames = Collections.emptyList();
    private int completedCount;
    private int totalCount;
    private List<String> placementIds = Collections.emptyList();
    private List<String> imageUrls = Collections.emptyList();
    private List<Point> positions = Collections.emptyList();
    private String error = "";
    private String completionLabel = "";

    // Result of the most recent successful Complete Task operation.
    private String lastCompletedTaskId;
    private int lastTaskCompletedCount;
    private int lastTaskAssignedCount;
    private boolean lastTaskFullyComplete;

    public String getBoardId() {
        return boardId;
    }

    public void setBoardId(String boardId) {
        this.boardId = boardId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public List<String> getTaskIds() {
        return taskIds;
    }

    public void setTaskIds(List<String> taskIds) {
        this.taskIds = taskIds;
    }

    public List<String> getTaskNames() {
        return taskNames;
    }

    public void setTaskNames(List<String> taskNames) {
        this.taskNames = taskNames;
    }

    public int getCompletedCount() {
        return completedCount;
    }

    public void setCompletedCount(int completedCount) {
        this.completedCount = completedCount;
    }

    public int getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(int totalCount) {
        this.totalCount = totalCount;
    }

    public List<String> getPlacementIds() {
        return placementIds;
    }

    public void setPlacementIds(List<String> placementIds) {
        this.placementIds = placementIds;
    }

    public List<String> getImageUrls() {
        return imageUrls;
    }

    public void setImageUrls(List<String> imageUrls) {
        this.imageUrls = imageUrls;
    }

    public List<Point> getPositions() {
        return positions;
    }

    public void setPositions(List<Point> positions) {
        this.positions = positions;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public String getCompletionLabel() {
        return completionLabel;
    }

    public void setCompletionLabel(String completionLabel) {
        this.completionLabel = completionLabel;
    }

    /**
     * Stores the latest task-specific completion result independently of board-wide progress.
     *
     * @param taskId the completed task identifier
     * @param completed the number of completed assignees
     * @param assigned the number of assigned members
     * @param fullyComplete whether all assignees have completed the task
     */
    public void setLastTaskCompletion(String taskId, int completed, int assigned,
                                      boolean fullyComplete) {
        this.lastCompletedTaskId = taskId;
        this.lastTaskCompletedCount = completed;
        this.lastTaskAssignedCount = assigned;
        this.lastTaskFullyComplete = fullyComplete;
    }

    /**
     * Clears the latest task completion result.
     */
    public void clearLastTaskCompletion() {
        setLastTaskCompletion(null, 0, 0, false);
    }

    /**
     * Returns the latest completed task identifier, or null if absent.
     *
     * @return the latest completed task identifier, or null if absent
     */
    public String getLastCompletedTaskId() {
        return lastCompletedTaskId;
    }

    /**
     * Returns the latest task's completed assignee count.
     *
     * @return the latest task's completed assignee count
     */
    public int getLastTaskCompletedCount() {
        return lastTaskCompletedCount;
    }

    /**
     * Returns the latest task's total assignee count.
     *
     * @return the latest task's total assignee count
     */
    public int getLastTaskAssignedCount() {
        return lastTaskAssignedCount;
    }

    /**
     * Returns whether the latest task is fully complete.
     *
     * @return whether the latest task is fully complete
     */
    public boolean isLastTaskFullyComplete() {
        return lastTaskFullyComplete;
    }
}
