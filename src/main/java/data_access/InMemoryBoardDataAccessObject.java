package data_access;

import entity.Board;
import entity.Invitation;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Keeps boards in memory. Used for tests and for running the app without Firebase.
 */
public class InMemoryBoardDataAccessObject implements BoardDataAccess {
    private final Map<String, Board> boards = new HashMap<>();
    private final Set<String> users = new HashSet<>();
    private final List<Invitation> invitations = new ArrayList<>();

    /**
     * Registers a username in memory for local testing.
     *
     * @param username the username to register
     */
    public void addUser(String username) {
        if (username != null && !username.isBlank()) {
            users.add(username);
        }
    }

    @Override
    public Board getBoard(String boardId) {
        return boards.get(boardId);
    }

    @Override
    public void saveBoard(Board board) {
        boards.put(board.getId(), board);
    }

    @Override
    public boolean userExists(String username) {
        return username != null && users.contains(username);
    }

    @Override
    public void saveInvitation(Invitation invitation) {
        invitations.add(invitation);
    }

    /**
     * Returns every stored board the user owns or is a member of.
     * @param username the user whose boards to find
     * @return the user's boards, or an empty list if they have none
     */
    @Override
    public List<Board> getBoardsForUser(String username) {
        final List<Board> result = new ArrayList<>();
        for (Board board : boards.values()) {
            if (board.hasMember(username)) {
                result.add(board);
            }
        }
        return result;
    }
}
