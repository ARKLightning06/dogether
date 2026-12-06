package use_case.load_dashboard;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entity.Board;
import entity.Permission;
import entity.Task;
import entity.TaskFactory;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import use_case.DataAccessException;

/**
 * Tests for LoadDashboardInteractor.
 */
class LoadDashboardInteractorTest {

    /** Pretends to be storage: holds every board, returns only the user's. */
    private static class FakeDataAccess implements LoadDashboardDataAccessInterface {
        private final List<Board> allBoards;
        boolean fail;
        String requestedUsername;

        FakeDataAccess(List<Board> allBoards) {
            this.allBoards = allBoards;
        }

        @Override
        public List<Board> getBoardsForUser(String username) {
            this.requestedUsername = username;
            if (fail) {
                throw new DataAccessException("Storage is down");
            }
            List<Board> result = new ArrayList<>();
            for (Board board : allBoards) {
                if (board.hasMember(username)) {
                    result.add(board);
                }
            }
            return result;
        }
    }

    /** Pretends to be the screen: remembers what it was sent. */
    private static final class FakePresenter implements LoadDashboardOutputBoundary {
        LoadDashboardOutputData successData;
        String error;

        @Override
        public void prepareSuccessView(LoadDashboardOutputData outputData) {
            this.successData = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            this.error = errorMessage;
        }
    }

    @Test
    void execute_userHasBoards_showsTheirIdsAndTitles() {
        Board chores = new Board("b1", "Family Chores", "vida");
        Board study = new Board("b2", "Study Group", "vida");
        FakeDataAccess dataAccess = new FakeDataAccess(List.of(chores, study));
        FakePresenter presenter = new FakePresenter();
        LoadDashboardInteractor interactor = new LoadDashboardInteractor(dataAccess, presenter);

        interactor.execute(new LoadDashboardInputData("vida"));

        assertEquals(List.of("b1", "b2"), presenter.successData.getBoardIds());
        assertEquals(List.of("Family Chores", "Study Group"), presenter.successData.getBoardTitles());
        assertNull(presenter.error);
    }

    @Test
    void execute_userHasNoBoards_showsEmptyDashboard() {
        FakeDataAccess dataAccess = new FakeDataAccess(List.of());
        FakePresenter presenter = new FakePresenter();
        LoadDashboardInteractor interactor = new LoadDashboardInteractor(dataAccess, presenter);

        interactor.execute(new LoadDashboardInputData("vida"));

        assertTrue(presenter.successData.getBoardIds().isEmpty());
        assertTrue(presenter.successData.getBoardTitles().isEmpty());
        assertNull(presenter.error);
    }

    @Test
    void execute_boardsCannotLoad_showsError() {
        FakeDataAccess dataAccess = new FakeDataAccess(List.of());
        dataAccess.fail = true;
        FakePresenter presenter = new FakePresenter();
        LoadDashboardInteractor interactor = new LoadDashboardInteractor(dataAccess, presenter);

        interactor.execute(new LoadDashboardInputData("vida"));

        assertNull(presenter.successData);
        assertEquals("Couldn't load boards for vida. Try again.", presenter.error);
    }

    @Test
    void execute_onlyShowsBoardsTheUserBelongsTo() {
        Board vidaBoard = new Board("b1", "Vida's Board", "vida");
        Board andrewBoard = new Board("b2", "Andrew's Board", "andrew");
        Board sharedBoard = new Board("b3", "Shared Board", "andrew");
        sharedBoard.addMember("vida", Permission.EDIT);
        FakeDataAccess dataAccess = new FakeDataAccess(List.of(vidaBoard, andrewBoard, sharedBoard));
        FakePresenter presenter = new FakePresenter();
        LoadDashboardInteractor interactor = new LoadDashboardInteractor(dataAccess, presenter);

        interactor.execute(new LoadDashboardInputData("vida"));

        assertEquals("vida", dataAccess.requestedUsername);
        assertEquals(List.of("b1", "b3"), presenter.successData.getBoardIds());
    }

    /** Each board's card gets its done and total counts, stars left, unfinished tasks and members. */
    @Test
    void execute_boardWithTasks_showsCountsStarsPreviewAndMembers() {
        // Arrange: 3 tasks, 1 finished, no stickers
        Board chores = new Board("b1", "Family Chores", "vida");
        chores.addMember("mavi", Permission.EDIT);
        TaskFactory factory = new TaskFactory();
        Task dishes = factory.create("Wash dishes", "", null, "#F9D5E2", List.of("vida"));
        chores.addTask(dishes);
        chores.addTask(factory.create("Take out trash", "", null, "#C9EEDD", List.of("vida")));
        chores.addTask(factory.create("Buy milk", "", null, "#FBE3B2", List.of("mavi")));
        dishes.markCompleteBy("vida");
        FakeDataAccess dataAccess = new FakeDataAccess(List.of(chores));
        FakePresenter presenter = new FakePresenter();
        LoadDashboardInteractor interactor = new LoadDashboardInteractor(dataAccess, presenter);

        // Act
        interactor.execute(new LoadDashboardInputData("vida"));

        // Assert
        LoadDashboardOutputData output = presenter.successData;
        assertEquals(List.of(1), output.getDoneCounts());
        assertEquals(List.of(3), output.getTotalCounts());
        assertEquals(List.of(1), output.getBoardStars());
        assertEquals(List.of("Take out trash", "Buy milk"), output.getPreviewTasks().get(0));
        assertTrue(output.getMemberNames().get(0).contains("vida"));
        assertTrue(output.getMemberNames().get(0).contains("mavi"));
    }

    /** The card's "next up" is the unfinished task with the earliest deadline; done tasks don't count. */
    @Test
    void execute_nextTaskIsTheEarliestUnfinishedDeadline() {
        // Arrange
        Board chores = new Board("b1", "Family Chores", "vida");
        TaskFactory factory = new TaskFactory();
        Task bills = factory.create("Pay bills", "", LocalDate.of(2026, 12, 1), "#F9D5E2", List.of("vida"));
        chores.addTask(bills);
        chores.addTask(factory.create("Buy gifts", "", LocalDate.of(2026, 12, 15), "#C9EEDD", List.of("vida")));
        chores.addTask(factory.create("Take out trash", "", LocalDate.of(2026, 12, 8), "#FBE3B2", List.of("vida")));
        chores.addTask(factory.create("Tidy pantry", "", null, "#DEDAFB", List.of("vida")));
        bills.markCompleteBy("vida");
        FakePresenter presenter = new FakePresenter();
        LoadDashboardInteractor interactor =
                new LoadDashboardInteractor(new FakeDataAccess(List.of(chores)), presenter);

        // Act
        interactor.execute(new LoadDashboardInputData("vida"));

        // Assert
        assertEquals(List.of("Take out trash"), presenter.successData.getNextTaskNames());
        assertEquals(LocalDate.of(2026, 12, 8), presenter.successData.getNextDeadlines().get(0));
    }

    /** A board with no deadlines has no "next up". */
    @Test
    void execute_noDeadlines_nextTaskIsEmpty() {
        Board chores = new Board("b1", "Family Chores", "vida");
        chores.addTask(new TaskFactory().create("Tidy pantry", "", null, "#DEDAFB", List.of("vida")));
        FakePresenter presenter = new FakePresenter();
        LoadDashboardInteractor interactor =
                new LoadDashboardInteractor(new FakeDataAccess(List.of(chores)), presenter);

        interactor.execute(new LoadDashboardInputData("vida"));

        assertEquals(List.of(""), presenter.successData.getNextTaskNames());
        assertNull(presenter.successData.getNextDeadlines().get(0));
    }
}
