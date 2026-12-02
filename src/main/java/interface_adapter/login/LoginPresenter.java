package interface_adapter.login;

import interface_adapter.ViewManagerModel;
import interface_adapter.dashboard.DashboardState;
import interface_adapter.dashboard.DashboardViewModel;
import interface_adapter.load_dashboard.LoadDashboardController;
import use_case.login.LoginOutputBoundary;
import use_case.login.LoginOutputData;

/**
 * The Presenter for logging in.
 */

public class LoginPresenter implements LoginOutputBoundary {
    private final LoginViewModel loginViewModel;
    private final DashboardViewModel dashboardViewModel;
    private final ViewManagerModel viewManagerModel;
    private final LoadDashboardController loadDashboardController;

    public LoginPresenter(LoginViewModel loginViewModel, DashboardViewModel dashboardViewModel,
                           ViewManagerModel viewManagerModel, LoadDashboardController loadDashboardController){
        this.loginViewModel = loginViewModel;
        this.dashboardViewModel = dashboardViewModel;
        this.viewManagerModel = viewManagerModel;
        this.loadDashboardController = loadDashboardController;
    }

    public void prepareSuccessView(LoginOutputData loginOutputData) {
        final DashboardState dashboardState = dashboardViewModel.getState();
        dashboardState.setUsername((loginOutputData.getUsername()));
        this.dashboardViewModel.firePropertyChanged();

        this.viewManagerModel.setActiveViewName(DashboardViewModel.VIEW_NAME);
        this.viewManagerModel.firePropertyChanged();

        this.loadDashboardController.execute(loginOutputData.getUsername());
    }

    public void prepareFailView(String errorMessage) {
        final LoginState loginState = loginViewModel.getState();
        loginState.setError(errorMessage);
        loginViewModel.firePropertyChanged();
    }
}
