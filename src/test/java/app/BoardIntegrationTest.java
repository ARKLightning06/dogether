package app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import data_access.InMemoryBoardDataAccessObject;
import data_access.InMemoryUserDataAccessObject;
import entity.Task;
import entity.TaskStatus;
import entity.UserFactory;
import interface_adapter.login.LoginViewModel;
import java.awt.Component;
import java.awt.Container;
import java.awt.GraphicsEnvironment;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.List;
import javax.swing.AbstractButton;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import view.BoardCard;
import view.BoardView;
import view.LoginView;
import view.TaskListsPanel;

/**
 * Builds the real app with in-memory storage and uses it the way a member would:
 * log in, open a board from the dashboard, complete a task, undo it, filter
 * the board, rename a list and move a task into a new one. Every step goes through the real views, controllers, interactors
 * and presenters, and the tests check what ends up saved in storage.
 *
 * <p>These need a screen, since the app has a window and dialogs.
 */
class BoardIntegrationTest {
    private static final String USER = "mavi";
    private static final String PASSWORD = "password123";

    private InMemoryBoardDataAccessObject boards;
    private JFrame frame;

    @BeforeEach
    void setUp() {
        assumeFalse(GraphicsEnvironment.isHeadless(), "Needs a screen.");
        boards = new InMemoryBoardDataAccessObject();
        boards.saveBoard(SampleBoard.create(USER));
        final InMemoryUserDataAccessObject users = new InMemoryUserDataAccessObject(boards);
        users.save(new UserFactory().create(USER, PASSWORD));
        frame = new AppBuilder(boards, users, query -> List.of())
                .addBoardView()
                .addAccountViews()
                .build();
    }

    @AfterEach
    void tearDown() {
        if (frame != null) {
            frame.dispose();
        }
    }

    @Test
    void loggingInShowsTheUsersBoardOnTheDashboard() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            logIn();

