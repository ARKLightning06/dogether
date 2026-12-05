package use_case.create_board;

import entity.Permission;
import java.util.Map;

/**
 * Input data object for the Create Board use case.
 * Encapsulates the raw parameters required by the interactor to create a new board and send invitations.
 */
public class CreateBoardInputData {
    // Username of the user creating and owning the new board
    private final String ownerUsername;

    // Title assigned to the new board
    private final String title;

    // Map of invited usernames to their respective access permissions
    private final Map<String, Permission> invitees;

    /**
     * Constructs a CreateBoardInputData object with the specified board details.
     *
     * @param ownerUsername The username of the board creator.
     * @param title         The title of the board.
     * @param invitees      A map of invited usernames to their assigned permissions.
     */
    public CreateBoardInputData(String ownerUsername, String title, Map<String, Permission> invitees) {
        this.ownerUsername = ownerUsername;
        this.title = title;
        this.invitees = invitees;
    }

    /**
     * Gets the username of the board owner.
     *
     * @return The owner's username.
     */
    public String getOwnerUsername() {
        return ownerUsername;
    }

    /**
     * Gets the title of the board to be created.
     *
     * @return The board title.
     */
    public String getTitle() {
        return title;
    }

    /**
     * Gets the map of invited users and their assigned permissions.
     *
     * @return A map of usernames to {@link Permission} objects.
     */
    public Map<String, Permission> getInvitees() {
        return invitees;
    }
}
