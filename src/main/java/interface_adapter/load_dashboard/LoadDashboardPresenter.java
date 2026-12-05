package interface_adapter.load_dashboard;

import interface_adapter.ViewManagerModel;
import interface_adapter.dashboard.DashboardState;
import interface_adapter.dashboard.DashboardViewModel;
import use_case.load_dashboard.LoadDashboardOutputBoundary;
import use_case.load_dashboard.LoadDashboardOutputData;

import java.util.ArrayList;

/**
 * Presenter for the load dashboard use case. Puts the user's boards (or an error)
 * into the DashboardViewModel and switches the app to the dashboard screen.
 */
public class LoadDashboardPresenter implements LoadDashboardOutputBoundary {
    private final DashboardViewModel dashboardViewModel;
    private final ViewManagerModel viewManagerModel;

    /**
     * Creates the presenter.
     *
     * @param dashboardViewModel the view model the dashboard screen listens to
     * @param viewManagerModel switches which screen is showing
     */
    public LoadDashboardPresenter(DashboardViewModel dashboardViewModel, ViewManagerModel viewManagerModel) {
        this.dashboardViewModel = dashboardViewModel;
        this.viewManagerModel = viewManagerModel;
    }

    /**
     * Shows the user's boards on the dashboard and clears any old error.
     *
     * @param outputData the IDs and titles of the user's boards
     */
    @Override
    public void prepareSuccessView(LoadDashboardOutputData outputData) {
        DashboardState dashboardState = dashboardViewModel.getState();
        dashboardState.setBoardIds(outputData.getBoardIds());
        dashboardState.setBoardTitles(outputData.getBoardTitles());
        dashboardState.setDoneCounts(outputData.getDoneCounts());
        dashboardState.setTotalCounts(outputData.getTotalCounts());
        dashboardState.setBoardStars(outputData.getBoardStars());
        dashboardState.setPreviewTasks(outputData.getPreviewTasks());
        dashboardState.setMemberNames(outputData.getMemberNames());
        dashboardState.setNextTaskNames(outputData.getNextTaskNames());
        dashboardState.setNextDeadlines(outputData.getNextDeadlines());
        dashboardState.setError("");
        dashboardViewModel.firePropertyChanged();

        viewManagerModel.setActiveViewName(DashboardViewModel.VIEW_NAME);
        viewManagerModel.firePropertyChanged();
    }

    /**
     * Shows an error on the dashboard and clears the old board list,
     * so stale boards don't appear next to the error.
     *
     * @param errorMessage the message to show the user
     */
    @Override
    public void prepareFailView(String errorMessage) {
        DashboardState dashboardState = dashboardViewModel.getState();
        dashboardState.setError(errorMessage);
        dashboardState.setBoardIds(new ArrayList<>());
        dashboardState.setBoardTitles(new ArrayList<>());
        dashboardState.setDoneCounts(new ArrayList<>());
        dashboardState.setTotalCounts(new ArrayList<>());
        dashboardState.setBoardStars(new ArrayList<>());
        dashboardState.setPreviewTasks(new ArrayList<>());
        dashboardState.setMemberNames(new ArrayList<>());
        dashboardState.setNextTaskNames(new ArrayList<>());
        dashboardState.setNextDeadlines(new ArrayList<>());
        dashboardViewModel.firePropertyChanged();

        viewManagerModel.setActiveViewName(DashboardViewModel.VIEW_NAME);
        viewManagerModel.firePropertyChanged();
    }
}
