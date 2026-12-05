package entity;

import java.util.UUID;

/**
 * Factory for creating new {@link Board} instances with generated unique identifiers.
 */
public class BoardFactory {

    /**
     * Creates a new board with a randomly generated id.
     *
     * @param title         the board's display title
     * @param ownerUsername the username of the board creator
     * @return a newly created board
     */
    public Board create(String title, String ownerUsername) {
        return new Board(UUID.randomUUID().toString(), title, ownerUsername);
    }
}
