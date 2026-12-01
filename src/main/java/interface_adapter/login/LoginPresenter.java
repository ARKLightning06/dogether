package interface_adapter.login;

import interface_adapter.ViewManagerModel;
import interface_adapter.dashboard.DashboardState;
import interface_adapter.dashboard.DashboardViewModel;
import use_case.login.LoginOutputBoundary;
import use_case.login.LoginOutputData;
import use_case.logout.LogoutOutputBoundary;

public class LoginPresenter implements LoginOutputBoundary {
    private final LoginViewModel loginViewModel;
    private final DashboardViewModel dashboardViewModel;
    private final ViewManagerModel viewManagerModel;

    public LoginPresenter (LoginViewModel loginViewModel, DashboardViewModel dashboardViewModel,
                           ViewManagerModel viewManagerModel){
        this.loginViewModel = loginViewModel;
        this.dashboardViewModel = dashboardViewModel;
        this.viewManagerModel = viewManagerModel;
    }

    public void prepareSuccessView(LoginOutputData loginOutputData) {
        final DashboardState dashboardState = dashboardViewModel.getState();
        dashboardState.setUsername((loginOutputData.getUsername()));
        this.dashboardViewModel.firePropertyChanged();

        this.viewManagerModel.setActiveViewName(dashboardViewModel.VIEW_NAME);
        this.viewManagerModel.firePropertyChanged();
    }

    public void prepareFailView(String errorMessage) {
        final LoginState loginState = loginViewModel.getState();
        loginState.setError(errorMessage);
        loginViewModel.firePropertyChanged();
    }
}
