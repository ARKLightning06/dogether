package interface_adapter.create_board;

import entity.Permission;
import java.util.HashMap;
import java.util.Map;

/**
 * State object representing the current data on the Create Board screen.
 * Holds user input fields (board title and invitees) as well as any validation/creation error messages.
 */
public class CreateBoardState {
    // Title entered by the user for the new board
    private String title = "";

    // Map of invited usernames to their assigned access permissions
    private Map<String, Permission> invitees = new HashMap<>();

    // Error message to display if board creation fails (null when no error exists)
    private String error = null;

    /**
     * Gets the current board title in the state.
     *
     * @return The board title.
     */
    public String getTitle() {
        return title;
    }

    /**
     * Sets the board title in the state.
     *
     * @param title The new board title.
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * Gets the map of invited users and their permissions.
     *
     * @return A map of usernames to Permission objects.
     */
    public Map<String, Permission> getInvitees() {
        return invitees;
    }

    /**
     * Sets the map of invited users and their permissions.
     *
     * @param invitees A map of usernames to Permission objects.
     */
    public void setInvitees(Map<String, Permission> invitees) {
        this.invitees = invitees;
    }

    /**
     * Gets the current error message, if any.
     *
     * @return The error message string, or null if there is no error.
     */
    public String getError() {
        return error;
    }

    /**
     * Sets an error message to be displayed by the view.
     *
     * @param error The error message string, or null to clear the error.
     */
    public void setError(String error) {
        this.error = error;
    }
}