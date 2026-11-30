package interface_adapter.login;

import use_case.login.LoginInputData;
import use_case.login.LoginInteractor;

public class LoginController {

    private final LoginInteractor interactor;

    public LoginController (LoginInteractor interactor){
        this.interactor = interactor;
    }

    public void execute (String username, String password){
        LoginInputData loginInputData = new LoginInputData(username, password);
        interactor.execute(loginInputData);
    }
}
