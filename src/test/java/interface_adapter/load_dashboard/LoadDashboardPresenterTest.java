package interface_adapter.load_dashboard;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import interface_adapter.dashboard.DashboardViewModel;
import interface_adapter.dashboard.DashboardState;
import interface_adapter.ViewManagerModel;
import use_case.load_dashboard.LoadDashboardOutputData;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

/**
 * Unit tests for LoadDashboardPresenter.
 */
public class LoadDashboardPresenterTest {

    /** Checks that prepareSuccessView shows the boards and clears the error. */
    @Test
    void prepareSuccessView_showsBoardsAndSwitchesToDashboard() {
        DashboardViewModel dashboardViewModel = new DashboardViewModel();
        ViewManagerModel viewManagerModel = new ViewManagerModel();
        LoadDashboardPresenter presenter = new LoadDashboardPresenter(dashboardViewModel , viewManagerModel);
        LoadDashboardOutputData outputData = new LoadDashboardOutputData(
                List.of("b1", "b2"), List.of("Madoka vs Goku", "Top 50 Manhwas"),
                List.of(1, 0), List.of(3, 2), List.of(1, 0),
                List.of(List.of("Rank the fights"), List.of("Read ch. 4")),
                List.of(List.of("vida"), List.of("vida", "mavi")),
                List.of("Milk", ""), Arrays.asList(LocalDate.of(2026, 12, 8), null));

        presenter.prepareSuccessView(outputData);

        DashboardState state = dashboardViewModel.getState();
        assertEquals(List.of("b1", "b2"), state.getBoardIds());
        assertEquals(List.of("Madoka vs Goku", "Top 50 Manhwas"), state.getBoardTitles());
        assertEquals(List.of(1, 0), state.getDoneCounts());
        assertEquals(List.of(3, 2), state.getTotalCounts());
        assertEquals(List.of(1, 0), state.getBoardStars());
        assertEquals(List.of("Read ch. 4"), state.getPreviewTasks().get(1));
        assertEquals(List.of("vida", "mavi"), state.getMemberNames().get(1));
        assertEquals(List.of("Milk", ""), state.getNextTaskNames());
        assertEquals(LocalDate.of(2026, 12, 8), state.getNextDeadlines().get(0));
        assertEquals("", state.getError());
        assertEquals(DashboardViewModel.VIEW_NAME, viewManagerModel.getActiveViewName());
    }

    /**
     * Checks that prepareFailView shows the error and clears old boards.
     */
    @Test
    void prepareFailView_showsErrorClearsOldBoardsAndSwitchesToDashboard() {
        DashboardViewModel dashboardViewModel = new DashboardViewModel();
        ViewManagerModel viewManagerModel = new ViewManagerModel();
        LoadDashboardPresenter presenter = new LoadDashboardPresenter( dashboardViewModel , viewManagerModel );

        DashboardState state = dashboardViewModel.getState();
        state.setBoardIds(List.of("old"));
        state.setBoardTitles(List.of("Farm in COD"));

        presenter.prepareFailView("Could not load boards");

        // the error equals the above message
        assertEquals("Could not load boards", state.getError());

        // the board IDs are empty
        assertTrue(state.getBoardIds().isEmpty());

        // the board titles are empty
        assertTrue(state.getBoardTitles().isEmpty());

        // the active view is the dashboard
        assertEquals(DashboardViewModel.VIEW_NAME, viewManagerModel.getActiveViewName());
    }
}
