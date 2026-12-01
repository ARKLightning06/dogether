package interface_adapter.load_dashboard;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import interface_adapter.dashboard.DashboardViewModel;
import interface_adapter.dashboard.DashboardState;
import interface_adapter.ViewManagerModel;
import use_case.load_dashboard.LoadDashboardOutputData;

import org.junit.jupiter.api.Test;
import java.util.List;

/**
 * Unit tests for LoadDashboardPresenter.
 */
public class LoadDashboardPresenterTest {

    /** Checks that prepareSuccessView shows the boards and clears the error. */
    @Test
    void prepareSuccessView_showsBoardsAndSwitchesToDashboard() {
        DashboardViewModel dashboardViewModel = new DashboardViewModel();
        ViewManagerModel viewManagerModel =  new ViewManagerModel();
        LoadDashboardPresenter presenter = new LoadDashboardPresenter( dashboardViewModel , viewManagerModel );
        LoadDashboardOutputData outputData = new LoadDashboardOutputData(
                List.of("b1", "b2"), List.of( "Madoka vs Goku" , "Top 50 Manhwas" ));

        presenter.prepareSuccessView(outputData);

        //Assert
        DashboardState state = dashboardViewModel.getState();
        assertEquals(List.of("b1", "b2"), state.getBoardIds());
        assertEquals( List.of( "Madoka vs Goku" , "Top 50 Manhwas" ), state.getBoardTitles());
        assertEquals("", state.getError());
        assertEquals(DashboardViewModel.VIEW_NAME, viewManagerModel.getActiveViewName());
    }

    /**
     * Checks that prepareFailView shows the error and clears old boards.
     * */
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
