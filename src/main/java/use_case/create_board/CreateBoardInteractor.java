package use_case.create_board;

import entity.Board;
import entity.BoardFactory;
import entity.Invitation;
import entity.Permission;

import java.util.Map;

/**
 * Interactor for the Create Board use case.
 * Validates board creation inputs, constructs the Board and Invitation entities,
 * persists them via the data access layer, and triggers the appropriate presenter response.
 */
public class CreateBoardInteractor implements CreateBoardInputBoundary {
    // Data access object for checking users and saving boards/invitations
    private final CreateBoardDataAccessInterface dataAccess;

    // Output boundary to pass results or errors back to the UI layer
    private final CreateBoardOutputBoundary presenter;

    // Factory responsible for instantiating new Board entities
    private final BoardFactory factory;

    /**
     * Constructs a CreateBoardInteractor with its required dependencies.
     *
     * @param dataAccess The data access interface for persistence operations.
     * @param presenter  The output boundary to format the use case outcome.
     * @param factory    The factory used to create new {@link Board} instances.
     */
    public CreateBoardInteractor(CreateBoardDataAccessInterface dataAccess,
                                 CreateBoardOutputBoundary presenter,
                                 BoardFactory factory) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
        this.factory = factory;
    }

    /**
     * Executes the board creation process: validates inputs, creates the board,
     * generates and saves invitations for valid invitees, and notifies the presenter.
     *
     * @param in The {@link CreateBoardInputData} containing the board title, owner, and invitees.
     */
    @Override
    public void execute(CreateBoardInputData in) {
        String title = in.getTitle();
        String ownerUsername = in.getOwnerUsername();
        Map<String, Permission> invitees = in.getInvitees();

        // Validate that the board title is provided and not solely whitespace
        if (title == null || title.trim().isEmpty()) {
            presenter.prepareFailView("Board title cannot be empty.");
            return;
        }

        // Validate that the owner username is provided and not solely whitespace
        if (ownerUsername == null || ownerUsername.trim().isEmpty()) {
            presenter.prepareFailView("Owner username cannot be empty.");
            return;
        }

        // Validate all invited users before creating the board
        if (invitees != null) {
            for (String inviteeUsername : invitees.keySet()) {
                // Prevent the owner from inviting themselves
                if (inviteeUsername.equals(ownerUsername)) {
                    presenter.prepareFailView("You cannot invite yourself to the board.");
                    return;
                }
                // Ensure the invited user exists in the system
                if (!dataAccess.userExists(inviteeUsername)) {
                    presenter.prepareFailView("User does not exist: " + inviteeUsername);
                    return;
                }
            }
        }

        // Instantiate the new board with a trimmed title
        Board board = factory.create(title.trim(), ownerUsername);

        // Add each invitee to the board and persist their invitation
        if (invitees != null) {
            for (Map.Entry<String, Permission> entry : invitees.entrySet()) {
                String inviteeUsername = entry.getKey();
                Permission permission = entry.getValue();

                board.addMember(inviteeUsername, permission);
                Invitation invitation = new Invitation(board.getId(), inviteeUsername, permission);
                dataAccess.saveInvitation(invitation);
            }
        }

        // Persist the newly created board
        dataAccess.saveBoard(board);

        // Package output data and trigger the success view
        CreateBoardOutputData outputData = new CreateBoardOutputData(board.getId(), board.getTitle());
        presenter.prepareSuccessView(outputData);
    }
}
