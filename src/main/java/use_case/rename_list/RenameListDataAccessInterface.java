package use_case.rename_list;

import entity.Board;

/**
 * Board storage the Rename List use case needs.
 */
public interface RenameListDataAccessInterface {
    /**
     * Gets the board with the given id.
     *
     * @param boardId the board id
     * @return the board, or null if there is none
     */
    Board getBoard(String boardId);

    /**
     * Saves the board with its updated lists.
     *
     * @param board the board to save
     */
    void saveBoard(Board board);
}
