package entity;

/**
 * Defines the access levels a member can have on a board.
 */
public enum Permission {
    /** Allows viewing the board and its tasks without modifying them. */
    VIEW,

    /** Allows viewing and modifying tasks, members, and stickers on the board. */
    EDIT
}
