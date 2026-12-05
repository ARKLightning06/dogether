package interface_adapter.create_board;

import interface_adapter.ViewModel;

/**
 * ViewModel for the Create Board view.
 * Manages the {@link CreateBoardState} and notifies UI observers of state changes.
 */
public class CreateBoardViewModel extends ViewModel<CreateBoardState> {
    // Unique identifier name for the Create Board view
    public static final String VIEW_NAME = "create board";

    /**
     * Constructs a CreateBoardViewModel with its designated view name
     * and initializes it with a default empty state.
     */
    public CreateBoardViewModel() {
        super(VIEW_NAME);
        setState(new CreateBoardState());
    }
}
