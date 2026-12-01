package interface_adapter.load_dashboard;

import use_case.load_dashboard.LoadDashboardInputBoundary;
import use_case.load_dashboard.LoadDashboardInputData;

/**
 * Controller for the Load dashboard use case.
 * Adapts raw input from the UI/View into a structured format for the use case interactor.
 */
public class LoadDashboardController {
    // Reference to the input boundary interface to trigger the use case logic
    private final LoadDashboardInputBoundary interactor;

    /**
     * Constructs a LoadDashboardController with the given interactor.
     *
     * @param interactor the use case to run when the dashboard loads
     */
    public LoadDashboardController(LoadDashboardInputBoundary interactor) {
        this.interactor = interactor;
    }

    /**
     * Packages user input into an input data object and invokes the use case.
     *
     */
    public void execute(String username) {
        // Bundle the raw parameters into the use case's expected input data structure
        LoadDashboardInputData inputData = new LoadDashboardInputData(username);

        // Pass the input data to the interactor to execute the business logic
        interactor.execute(inputData);
    }
}
