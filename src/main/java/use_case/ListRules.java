package use_case;

import entity.Board;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * The checks both list use cases do before changing a board: it loads, it exists,
 * and the user is a member who can edit it.
 */
public final class ListRules {
    private ListRules() {
    }

    /**
     * Loads the board and checks the user can change its lists.
     *
     * @param loader gets a board by id
     * @param boardId the board id
     * @param username the member making the change
     * @param fail told the message to show if a check fails
     * @return the board, or null if a check failed (fail was already told why)
     */
    public static Board loadForEditing(Function<String, Board> loader, String boardId,
                                       String username, Consumer<String> fail) {
        final Board board;
        try {
            board = loader.apply(boardId);
        } catch (RuntimeException exception) {
            fail.accept("Unable to load the board.");
            return null;
        }
        if (board == null) {
            fail.accept("Board not found.");
            return null;
        }
        if (!board.hasMember(username)) {
            fail.accept("You are not a member of this board.");
            return null;
        }
        if (!board.canEdit(username)) {
            fail.accept("You don't have permission to change lists.");
            return null;
        }
        return board;
    }
}
