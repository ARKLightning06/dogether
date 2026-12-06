package interface_adapter.rename_list;

import use_case.rename_list.RenameListInputBoundary;
import use_case.rename_list.RenameListInputData;

/**
 * Passes a member's rename request to the use case.
 */
public class RenameListController {
    private final RenameListInputBoundary interactor;

    /**
     * Creates the controller.
     *
     * @param interactor the Rename List input boundary
     */
    public RenameListController(RenameListInputBoundary interactor) {
        this.interactor = interactor;
    }

    /**
     * Renames a list.
     *
     * @param username the member renaming it
     * @param boardId the board id
     * @param oldName the list's current name
     * @param newName the list's new name
     */
    public void execute(String username, String boardId, String oldName, String newName) {
        interactor.execute(new RenameListInputData(username, boardId, oldName, newName));
    }
}
