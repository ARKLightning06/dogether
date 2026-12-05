package entity;

/**
 * Represents a pending invitation for a user to join a board with a given permission.
 */
public class Invitation {
    private final String boardId;
    private final String inviteeUsername;
    private final Permission permission;

    /**
     * Creates an invitation to a board.
     *
     * @param boardId         the id of the board the user is invited to
     * @param inviteeUsername the username of the invited user
     * @param permission      the permission level granted upon accepting
     */
    public Invitation(String boardId, String inviteeUsername, Permission permission) {
        this.boardId = boardId;
        this.inviteeUsername = inviteeUsername;
        this.permission = permission;
    }

    /**
     * Returns the id of the board.
     *
     * @return the board id
     */
    public String getBoardId() {
        return boardId;
    }

    /**
     * Returns the username of the invited user.
     *
     * @return the invitee's username
     */
    public String getInviteeUsername() {
        return inviteeUsername;
    }

    /**
     * Returns the permission level offered by this invitation.
     *
     * @return the permission level
     */
    public Permission getPermission() {
        return permission;
    }
}
