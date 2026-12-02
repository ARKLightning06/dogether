package interface_adapter.login;

import interface_adapter.ViewModel;

import java.util.ArrayList;
import java.util.List;

public class LoginViewModel extends ViewModel<LoginState> {

    public LoginViewModel(){
        super(VIEW_NAME);
        setState(new LoginState());
    }

    public static final String VIEW_NAME = "login";

}
