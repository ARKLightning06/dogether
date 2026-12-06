package use_case.rename_list;

/**
 * The list that was renamed.
 */
public class RenameListOutputData {
    private final String oldName;
    private final String newName;
    private final int renamedCount;

    /**
     * Creates the data.
     *
     * @param oldName the list's old name
     * @param newName the list's new name
     * @param renamedCount how many tasks are in the renamed list
     */
    public RenameListOutputData(String oldName, String newName, int renamedCount) {
        this.oldName = oldName;
        this.newName = newName;
        this.renamedCount = renamedCount;
    }

    /**
     * Returns the list's old name.
     *
     * @return the list's old name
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

    /**
     * Returns how many tasks are in the renamed list.
     *
     * @return how many tasks are in the renamed list
     */
    public int getRenamedCount() {
        return renamedCount;
    }
}
