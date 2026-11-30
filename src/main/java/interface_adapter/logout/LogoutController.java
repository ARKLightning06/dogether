package interface_adapter.logout;

/**
 * The Controller for logging out
 */

import use_case.logout.LogoutInteractor;

public class LogoutController {
    private final LogoutInteractor interactor;

    public LogoutController(LogoutInteractor interactor){
        this.interactor = interactor;
    }

    public void execute(){
        interactor.execute();
    }
}
