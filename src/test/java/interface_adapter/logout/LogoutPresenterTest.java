package interface_adapter.logout;

import interface_adapter.ViewManagerModel;
import interface_adapter.dashboard.DashboardViewModel;
import interface_adapter.login.LoginViewModel;
import org.junit.jupiter.api.Test;
import use_case.logout.LogoutOutputData;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Tests for LogoutPresenter.
 */
public class LogoutPresenterTest {
    private final DashboardViewModel dashboardViewMode = new DashboardViewModel();
    private final LoginViewModel loginViewModel = new LoginViewModel();
    private final ViewManagerModel viewManagerModel = new ViewManagerModel();
    private final LogoutPresenter logoutPresenter = new LogoutPresenter(dashboardViewMode, loginViewModel,
            viewManagerModel);

    @Test
    void testPrepareSuccessView() {
        logoutPresenter.prepareSuccessView(new LogoutOutputData("ehinomen"));

        assertEquals("", dashboardViewMode.getState().getUsername());
        assertEquals("ehinomen", loginViewModel.getState().getUsername());
        assertEquals(LoginViewModel.VIEW_NAME, viewManagerModel.getActiveViewName());
    }
}
