package interface_adapter.login;

import interface_adapter.ViewModel;

/**
 * The View Model which holds the information for the Login View.
 */

public class LoginViewModel extends ViewModel<LoginState> {

    public LoginViewModel(){
        super(VIEW_NAME);
        setState(new LoginState());
    }

    public static final String VIEW_NAME = "login";

}
