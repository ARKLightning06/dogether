package interface_adapter.open_board;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entity.Permission;
import entity.TaskStatus;
import interface_adapter.board.BoardState;
import interface_adapter.board.BoardViewModel;
import interface_adapter.dashboard.DashboardViewModel;
import java.awt.Point;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.open_board.OpenBoardOutputData;
import use_case.open_board.OpenBoardStickerData;
import use_case.open_board.OpenBoardTaskData;

/**
 * Tests that OpenBoardPresenter fills the board screen's state and shows errors on the dashboard.
 */
class OpenBoardPresenterTest {
    private BoardViewModel boardViewModel;
    private DashboardViewModel dashboardViewModel;
    private OpenBoardPresenter presenter;
    private int boardFires;

    @BeforeEach
    void setUp() {
        boardViewModel = new BoardViewModel();
        dashboardViewModel = new DashboardViewModel();
        presenter = new OpenBoardPresenter(boardViewModel, dashboardViewModel);
        boardFires = 0;
        boardViewModel.addPropertyChangeListener(evt -> boardFires++);
    }

    /** The board's title, tasks, members, stickers and stars all reach BoardState, with one redraw. */
    @Test
    void prepareSuccessView_fillsTheBoardState() {
        // Arrange
        final LocalDate due = LocalDate.of(2026, 12, 8);
        final List<OpenBoardTaskData> tasks = List.of(
                new OpenBoardTaskData("t1", "Wash dishes", "", due, TaskStatus.DONE, List.of("vida"), "#F9D5E2"),
                new OpenBoardTaskData("t2", "Plan menu", "", null, TaskStatus.TO_DO,
                        List.of("vida", "mavi"), "#C9EEDD"));
        final List<OpenBoardStickerData> stickers = List.of(
                new OpenBoardStickerData("p1", "https://img/heart.png", 40, 60));
        final OpenBoardOutputData output = new OpenBoardOutputData("b1", "Family Chores", tasks,
                Map.of("vida", Permission.EDIT, "mavi", Permission.VIEW), stickers, 2);

        // Act
        presenter.prepareSuccessView(output);

        // Assert
        final BoardState state = boardViewModel.getState();
        assertEquals("b1", state.getBoardId());
        assertEquals("Family Chores", state.getTitle());
        assertEquals(List.of("t1", "t2"), state.getTaskIds());
        assertEquals(List.of("Wash dishes", "Plan menu"), state.getTaskNames());
        assertEquals(List.of("vida's list", "Shared"), state.getTaskListNames());
        assertEquals(due, state.getTaskDeadlines().get(0));
        assertEquals(List.of(TaskStatus.DONE, TaskStatus.TO_DO), state.getTaskStatuses());
        assertEquals(Permission.VIEW, state.getMembers().get("mavi"));
        assertEquals(List.of("p1"), state.getPlacementIds());
        assertEquals(List.of("https://img/heart.png"), state.getImageUrls());
        assertEquals(List.of(new Point(40, 60)), state.getPositions());
        assertEquals(2, state.getStars());
        assertEquals("", state.getError());
        assertEquals(1, boardFires);
    }

    /** A task put in a named list shows in that list instead of the default one. */
    @Test
    void prepareSuccessView_usesTheChosenListName() {
        final List<OpenBoardTaskData> tasks = List.of(
                new OpenBoardTaskData("t1", "Wash dishes", "", null, TaskStatus.TO_DO,
                        List.of("vida", "mavi"), "#F9D5E2", "Kitchen"),
                new OpenBoardTaskData("t2", "Plan menu", "", null, TaskStatus.TO_DO,
                        List.of("vida", "mavi"), "#C9EEDD", null));
        presenter.prepareSuccessView(new OpenBoardOutputData("b1", "Family Chores", tasks,
                Map.of("vida", Permission.EDIT), List.of(), 0));

        assertEquals(List.of("Kitchen", "Shared"), boardViewModel.getState().getTaskListNames());
    }

    /** A task with nobody assigned goes in Unassigned, not Shared. */
    @Test
    void prepareSuccessView_taskWithNobodyIsUnassigned() {
        final List<OpenBoardTaskData> tasks = List.of(
                new OpenBoardTaskData("t1", "Wash dishes", "", null, TaskStatus.TO_DO,
                        List.of(), "#F9D5E2", null));
        presenter.prepareSuccessView(new OpenBoardOutputData("b1", "Family Chores", tasks,
                Map.of("vida", Permission.EDIT), List.of(), 0));

        assertEquals(List.of("Unassigned"), boardViewModel.getState().getTaskListNames());
    }

    /** Opening a different board clears what was left over from the last one, like filter results. */
    @Test
    void prepareSuccessView_differentBoard_startsFromCleanState() {
        // Arrange: the screen still shows filter results from board "old"
        boardViewModel.setBoardId("old");
        boardViewModel.setVisibleTaskIds(List.of("x1"));
        final OpenBoardOutputData output = new OpenBoardOutputData("b1", "Family Chores", List.of(),
                Map.of("vida", Permission.EDIT), List.of(), 0);

        // Act
        presenter.prepareSuccessView(output);

        // Assert
        assertTrue(boardViewModel.getState().getVisibleTaskIds().isEmpty());
        assertEquals("b1", boardViewModel.getState().getBoardId());
    }

    /** A failure is shown on the dashboard, and the board screen isn't touched. */
    @Test
    void prepareFailView_showsErrorOnDashboard() {
        // Act
        presenter.prepareFailView("Board not found.");

        // Assert
        assertEquals("Board not found.", dashboardViewModel.getState().getError());
        assertEquals(0, boardFires);
    }
}
