package interface_adapter.login;

import interface_adapter.ViewManagerModel;
import interface_adapter.dashboard.DashboardViewModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.login.LoginOutputData;
import use_case.signup.SignupOutputData;
import view.DashboardView;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class LoginPresenterTest {
    private DashboardViewModel dashboardViewModel;
    private LoginViewModel loginViewModel;
    private ViewManagerModel viewManagerModel;
    private LoginPresenter loginPresenter;

    @BeforeEach
    void setUp() {
        dashboardViewModel = new DashboardViewModel();
        loginViewModel = new LoginViewModel();
        viewManagerModel = new ViewManagerModel();
        loginPresenter = new LoginPresenter(loginViewModel, dashboardViewModel, viewManagerModel);
    }

    @Test
    void testPrepareFailView() {
        loginPresenter.prepareFailView("Incorrect Password");

        assertEquals("Incorrect Password", loginViewModel.getState().getError());
    }

    @Test
    void testPrepareSuccessView() {
        loginPresenter.prepareSuccessView(new LoginOutputData("ehinomen"));

        assertEquals("ehinomen", dashboardViewModel.getState().getUsername());
        assertEquals(DashboardViewModel.VIEW_NAME, viewManagerModel.getActiveViewName());
    }
}
