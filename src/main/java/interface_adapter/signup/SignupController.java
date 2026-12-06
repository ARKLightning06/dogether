package interface_adapter.signup;

import use_case.signup.SignupInputBoundary;
import use_case.signup.SignupInputData;

/**
 * The Controller for signing up.
 */

public class SignupController {

    private final SignupInputBoundary interactor;

    public SignupController(SignupInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute(String username, String password, String repeatPassword) {
        SignupInputData signupInputData = new SignupInputData(username, password, repeatPassword);
        interactor.execute(signupInputData);
    }

    public void switchToLoginView() {
        interactor.switchToLoginView();
    }
}
