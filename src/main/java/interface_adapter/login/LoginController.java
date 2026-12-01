package interface_adapter.login;

import use_case.login.LoginInputBoundary;
import use_case.login.LoginInputData;
import use_case.login.LoginInteractor;
import use_case.logout.LogoutInputBoundary;

public class LoginController {

    private final LoginInputBoundary interactor;

    public LoginController (LoginInputBoundary interactor){
        this.interactor = interactor;
    }

    public void execute (String username, String password){
        LoginInputData loginInputData = new LoginInputData(username, password);
        interactor.execute(loginInputData);
    }
}
