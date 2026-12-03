package use_case.load_dashboard;

/**
 * Output boundary for the load dashboard use case. The presenter implements this.
 */
public interface LoadDashboardOutputBoundary {
    /**
     Shows the user's boards. An empty list means the user has no boards yet.
     @param outputData the IDs and titles of the user's boards
     */
    void prepareSuccessView(LoadDashboardOutputData outputData);

    /**
     Shows an error when the boards couldn't be loaded.
      @param errorMessage the message to show the user
     */
    void prepareFailView(String errorMessage);
}
