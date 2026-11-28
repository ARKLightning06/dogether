package interface_adapter.login;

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
        this.dashboardViewModel.notifyStateChanged();

        this.viewManagerModel.setState(dashboardViewModel.VIEW_NAME);
        this.viewManagerModel.notifyStateChanged();
    }

    public void prepareFailView(String errorMessage) {
        final LoginState loginState = loginViewModel.getState();
        loginState.setError(errorMessage);
        loginViewModel.notifyStateChanged();
    }
}
