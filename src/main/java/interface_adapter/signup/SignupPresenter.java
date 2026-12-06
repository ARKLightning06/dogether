package interface_adapter.signup;

import interface_adapter.ViewManagerModel;
import interface_adapter.login.LoginState;
import interface_adapter.login.LoginViewModel;
import use_case.signup.SignupOutputBoundary;
import use_case.signup.SignupOutputData;

/**
 * The Presenter for signing up.
 */

public class SignupPresenter implements SignupOutputBoundary {

    private final SignupViewModel signupViewModel;
    private final LoginViewModel loginViewModel;
    private final ViewManagerModel viewManagerModel;

    public SignupPresenter(SignupViewModel signupViewModel, LoginViewModel loginViewModel,
                           ViewManagerModel viewManagerModel) {
        this.viewManagerModel = viewManagerModel;
        this.loginViewModel = loginViewModel;
        this.signupViewModel = signupViewModel;
    }

    public void prepareSuccessView(SignupOutputData signupOutputData) {
        final LoginState loginState = loginViewModel.getState();
        loginState.setUsername(signupOutputData.getUsername());
        loginViewModel.firePropertyChanged();

        viewManagerModel.setActiveViewName(LoginViewModel.VIEW_NAME);
        viewManagerModel.firePropertyChanged();
    }

    public void prepareFailView(String errorMessage) {
        final SignupState signupState = signupViewModel.getState();
        signupState.setError(errorMessage);
        signupViewModel.firePropertyChanged();
    }

    public void switchToLoginView() {
        viewManagerModel.setActiveViewName(LoginViewModel.VIEW_NAME);
        viewManagerModel.firePropertyChanged();
    }
}
