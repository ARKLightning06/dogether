package interface_adapter.create_board;

import interface_adapter.ViewManagerModel;
import interface_adapter.board.BoardState;
import interface_adapter.board.BoardViewModel;
import use_case.create_board.CreateBoardOutputBoundary;
import use_case.create_board.CreateBoardOutputData;

/**
 * Presenter for the Create Board use case.
 * Updates the relevant ViewModels and triggers view transitions based on the use case outcome.
 */
public class CreateBoardPresenter implements CreateBoardOutputBoundary {
    // ViewModels and manager responsible for tracking UI state and active screens
    private final CreateBoardViewModel createBoardViewModel;
    private final BoardViewModel boardViewModel;
    private final ViewManagerModel viewManagerModel;

    /**
     * Constructs a CreateBoardPresenter with the required ViewModels and ViewManagerModel.
     *
     * @param createBoardViewModel The ViewModel for the board creation screen.
     * @param boardViewModel       The ViewModel for the main board screen.
     * @param viewManagerModel     The manager responsible for switching active views.
     */
    public CreateBoardPresenter(CreateBoardViewModel createBoardViewModel,
                                BoardViewModel boardViewModel,
                                ViewManagerModel viewManagerModel) {
        this.createBoardViewModel = createBoardViewModel;
        this.boardViewModel = boardViewModel;
        this.viewManagerModel = viewManagerModel;
    }

    /**
     * Handles a successful board creation by populating the BoardViewModel,
     * resetting the creation form state, and navigating to the new board view.
     *
     * @param out The output data containing the newly created board's details.
     */
    @Override
    public void prepareSuccessView(CreateBoardOutputData out) {
        // Update BoardViewModel with the new board's ID and title
        BoardState boardState = boardViewModel.getState();
        boardState.setBoardId(out.getBoardId());
        boardState.setTitle(out.getTitle());
        boardState.setError("");
        boardViewModel.setState(boardState);
        boardViewModel.firePropertyChanged();

        // Reset CreateBoardViewModel state
        createBoardViewModel.setState(new CreateBoardState());
        createBoardViewModel.firePropertyChanged();

        // Switch the active view to BoardView
        viewManagerModel.setActiveViewName(boardViewModel.getViewName());
        viewManagerModel.firePropertyChanged();
    }

    /**
     * Handles a failed board creation by updating the CreateBoardViewModel with an error message.
     *
     * @param error A description of why the board creation failed.
     */
    @Override
    public void prepareFailView(String error) {
        // Retrieve current state, attach the error message, and notify listeners to update the UI
        CreateBoardState state = createBoardViewModel.getState();
        state.setError(error);
        createBoardViewModel.setState(state);
        createBoardViewModel.firePropertyChanged();
    }
}