            assertNotNull(find(frame.getContentPane(), BoardCard.class));
        });
    }

    @Test
    void clickingTheBoardOpensItWithItsTasks() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            openTheBoard();

            final BoardView board = find(frame.getContentPane(), BoardView.class);
            assertTrue(board.isVisible());
            assertEquals("CSC207 Study Group", findLabel(board, "CSC207 Study Group").getText());
            for (Task task : boards.getBoard(SampleBoard.ID).getTasks()) {
                assertNotNull(findLabel(board, task.getName()), task.getName());
            }
        });
    }

    @Test
    void completingATaskIsSavedAndUndoTakesItBack() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            openTheBoard();

            buttonOnTask("Build board view", "Complete").doClick();

            final Task done = boards.getBoard(SampleBoard.ID).getTask(taskId("Build board view"));
            assertEquals(TaskStatus.DONE, done.getStatus());
            assertTrue(done.isCompletedBy(USER));

            buttonOnTask("Build board view", "↺ Undo").doClick();

            final Task undone = boards.getBoard(SampleBoard.ID).getTask(taskId("Build board view"));
            assertEquals(TaskStatus.IN_PROGRESS, undone.getStatus());
            assertFalse(undone.isCompletedBy(USER));
            assertNotNull(buttonOnTask("Build board view", "Complete"));
        });
    }

    @Test
    void undoingYourPartOfASharedDoneTaskReopensItForEveryone() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            openTheBoard();

            buttonOnTask("Book study room", "↺ Undo").doClick();

            final Task room = boards.getBoard(SampleBoard.ID).getTask(taskId("Book study room"));
            assertEquals(TaskStatus.IN_PROGRESS, room.getStatus());
            assertTrue(room.isCompletedBy("andrew"));
            assertFalse(room.isCompletedBy(USER));
        });
    }

    @Test
    void theDoneButtonShowsOnlyDoneTasksOnTheBoard() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            openTheBoard();
            final BoardView board = find(frame.getContentPane(), BoardView.class);

            findButton(board, "Done").doClick();

            assertNotNull(findLabel(board, "Book study room"));
            assertNotNull(findLabel(board, "Write filter tests"));
            assertNull(findLabel(board, "Update UML diagram"));
            assertNull(findLabel(board, "Build board view"));
        });
    }

    @Test
    void renamingTheSharedListAndMovingATaskAreSaved() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            openTheBoard();
            final TaskListsPanel lists = find(frame.getContentPane(), TaskListsPanel.class);

            lists.setNamePrompt((question, current, choices) -> "Kitchen");
            clickListTitle(lists, "Shared");

            assertEquals("Kitchen", boards.getBoard(SampleBoard.ID).getTask(taskId("Finish README")).getListName());
            assertEquals("Kitchen", boards.getBoard(SampleBoard.ID).getTask(taskId("Book study room")).getListName());

            lists.setNamePrompt((question, current, choices) -> "Trash");
            buttonOnTask("Pick sticker packs", "Move").doClick();

            assertEquals("Trash", boards.getBoard(SampleBoard.ID).getTask(taskId("Pick sticker packs")).getListName());
            assertNotNull(findLabel(find(frame.getContentPane(), BoardView.class), "Trash"));
        });
    }

    /** Clicks a list's title on the board. */
    private static void clickListTitle(TaskListsPanel lists, String listName) {
        final JLabel title = findNamed(lists, listName);
        assertNotNull(title, listName);
        final MouseEvent click = new MouseEvent(title, MouseEvent.MOUSE_CLICKED,
                System.currentTimeMillis(), 0, 1, 1, 1, false);
        for (MouseListener listener : title.getMouseListeners()) {
            listener.mouseClicked(click);
        }
    }

    private static JLabel findNamed(Container root, String name) {
        for (Component child : root.getComponents()) {
            if (child instanceof JLabel && name.equals(child.getName())) {
                return (JLabel) child;
            }
            if (child instanceof Container) {
                final JLabel found = findNamed((Container) child, name);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    /** Logs in through the login screen. */
    private void logIn() {
        final LoginView login = find(frame.getContentPane(), LoginView.class);
        findTextField(login).setText(USER);
        find(login, JPasswordField.class).setText(PASSWORD);
        findButton(login, LoginViewModel.LOGIN_BUTTON_LABEL).doClick();
    }

    /** Logs in and clicks the board's card on the dashboard. */
    private void openTheBoard() {
        logIn();
        final BoardCard card = find(frame.getContentPane(), BoardCard.class);
        final MouseEvent click = new MouseEvent(card, MouseEvent.MOUSE_CLICKED,
                System.currentTimeMillis(), 0, 1, 1, 1, false);
        for (MouseListener listener : card.getMouseListeners()) {
            listener.mouseClicked(click);
        }
    }

    private String taskId(String name) {
        for (Task task : boards.getBoard(SampleBoard.ID).getTasks()) {
            if (task.getName().equals(name)) {
                return task.getId();
            }
        }
        return null;
    }

    /**
     * Finds a button on the row of the task with the given name, by going up from
     * the task's name until reaching the part of the row that holds its buttons.
     */
    private JButton buttonOnTask(String taskName, String buttonText) {
        final BoardView board = find(frame.getContentPane(), BoardView.class);
        Container row = findLabel(board, taskName).getParent();
        while (row != null && findButton(row, buttonText) == null && !(row instanceof BoardView)) {
            row = row.getParent();
        }
        assertNotNull(row);
        return findButton(row, buttonText);
    }

    private static <T extends Component> T find(Container root, Class<T> type) {
        for (Component child : root.getComponents()) {
            if (type.isInstance(child)) {
                return type.cast(child);
            }
            if (child instanceof Container) {
                final T found = find((Container) child, type);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    /** Finds the username box, skipping the password box (which is also a JTextField). */
    private static JTextField findTextField(Container root) {
        for (Component child : root.getComponents()) {
            if (child instanceof JTextField && !(child instanceof JPasswordField)) {
                return (JTextField) child;
            }
            if (child instanceof Container) {
                final JTextField found = findTextField((Container) child);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    /** Finds a label whose text contains the given text (task names are inside HTML). */
    private static JLabel findLabel(Container root, String text) {
        for (Component child : root.getComponents()) {
            if (child instanceof JLabel
                    && ((JLabel) child).getText() != null && ((JLabel) child).getText().contains(text)) {
                return (JLabel) child;
            }
            if (child instanceof Container) {
                final JLabel found = findLabel((Container) child, text);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static JButton findButton(Container root, String text) {
        for (Component child : root.getComponents()) {
            if (child instanceof JButton && text.equals(((AbstractButton) child).getText())) {
                return (JButton) child;
            }
            if (child instanceof Container) {
                final JButton found = findButton((Container) child, text);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }
}
