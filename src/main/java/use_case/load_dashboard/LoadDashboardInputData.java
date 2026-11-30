package use_case.load_dashboard;

/**
  Input for the load dashboard use case: the user whose boards to load.
 */
public class LoadDashboardInputData {
    private final String username;

    /**
      Creates the input data.
      @param username the logged-in user's username
     */
    public LoadDashboardInputData(String username) {
        this.username = username;
    }

    /**
     Returns the username of the user loading their dashboard.
     @return the username
     */
    public String getUsername() {
        return username;
    }

}
