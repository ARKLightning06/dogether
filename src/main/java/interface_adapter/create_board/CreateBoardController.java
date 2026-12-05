package interface_adapter.create_board;

import entity.Permission;
import use_case.create_board.CreateBoardInputBoundary;
import use_case.create_board.CreateBoardInputData;

import java.util.Map;

/**
 * Controller for the Create Board use case.
 * Adapts raw input from the UI/View into a structured format for the use case interactor.
 */
public class CreateBoardController {
    // Reference to the input boundary interface to trigger the use case logic
    private final CreateBoardInputBoundary interactor;

    /**
     * Constructs a CreateBoardController with the given interactor.
     *
     * @param interactor The use case interactor responsible for executing board creation.
     */
    public CreateBoardController(CreateBoardInputBoundary interactor) {
        this.interactor = interactor;
    }

    /**
     * Packages user input into an input data object and invokes the use case.
     *
     * @param ownerUsername The username of the user creating the board.
     * @param title         The title of the new board.
     * @param invitees      A map of invited usernames to their assigned permissions.
     */
    public void execute(String ownerUsername, String title, Map<String, Permission> invitees) {
        // Bundle the raw parameters into the use case's expected input data structure
        CreateBoardInputData inputData = new CreateBoardInputData(ownerUsername, title, invitees);

        // Pass the input data to the interactor to execute the business logic
        interactor.execute(inputData);
    }
}
