package interface_adapter.logout;

import interface_adapter.ViewManagerModel;
import interface_adapter.dashboard.DashboardState;
import interface_adapter.dashboard.DashboardViewModel;
import interface_adapter.login.LoginState;
import interface_adapter.login.LoginViewModel;
import use_case.logout.LogoutOutputBoundary;
import use_case.logout.LogoutOutputData;

/**
 * The Presenter for logging out.
 */

public class LogoutPresenter implements LogoutOutputBoundary {

    private final DashboardViewModel dashboardViewModel;
    private final LoginViewModel loginViewModel;
    private final ViewManagerModel viewManagerModel;

    public LogoutPresenter(DashboardViewModel dashboardViewModel, LoginViewModel loginViewModel,
                           ViewManagerModel viewManagerModel) {
        this.dashboardViewModel = dashboardViewModel;
        this.loginViewModel = loginViewModel;
        this.viewManagerModel = viewManagerModel;
    }


    public void prepareSuccessView(LogoutOutputData logoutOutputData) {
        final DashboardState dashboardState = dashboardViewModel.getState();
        dashboardState.setUsername("");
        dashboardViewModel.setState(dashboardState);
        dashboardViewModel.firePropertyChanged();

        final LoginState loginState = loginViewModel.getState();
        loginState.setUsername(logoutOutputData.getUsername());
        loginState.setPassword("");
        loginViewModel.setState(loginState);
        loginViewModel.firePropertyChanged();

        this.viewManagerModel.setActiveViewName(LoginViewModel.VIEW_NAME);
        this.viewManagerModel.firePropertyChanged();
    }
}
