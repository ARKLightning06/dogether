package view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import interface_adapter.ViewManagerModel;
import interface_adapter.dashboard.DashboardViewModel;
import interface_adapter.load_dashboard.LoadDashboardController;
import interface_adapter.load_dashboard.LoadDashboardPresenter;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.load_dashboard.LoadDashboardInputData;
import use_case.load_dashboard.LoadDashboardOutputData;

/**
 * Tests that DashboardView shows the boards, the empty message and the error
 * from DashboardViewModel, and that Try again reloads the boards.
 */
class DashboardViewTest {
    private DashboardViewModel viewModel;
    private LoadDashboardInputData lastInput;
    private DashboardView view;
    private LoadDashboardPresenter presenter;

    @BeforeEach
    void setUp() {
        viewModel = new DashboardViewModel();
        viewModel.getState().setUsername("vida");
        final LoadDashboardController controller = new LoadDashboardController(in -> lastInput = in);
        view = new DashboardView(viewModel, controller);
        presenter = new LoadDashboardPresenter(viewModel, new ViewManagerModel());
    }

    @Test
    void boardsShowInTheList() {
        presenter.prepareSuccessView(new LoadDashboardOutputData(
                List.of("b1", "b2"), List.of("Family Chores", "Study Group"),
                List.of(1, 0), List.of(3, 2), List.of(1, 0),
                List.of(List.of("Milk"), List.of("Read ch. 4")),
                List.of(List.of("vida"), List.of("vida", "mavi"))));

        assertEquals(2, view.getBoardListModel().getSize());
        assertEquals("Family Chores", view.getBoardListModel().getElementAt(0));
        assertFalse(view.getEmptyLabel().isVisible());
        assertFalse(view.getErrorLabel().isVisible());
    }

    @Test
    void noBoardsShowsTheEmptyMessage() {
        presenter.prepareSuccessView(new LoadDashboardOutputData(List.of(), List.of(), List.of(), List.of(),
                List.of(), List.of(), List.of()));

        assertEquals(0, view.getBoardListModel().getSize());
        assertTrue(view.getEmptyLabel().isVisible());
        assertFalse(view.getTryAgainButton().isVisible());
    }

    @Test
    void errorShowsMessageAndTryAgain() {
        presenter.prepareFailView("Couldn't load boards for vida. Try again.");

        assertEquals("Couldn't load boards for vida. Try again.", view.getErrorLabel().getText());
        assertTrue(view.getErrorLabel().isVisible());
        assertTrue(view.getTryAgainButton().isVisible());
        assertFalse(view.getEmptyLabel().isVisible());
    }

    @Test
    void tryAgainReloadsTheCurrentUsersBoards() {
        presenter.prepareFailView("Couldn't load boards for vida. Try again.");

        view.getTryAgainButton().doClick();

        assertEquals("vida", lastInput.getUsername());
    }
}
