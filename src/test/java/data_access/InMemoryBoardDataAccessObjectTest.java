package data_access;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entity.Board;
import entity.Permission;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Tests for InMemoryBoardDataAccessObject.getBoardsForUser.
 */
public class InMemoryBoardDataAccessObjectTest {

    /** Checks that the user can only see the boards they have access to. */
    @Test
    void getBoardsForUser_returnsOwnedAndSharedBoardsOnly() {
        InMemoryBoardDataAccessObject dataAccess = new InMemoryBoardDataAccessObject();
        Board vidaBoard = new Board("b1", "Vida's board", "vida");
        Board novaBoard = new Board("b2", "Nova's board", "nova");
        Board sharedBoard = new Board("b3", "Shared board", "nova");

        sharedBoard.addMember("vida", Permission.EDIT);
        dataAccess.saveBoard(vidaBoard);
        dataAccess.saveBoard(novaBoard);
        dataAccess.saveBoard(sharedBoard);

        List<Board> boards = dataAccess.getBoardsForUser("vida");
        List<String> ids = new ArrayList<>();
        for (Board board : boards) {
            ids.add(board.getId());
        }
        Collections.sort(ids);
        assertEquals(List.of("b1", "b3"), ids);

    }

    /** Checks that a user with no boards gets an empty list. */
    @Test
    void getBoardsForUser_noBoards_returnsEmptyList() {
        // Arrange: a new, empty InMemoryBoardDataAccessObject
        InMemoryBoardDataAccessObject dataAccess = new InMemoryBoardDataAccessObject();
        // Assert: the result is empty
        assertTrue(dataAccess.getBoardsForUser("vida").isEmpty());
    }

}
