package interface_adapter.signup;

import interface_adapter.ViewManagerModel;
import interface_adapter.login.LoginViewModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.signup.SignupOutputData;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Tests for SignupPresenter.
 */
public class SignupPresenterTest {
    private SignupViewModel signupViewModel;
    private LoginViewModel loginViewModel;
    private ViewManagerModel viewManagerModel;
    private SignupPresenter signupPresenter;

    @BeforeEach
    void setUp() {
        signupViewModel = new SignupViewModel();
        loginViewModel = new LoginViewModel();
        viewManagerModel = new ViewManagerModel();
        signupPresenter = new SignupPresenter(signupViewModel, loginViewModel, viewManagerModel);
    }

    @Test
    void testPrepareFailView() {
        signupPresenter.prepareFailView("User already exists.");

        assertEquals("User already exists.", signupViewModel.getState().getError());
    }

    @Test
    void testPrepareSuccessView() {
        signupPresenter.prepareSuccessView(new SignupOutputData("ehinomen"));

        assertEquals("ehinomen", loginViewModel.getState().getUsername());
        assertEquals(LoginViewModel.VIEW_NAME, viewManagerModel.getActiveViewName());
    }

    @Test
    void switchToLoginView() {
        signupPresenter.switchToLoginView();

        assertEquals(LoginViewModel.VIEW_NAME, viewManagerModel.getActiveViewName());
    }
}
