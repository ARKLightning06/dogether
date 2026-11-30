package use_case.complete_task;

import entity.Board;

/**
 * Board persistence required by the Complete Task use case.
 */
public interface CompleteTaskDataAccessInterface {
    /**
     * Retrieves the board with the specified identifier.
     *
     * @param boardId the board identifier
     * @return the board, or null if it does not exist
     * @throws RuntimeException if retrieval fails
     */
    Board getBoard(String boardId);

    /**
     * Persists the supplied board and its updated task completion records.
     *
     * @param board the board to save
     * @throws RuntimeException if persistence fails
     */
    void saveBoard(Board board);
}
