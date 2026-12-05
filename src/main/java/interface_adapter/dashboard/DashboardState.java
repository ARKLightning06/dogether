package interface_adapter.dashboard;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** What the dashboard screen shows: the user's boards and any error. */
public class DashboardState {
    //the fields

    private List<String> boardIds = new ArrayList<>();
    private List<String> boardTitles = new ArrayList<>();
    private String error = "";
    private String username = "";
    private List<Integer> doneCounts = new ArrayList<>();
    private List<Integer> totalCounts = new ArrayList<>();
    private List<Integer> boardStars = new ArrayList<>();
    private List<List<String>> memberNames = new ArrayList<>();
    private List<List<String>> previewTasks = new ArrayList<>();
    private List<String> nextTaskNames = new ArrayList<>();
    private List<LocalDate> nextDeadlines = new ArrayList<>();

    //the getters

    public List<String> getBoardIds() {
        return boardIds;
    }

    public List<String> getBoardTitles() {
        return boardTitles;
    }

    public String getError() {
        return error;
    }

    public String getUsername() {
        return username;
    }

    public List<Integer> getDoneCounts() {
        return doneCounts;
    }

    public List<Integer> getTotalCounts() {
        return totalCounts; }

    public List<Integer> getBoardStars() {
        return boardStars;
    }

    public List<List<String>> getMemberNames() {
        return memberNames;
    }

    public List<List<String>> getPreviewTasks() {
        return previewTasks;
    }

    //the setters

    public void setBoardIds(List<String> boardIds) {
        this.boardIds = boardIds;
    }

    public void setBoardTitles(List<String> boardTitles) {
        this.boardTitles = boardTitles;
    }

    public void setError(String error) {
        this.error = error;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setDoneCounts(List<Integer> doneCounts) {
        this.doneCounts = doneCounts;
    }

    public void setTotalCounts(List<Integer> totalCounts) {
        this.totalCounts = totalCounts;
    }

    public void setBoardStars(List<Integer> boardStars) {
        this.boardStars = boardStars;
    }

    public void setMemberNames(List<List<String>> memberNames) {
        this.memberNames = memberNames;
    }

    public void setPreviewTasks(List<List<String>> previewTasks) {
        this.previewTasks = previewTasks;
    }

    public List<String> getNextTaskNames() {
        return nextTaskNames;
    }

    public void setNextTaskNames(List<String> nextTaskNames) {
        this.nextTaskNames = nextTaskNames;
    }

    public List<LocalDate> getNextDeadlines() {
        return nextDeadlines;
    }

    public void setNextDeadlines(List<LocalDate> nextDeadlines) {
        this.nextDeadlines = nextDeadlines;
    }
}
