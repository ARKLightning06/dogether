package use_case.create_board;

/**
 * Input Boundary interface for the Create Board use case.
 * Defines the contract for triggering the board creation business logic from the interface adapters layer.
 */
public interface CreateBoardInputBoundary {

    /**
     * Executes the Create Board use case with the provided input data.
     *
     * @param in The {@link CreateBoardInputData} containing the board title, owner, and invitees.
     */
    void execute(CreateBoardInputData in);
}
