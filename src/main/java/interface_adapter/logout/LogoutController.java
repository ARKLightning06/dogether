package interface_adapter.logout;

/**
 * The Controller for logging out
 */

import use_case.logout.LogoutInputBoundary;

public class LogoutController {
    private final LogoutInputBoundary interactor;

    public LogoutController(LogoutInputBoundary interactor){
        this.interactor = interactor;
    }

    public void execute(){
        interactor.execute();
    }
}
