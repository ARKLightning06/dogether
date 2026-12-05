package data_access;

import entity.User;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/** Stores disposable test accounts and the active session without Firebase. */
public final class InMemoryUserDataAccessObject implements UserDataAccess {
    private final Map<String, User> users = new HashMap<>();
    private final InMemoryBoardDataAccessObject boards;
    private String currentUsername;

    /**
     * Shares the board DAO's username registry so invitations work after signup.
     * @param boards the in-memory board storage used by the same application
     */
    public InMemoryUserDataAccessObject(InMemoryBoardDataAccessObject boards) {
        this.boards = Objects.requireNonNull(boards);
    }

    @Override
    public boolean existsByUsername(String username) {
        return users.containsKey(username);
    }

    @Override
    public User get(String username) {
        return users.get(username);
    }

    @Override
    public void save(User user) {
        users.put(user.getUsername(), user);
        boards.addUser(user.getUsername());
    }

    @Override
    public void setCurrentUsername(String username) {
        currentUsername = username;
    }

    @Override
    public String getCurrentUsername() {
        return currentUsername;
    }
}
