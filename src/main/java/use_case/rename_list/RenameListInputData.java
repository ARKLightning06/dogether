package use_case.rename_list;

/**
 * Input data for renaming a list on a board.
 */
public class RenameListInputData {
    private final String username;
    private final String boardId;
    private final String oldName;
    private final String newName;

    /**
     * Creates the data.
     *
     * @param username the member renaming the list
     * @param boardId the board id
     * @param oldName the list's current name
     * @param newName the list's new name
     */
    public RenameListInputData(String username, String boardId, String oldName, String newName) {
        this.username = username;
        this.boardId = boardId;
        this.oldName = oldName;
        this.newName = newName;
    }

    /**
     * Returns the member renaming the list.
     *
     * @return the member renaming the list
     */
    public String getUsername() {
        return username;
    }

    /**
     * Returns the board id.
     *
     * @return the board id
     */
    public String getBoardId() {
        return boardId;
    }

    /**
     * Returns the list's current name.
     *
     * @return the list's current name
     */
    public String getOldName() {
        return oldName;
    }

    /**
     * Returns the list's new name.
     *
     * @return the list's new name
     */
    public String getNewName() {
        return newName;
    }
}
