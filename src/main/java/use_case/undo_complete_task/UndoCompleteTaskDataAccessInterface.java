package use_case.undo_complete_task;

import entity.Board;

/**
 * Board storage the Undo Complete Task use case needs.
 */
public interface UndoCompleteTaskDataAccessInterface {
    /**
     * Gets the board with the given id.
     *
     * @param boardId the board id
     * @return the board, or null if there is none
     */
    Board getBoard(String boardId);

    /**
     * Saves the board with the task's updated completions.
     *
     * @param board the board to save
     */
    void saveBoard(Board board);
}
