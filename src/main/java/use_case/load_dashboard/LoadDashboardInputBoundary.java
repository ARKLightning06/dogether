package use_case.load_dashboard;

/**
  Input boundary for the load dashboard use case. The controller calls this.
 */
public interface LoadDashboardInputBoundary {
    /**
     Loads the dashboard for the given user
     @param inputData the user whose boards to load
     */
    void execute(LoadDashboardInputData inputData);
}
