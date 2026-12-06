package use_case.rename_list;

import entity.Board;
import entity.Task;
import use_case.ListRules;
import java.util.ArrayList;
import java.util.List;

/**
 * Renames a list on a board, for example "Shared" to "Kitchen". Every task in
 * the list moves to the new name, so the list stays together.
 */
public class RenameListInteractor implements RenameListInputBoundary {
    private final RenameListDataAccessInterface dataAccess;
    private final RenameListOutputBoundary presenter;

    /**
     * Creates the use case.
     *
     * @param dataAccess the board storage
     * @param presenter the output boundary
     */
    public RenameListInteractor(RenameListDataAccessInterface dataAccess,
            RenameListOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    /**
     * Checks the request, renames the list on a copy of the board and saves it.
     * The board that was loaded is left unchanged if saving fails.
     *
     * @param inputData who is renaming, the board, and the old and new names
     */
    @Override
    public void execute(RenameListInputData inputData) {
        if (inputData == null || isBlank(inputData.getUsername()) || isBlank(inputData.getBoardId())
                || isBlank(inputData.getOldName())) {
            presenter.prepareFailView("Username, board ID and list are required.");
            return;
        }
        if (isBlank(inputData.getNewName())) {
            presenter.prepareFailView("Enter a list name.");
            return;
        }

        final Board board = ListRules.loadForEditing(dataAccess::getBoard, inputData.getBoardId(),
                inputData.getUsername(), presenter::prepareFailView);
        if (board == null) {
            return;
        }

        final Board updatedBoard = new Board(board);
        final List<Task> inList = new ArrayList<>();
        for (Task task : updatedBoard.getTasks()) {
            if (task.getListName().equals(inputData.getOldName())) {
                inList.add(task);
            }
        }
        if (inList.isEmpty()) {
            presenter.prepareFailView("List not found.");
            return;
        }

        try {
            for (Task task : inList) {
                task.setListName(inputData.getNewName());
            }
        } catch (IllegalArgumentException exception) {
            presenter.prepareFailView(exception.getMessage());
            return;
        }

        try {
            dataAccess.saveBoard(updatedBoard);
        } catch (RuntimeException exception) {
            presenter.prepareFailView("Unable to save the list.");
            return;
        }

        presenter.prepareSuccessView(new RenameListOutputData(inputData.getOldName(),
                inList.get(0).getListName(), inList.size()));
    }

    private static boolean isBlank(String text) {
        return text == null || text.isBlank();
    }
}
