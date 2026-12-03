package use_case.load_dashboard;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entity.Board;
import entity.Permission;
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
    private static class FakePresenter implements LoadDashboardOutputBoundary {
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
}
