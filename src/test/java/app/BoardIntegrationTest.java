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
import view.ListTitle;
import view.LoginView;
import view.MoveMenu;
import view.TaskListsPanel;

/**
 * Builds the real app with in-memory storage and uses it the way a member would:
 * log in, open a board from the dashboard, complete a task, undo it, filter
 * the board, rename a list and move a shared task into a new one. Every step goes through the real views, controllers, interactors
 * and presenters, and the tests check what ends up saved in storage.
 *
 * <p>These need a screen, since the app has a window and dialogs.
 */
class BoardIntegrationTest {
    private static final String USER = "mavi";
    private static final String PASSWORD = "password123";

    private BreakableBoards boards;

    /** In-memory boards that can be told to crash while loading the dashboard. */
    private static final class BreakableBoards extends InMemoryBoardDataAccessObject {
        private boolean breakLoading;

        @Override
        public List<entity.Board> getBoardsForUser(String username) {
            if (breakLoading) {
                throw new IllegalStateException("A board couldn't be read.");
            }
            return super.getBoardsForUser(username);
        }
    }
    private JFrame frame;

    @BeforeEach
    void setUp() {
        assumeFalse(GraphicsEnvironment.isHeadless(), "Needs a screen.");
        boards = new BreakableBoards();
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
    void completingATaskIsSavedAndClickingCompletedTakesItBack() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            openTheBoard();

            buttonOnTask("Build board view", "Complete").doClick();

            final Task done = boards.getBoard(SampleBoard.ID).getTask(taskId("Build board view"));
            assertEquals(TaskStatus.DONE, done.getStatus());
            assertTrue(done.isCompletedBy(USER));

            buttonOnTask("Build board view", "Completed").doClick();

            final Task undone = boards.getBoard(SampleBoard.ID).getTask(taskId("Build board view"));
            assertEquals(TaskStatus.IN_PROGRESS, undone.getStatus());
            assertFalse(undone.isCompletedBy(USER));
            assertNotNull(buttonOnTask("Build board view", "Complete"));
        });
    }

    @Test
    void finishingATaskAddsAStarAndReopeningItTakesItAway() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            openTheBoard();
            final int before = starsShown();

            buttonOnTask("Build board view", "Complete").doClick();
            assertEquals(before + 1, starsShown());

            buttonOnTask("Build board view", "Completed").doClick();
            assertEquals(before, starsShown());
        });
    }

    /** Whether a part of the window is on the screen the app is showing (the window itself isn't opened). */
    private boolean onScreen(Component component) {
        for (Component c = component; c != null && c != frame.getContentPane(); c = c.getParent()) {
            if (!c.isVisible()) {
                return false;
            }
        }
        return true;
    }

    /** Reads the number on the stars pill, like "★ 3". */
    private int starsShown() {
        final view.StarsShopBar bar = find(frame.getContentPane(), view.StarsShopBar.class);
        final JLabel label = find(bar, JLabel.class);
        return Integer.parseInt(label.getText().replaceAll("[^0-9]", ""));
    }

    @Test
    void finishingYourPartOfASharedTaskPutsItInProgressWithoutAStar() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            openTheBoard();
            final int before = starsShown();

            buttonOnTask("Finish README", "Complete").doClick();

            final Task readme = boards.getBoard(SampleBoard.ID).getTask(taskId("Finish README"));
            assertEquals(TaskStatus.IN_PROGRESS, readme.getStatus());
            assertTrue(readme.isCompletedBy(USER));
            assertEquals(before, starsShown());
            final BoardView board = find(frame.getContentPane(), BoardView.class);
            assertNotNull(findLabel(board, "In progress · your part done"));
            findButton(board, "In progress").doClick();
            assertNotNull(findLabel(board, "Finish README"));
            assertNull(findLabel(board, "Write filter tests"));
        });
    }

    @Test
    void aSpentStarCantBeTakenBackAndNewStarsStillShow() throws Exception {
        SwingUtilities.invokeAndWait(this::openTheBoard);
        // The sample board has two finished tasks, so two stars. Spend both on stickers.
        placeSticker();
        placeSticker();
        SwingUtilities.invokeAndWait(() -> {
            assertEquals(2, boards.getBoard(SampleBoard.ID).getStickers().size());
            assertEquals(0, starsShown());

            // Reopening a finished task would take back a spent star, so Completed is greyed out.
            final JButton spent = buttonOnTask("Write filter tests", "Completed");
            assertFalse(spent.isEnabled());
            assertTrue(spent.getToolTipText().contains("spent on a sticker"));

            // Finishing another task earns a star, and it shows straight away.
            buttonOnTask("Build board view", "Complete").doClick();
            assertEquals(1, starsShown());

            // With a star to give back, a finished task can be reopened again.
            final JButton reopen = buttonOnTask("Write filter tests", "Completed");
            assertTrue(reopen.isEnabled());
            reopen.doClick();
            assertEquals(TaskStatus.IN_PROGRESS,
                    boards.getBoard(SampleBoard.ID).getTask(taskId("Write filter tests")).getStatus());
            assertEquals(0, starsShown());
            assertFalse(buttonOnTask("Build board view", "Completed").isEnabled());
        });
    }

    /** Buys a sticker through the board's sticker layer and waits until it is saved and shown. */
    private void placeSticker() throws Exception {
        final int before = boards.getBoard(SampleBoard.ID).getStickers().size();
        SwingUtilities.invokeAndWait(() -> {
            final view.StickerLayer layer = find(frame.getContentPane(), view.StickerLayer.class);
            layer.stickerPicked("sticker-" + before, "");
            findButton(layer, "Save").doClick();
        });
        final long deadline = System.currentTimeMillis() + 5000;
        while (boards.getBoard(SampleBoard.ID).getStickers().size() == before
                && System.currentTimeMillis() < deadline) {
            Thread.sleep(20);
        }
        SwingUtilities.invokeAndWait(() -> { });
        SwingUtilities.invokeAndWait(() -> { });
    }

    @Test
    void backToDashboardLeavesTheBoard() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            openTheBoard();
            final BoardView board = find(frame.getContentPane(), BoardView.class);
            assertTrue(onScreen(board));

            findButton(frame.getContentPane(), "Back to dashboard").doClick();

            assertFalse(onScreen(board));
            assertTrue(onScreen(find(frame.getContentPane(), BoardCard.class)));
        });
    }

    @Test
    void backToDashboardStillLeavesTheBoardWhenLoadingCrashes() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            openTheBoard();
            final BoardView board = find(frame.getContentPane(), BoardView.class);
            boards.breakLoading = true;

            findButton(frame.getContentPane(), "Back to dashboard").doClick();

            assertFalse(onScreen(board));
            assertNotNull(findLabel(frame.getContentPane(), "Couldn't load your boards"));
        });
    }

    @Test
    void undoingYourPartOfASharedDoneTaskReopensItForEveryone() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            openTheBoard();

            buttonOnTask("Book study room", "Completed").doClick();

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
    void renamingTheSharedListAndMovingASharedTaskAreSaved() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            openTheBoard();

            final ListTitle shared = findTitle(frame.getContentPane(), "Shared");
            shared.startEditing();
            shared.getField().setText("Kitchen");
            shared.getField().postActionEvent();

            assertEquals("Kitchen", boards.getBoard(SampleBoard.ID).getTask(taskId("Finish README")).getListName());
            assertEquals("Kitchen", boards.getBoard(SampleBoard.ID).getTask(taskId("Book study room")).getListName());

            buttonOnTask("Book study room", "Move").doClick();
            final MoveMenu menu = find(frame.getContentPane(), TaskListsPanel.class).getLastMoveMenu();
            menu.getNewListField().setText("Trash");
            menu.getNewListField().postActionEvent();

            assertEquals("Trash", boards.getBoard(SampleBoard.ID).getTask(taskId("Book study room")).getListName());
            assertNotNull(findTitle(frame.getContentPane(), "Trash"));
        });
    }

    @Test
    void aTaskWithOnePersonStaysInTheirOwnList() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            openTheBoard();

            assertFalse(buttonOnTask("Pick sticker packs", "Move").isEnabled());
            assertEquals("marina's list",
                    boards.getBoard(SampleBoard.ID).getTask(taskId("Pick sticker packs")).getListName());
        });
    }

    private static ListTitle findTitle(Container root, String listName) {
        for (Component child : root.getComponents()) {
            if (child instanceof ListTitle && listName.equals(child.getName())) {
                return (ListTitle) child;
            }
            if (child instanceof Container) {
                final ListTitle found = findTitle((Container) child, listName);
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
        // Cards open when the mouse button is let go inside them, so give the card a size to click in.
        card.setSize(100, 100);
        final MouseEvent click = new MouseEvent(card, MouseEvent.MOUSE_RELEASED,
                System.currentTimeMillis(), 0, 5, 5, 1, false, MouseEvent.BUTTON1);
        for (MouseListener listener : card.getMouseListeners()) {
            listener.mouseReleased(click);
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
