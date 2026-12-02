package interface_adapter.login;

import interface_adapter.ViewManagerModel;
import interface_adapter.dashboard.DashboardViewModel;
import interface_adapter.load_dashboard.LoadDashboardController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.login.LoginOutputData;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class LoginPresenterTest {
    private DashboardViewModel dashboardViewModel;
    private LoginViewModel loginViewModel;
    private ViewManagerModel viewManagerModel;
    private LoginPresenter loginPresenter;
    private String loadedUsername;

    @BeforeEach
    void setUp() {
        loadedUsername = null;
        dashboardViewModel = new DashboardViewModel();
        loginViewModel = new LoginViewModel();
        viewManagerModel = new ViewManagerModel();

        LoadDashboardController fakeLoadDashboard =
                new LoadDashboardController(inputData -> loadedUsername = inputData.getUsername());

        loginPresenter = new LoginPresenter(loginViewModel, dashboardViewModel, viewManagerModel,
                fakeLoadDashboard);
    }

    @Test
    void testPrepareFailView() {
        loginPresenter.prepareFailView("Incorrect Password");

        assertEquals("Incorrect Password", loginViewModel.getState().getError());
        assertNull(loadedUsername);
    }

    @Test
    void testPrepareSuccessView() {
        loginPresenter.prepareSuccessView(new LoginOutputData("ehinomen"));

        assertEquals("ehinomen", dashboardViewModel.getState().getUsername());
        assertEquals(DashboardViewModel.VIEW_NAME, viewManagerModel.getActiveViewName());
        assertEquals("ehinomen", loadedUsername);
    }
}
