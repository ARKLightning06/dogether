package interface_adapter.logout;

import use_case.logout.LogoutInputBoundary;

/**
 * The Controller for logging out.
 */
public class LogoutController {
    private final LogoutInputBoundary interactor;

    public LogoutController(LogoutInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute() {
        interactor.execute();
    }
}
