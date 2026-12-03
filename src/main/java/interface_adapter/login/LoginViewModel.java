package interface_adapter.login;

import interface_adapter.ViewModel;

/**
 * The View Model which holds the information for the Login View.
 */

public class LoginViewModel extends ViewModel<LoginState> {

    public LoginViewModel() {
        super(VIEW_NAME);
        setState(new LoginState());
    }

    public static final String VIEW_NAME = "login";

    public static final String LOGIN_BUTTON_LABEL = "Log in";

    public static final String USERNAME_LABEL = "Username";

    public static final String PASSWORD_LABEL = "Password";

    public static final String SIGNUP_BUTTON_LABEL = "Signup";
}
