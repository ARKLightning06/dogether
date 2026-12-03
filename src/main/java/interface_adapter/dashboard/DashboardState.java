package interface_adapter.dashboard;

import java.util.ArrayList;
import java.util.List;

/** What the dashboard screen shows: the user's boards and any error. */
public class DashboardState {

    private List<String> boardIds = new ArrayList<>();

    private List<String> boardTitles = new ArrayList<>();

    private String error = "";

    private String username = "";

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

}
