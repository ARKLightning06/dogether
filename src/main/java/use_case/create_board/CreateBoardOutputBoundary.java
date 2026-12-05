package use_case.create_board;

/**
 * Output Boundary interface for the Create Board use case.
 * Defines the contract for passing use case results or error messages back to the presenter.
 */
public interface CreateBoardOutputBoundary {

    /**
     * Prepares the view when a board is created successfully.
     *
     * @param out The {@link CreateBoardOutputData} containing the new board's ID and title.
     */
    void prepareSuccessView(CreateBoardOutputData out);

    /**
     * Prepares the view when board creation fails due to a validation or system error.
     *
     * @param error A descriptive error message explaining why creation failed.
     */
    void prepareFailView(String error);
}
