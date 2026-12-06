package use_case.open_board;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import entity.Board;
import entity.Permission;
import entity.PlacedSticker;
import entity.Sticker;
import entity.Task;
import entity.TaskFactory;
import entity.TaskStatus;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.DataAccessException;

/**
 * Tests for OpenBoardInteractor.
 */
class OpenBoardInteractorTest {
    private FakeDataAccess dataAccess;
    private FakePresenter presenter;
    private OpenBoardInteractor interactor;

    @BeforeEach
    void setUp() {
        dataAccess = new FakeDataAccess();
        presenter = new FakePresenter();
        interactor = new OpenBoardInteractor(dataAccess, presenter);
    }

    /** A member opens a board and sees its title and tasks. */
    @Test
    void memberOpensBoard_showsItsTasks() {
        // Arrange
        final Board board = new Board("b1", "Study Group", "andrew");
        board.addMember("vida", Permission.EDIT);
        final Task task = new TaskFactory().create("Finish README", "Use cases section", null,
                "#F9D5E2", List.of("vida"));
        board.addTask(task);
        dataAccess.saveBoard(board);

        // Act
        interactor.execute(new OpenBoardInputData("vida", "b1"));

        // Assert
        assertNull(presenter.errorMessage);
        final OpenBoardOutputData output = presenter.outputData;
        assertEquals("b1", output.getBoardId());
        assertEquals("Study Group", output.getTitle());
        assertEquals(List.of(task.getId()), output.getTaskIds());
        assertEquals(List.of("Finish README"), output.getTaskNames());
        assertEquals(List.of("Use cases section"), output.getTaskDescriptions());
        assertNull(output.getTaskDeadlines().get(0));
        assertEquals(List.of(TaskStatus.TO_DO), output.getTaskStatuses());
        assertEquals(List.of(List.of("vida")), output.getTaskAssignees());
        assertEquals(List.of("#F9D5E2"), output.getTaskColours());
        assertEquals(Permission.EDIT, output.getMembers().get("vida"));
    }

    /** The board's stickers come through, and stars are finished tasks minus stickers placed. */
    @Test
    void boardWithStickers_showsStickersAndStarsLeft() {
        // Arrange: 3 tasks, 2 finished, and 1 sticker already bought
        final Board board = new Board("b1", "Family Chores", "vida");
        final TaskFactory factory = new TaskFactory();
        final Task dishes = factory.create("Wash dishes", "", null, "#F9D5E2", List.of("vida"));
        final Task trash = factory.create("Take out trash", "", null, "#C9EEDD", List.of("vida"));
        board.addTask(dishes);
        board.addTask(trash);
        board.addTask(factory.create("Tidy pantry", "", null, "#FBE3B2", List.of("vida")));
        dishes.markCompleteBy("vida");
        trash.markCompleteBy("vida");
        board.addSticker(new PlacedSticker("p1", new Sticker("s1", "Heart", "https://img/heart.png"),
                40, 60, "vida"));
        dataAccess.saveBoard(board);

        // Act
        interactor.execute(new OpenBoardInputData("vida", "b1"));

        // Assert
        final OpenBoardOutputData output = presenter.outputData;
        assertEquals(1, output.getStickers().size());
        final OpenBoardStickerData sticker = output.getStickers().get(0);
        assertEquals("p1", sticker.getPlacementId());
        assertEquals("https://img/heart.png", sticker.getImageUrl());
        assertEquals(40, sticker.getX());
        assertEquals(60, sticker.getY());
        assertEquals(1, output.getStars());
    }

    /** Looking up an unknown user (even null) in the members doesn't crash the board screen. */
    @Test
    void members_lookUpUnknownUser_returnsNull() {
        // Arrange
        dataAccess.saveBoard(new Board("b1", "Family Chores", "vida"));

        // Act
        interactor.execute(new OpenBoardInputData("vida", "b1"));

        // Assert
        assertNull(presenter.outputData.getMembers().get(null));
        assertNull(presenter.outputData.getMembers().get("andrew"));
    }

    /** A board with no tasks opens with empty task lists. */
    @Test
    void boardWithNoTasks_opensWithEmptyLists() {
        // Arrange
        dataAccess.saveBoard(new Board("b1", "Empty Board", "vida"));

        // Act
        interactor.execute(new OpenBoardInputData("vida", "b1"));

        // Assert
        assertNull(presenter.errorMessage);
        assertEquals("Empty Board", presenter.outputData.getTitle());
        assertEquals(List.of(), presenter.outputData.getTaskIds());
    }

    /** If Firebase can't be reached, the user sees an error. */
    @Test
    void firebaseFails_showsError() {
        // Arrange
        dataAccess.fail = true;

        // Act
        interactor.execute(new OpenBoardInputData("vida", "b1"));

        // Assert
        assertEquals("Couldn't open board. Try again.", presenter.errorMessage);
        assertNull(presenter.outputData);
    }

    /** A board id that doesn't exist shows "Board not found." */
    @Test
    void unknownBoard_showsNotFound() {
        // Act
        interactor.execute(new OpenBoardInputData("vida", "missing"));

        // Assert
        assertEquals("Board not found.", presenter.errorMessage);
        assertNull(presenter.outputData);
    }

    /** A user who isn't a member can't open the board. */
    @Test
    void notAMember_showsError() {
        // Arrange
        dataAccess.saveBoard(new Board("b1", "Andrew's Board", "andrew"));

        // Act
        interactor.execute(new OpenBoardInputData("vida", "b1"));

        // Assert
        assertEquals("You are not a member of this board.", presenter.errorMessage);
        assertNull(presenter.outputData);
    }

    /** A fake data access that keeps boards in a map and can pretend Firebase failed. */
    private static final class FakeDataAccess implements OpenBoardDataAccessInterface {
        private final Map<String, Board> boards = new HashMap<>();
        private boolean fail;

        void saveBoard(Board board) {
            boards.put(board.getId(), board);
        }

        @Override
        public Board getBoard(String boardId) {
            if (fail) {
                throw new DataAccessException("Firebase is down");
            }
            return boards.get(boardId);
        }
    }

    /** A fake presenter that remembers what the interactor sent it. */
    private static final class FakePresenter implements OpenBoardOutputBoundary {
        private OpenBoardOutputData outputData;
        private String errorMessage;

        @Override
        public void prepareSuccessView(OpenBoardOutputData outputData) {
            this.outputData = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            this.errorMessage = errorMessage;
        }
    }
}
