package entity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Represents a shared task board with members, tasks, and placed stickers.
 */
public class Board {
    public static final int MAX_STICKERS = 20;

    private final String id;
    private String title;
    private final String ownerUsername;
    private final Map<String, Permission> members;
    private final List<Task> tasks;
    private final List<PlacedSticker> stickers;

    /**
     * Creates a new board owned by the given user with edit permission.
     *
     * @param id            the board's unique identifier
     * @param title         the board's display title
     * @param ownerUsername the username of the board creator
     */
    public Board(String id, String title, String ownerUsername) {
        this.id = id;
        this.title = title;
        this.ownerUsername = ownerUsername;
        this.members = new HashMap<>();
        this.members.put(ownerUsername, Permission.EDIT);
        this.tasks = new ArrayList<>();
        this.stickers = new ArrayList<>();
    }

    /**
     * Creates an independent board snapshot for editing before saving.
     *
     * @param source the board to copy
     */
    public Board(Board source) {
        this.id = source.id;
        this.title = source.title;
        this.ownerUsername = source.ownerUsername;
        this.members = new HashMap<>(source.members);
        this.tasks = new ArrayList<>();

        for (Task task : source.tasks) {
            this.tasks.add(new Task(task));
        }

        // PlacedSticker and Sticker are immutable.
        this.stickers = new ArrayList<>(source.stickers);
    }

    /**
     * Returns the board's unique identifier.
     *
     * @return the board id
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the board's title.
     *
     * @return the title
     */
    public String getTitle() {
        return title;
    }

    /**
     * Updates the board's title.
     *
     * @param title the new title
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * Returns the username of the board's owner.
     *
     * @return the owner's username
     */
    public String getOwnerUsername() {
        return ownerUsername;
    }

    /**
     * Returns the board's members mapped to their permissions.
     *
     * @return a map of usernames to permissions
     */
    public Map<String, Permission> getMembers() {
        return members;
    }

    /**
     * Checks whether a user is a member of this board.
     *
     * @param username the username to check
     * @return true if the user is a member, false otherwise
     */
    public boolean hasMember(String username) {
        return members.containsKey(username);
    }

    /**
     * Checks whether a user has edit permission on this board.
     *
     * @param username the username to check
     * @return true if the user can edit the board, false otherwise
     */
    public boolean canEdit(String username) {
        return Permission.EDIT.equals(members.get(username));
    }

    /**
     * Adds a member to the board or updates their existing permission.
     *
     * @param username   the member's username
     * @param permission the permission level to grant
     */
    public void addMember(String username, Permission permission) {
        members.put(username, permission);
    }

    /**
     * Returns the tasks on this board.
     *
     * @return the list of tasks
     */
    public List<Task> getTasks() {
        return tasks;
    }

    /**
     * Adds a task to this board.
     *
     * @param task the task to add
     */
    public void addTask(Task task) {
        tasks.add(task);
    }

    /**
     * Finds a task on this board by its id.
     *
     * @param taskId the id of the task to find
     * @return the matching task, or null if not found
     */
    public Task getTask(String taskId) {
        for (Task task : tasks) {
            if (task.getId().equals(taskId)) {
                return task;
            }
        }
        return null;
    }

    /**
     * Checks whether the board has reached its maximum sticker limit.
     *
     * @return true if no more stickers can be placed, false otherwise
     */
    public boolean isFull() {
        return stickers.size() >= MAX_STICKERS;
    }

    /**
     * Returns the stickers placed on this board.
     *
     * @return the list of placed stickers
     */
    public List<PlacedSticker> getStickers() {
        return stickers;
    }

    /**
     * Places a sticker on this board.
     *
     * @param sticker the placed sticker to add
     */
    public void addSticker(PlacedSticker sticker) {
        stickers.add(sticker);
    }

    /**
     * Removes a placed sticker from this board by its placement id.
     *
     * @param placementId the placement id of the sticker to remove
     * @return true if a sticker was removed, false otherwise
     */
    public boolean removeSticker(String placementId) {
        return stickers.removeIf(s -> s.getPlacementId().equals(placementId));
    }
}
