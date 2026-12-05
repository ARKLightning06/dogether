package use_case.create_board;

import entity.Board;
import entity.Invitation;

/**
 * Data Access Interface for the Create Board use case.
 * Defines the persistence operations required by the interactor
 * without coupling it to a specific database or storage implementation.
 */
public interface CreateBoardDataAccessInterface {

    /**
     * Checks whether a user with the given username exists in the system.
     *
     * @param username The username to look up.
     * @return {@code true} if the user exists; {@code false} otherwise.
     */
    boolean userExists(String username);

    /**
     * Persists a newly created board to data storage.
     *
     * @param board The {@link Board} entity to save.
     */
    void saveBoard(Board board);

    /**
     * Persists a board invitation for an invited user to data storage.
     *
     * @param invitation The {@link Invitation} entity to save.
     */
    void saveInvitation(Invitation invitation);
}
