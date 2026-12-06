package view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import interface_adapter.ViewManagerModel;
import interface_adapter.dashboard.DashboardViewModel;
import interface_adapter.load_dashboard.LoadDashboardController;
import interface_adapter.load_dashboard.LoadDashboardPresenter;
import java.awt.Component;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.ArrayList;
import java.time.LocalDate;
import java.util.Arrays;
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
    void boardsShowAsCards() {
        presenter.prepareSuccessView(new LoadDashboardOutputData(
                List.of("b1", "b2"), List.of("Family Chores", "Study Group"),
                List.of(1, 0), List.of(3, 2), List.of(1, 0),
                List.of(List.of("Milk"), List.of("Read ch. 4")),
                List.of(List.of("vida"), List.of("vida", "mavi")),
                List.of("Milk", ""), Arrays.asList(LocalDate.of(2026, 12, 8), null)));

        // 2 board cards, then the New board card
        assertEquals(3, view.getCardsPanel().getComponentCount());
        assertTrue(view.getCardsPanel().getComponent(0) instanceof BoardCard);
        assertTrue(view.getCardsPanel().getComponent(1) instanceof BoardCard);
        assertFalse(view.getEmptyLabel().isVisible());
        assertFalse(view.getErrorLabel().isVisible());
    }

    @Test
    void noBoardsShowsTheEmptyMessage() {
        presenter.prepareSuccessView(new LoadDashboardOutputData(List.of(), List.of(), List.of(), List.of(),
                List.of(), List.of(), List.of(), List.of(), List.of()));

        // only the New board card
        assertEquals(1, view.getCardsPanel().getComponentCount());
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

    /** Clicking a board's card opens that board, and clicking the last card starts a new board. */
    @Test
    void clickingCardsOpensTheBoardOrCreatesOne() {
        final List<String> opened = new ArrayList<>();
        final List<String> created = new ArrayList<>();
        view.setNavigation(() -> created.add("new"), opened::add);
        presenter.prepareSuccessView(new LoadDashboardOutputData(
                List.of("b1", "b2"), List.of("Family Chores", "Study Group"),
                List.of(1, 0), List.of(3, 2), List.of(1, 0),
                List.of(List.of("Milk"), List.of("Read ch. 4")),
                List.of(List.of("vida"), List.of("vida", "mavi")),
                List.of("Milk", ""), Arrays.asList(LocalDate.of(2026, 12, 8), null)));

        click(view.getCardsPanel().getComponent(1));
        click(view.getCardsPanel().getComponent(2));

        assertEquals(List.of("b2"), opened);
        assertEquals(List.of("new"), created);
    }

    /** Typing in the search box only shows the boards whose title matches, plus the New board card. */
    @Test
    void searchShowsOnlyMatchingBoards() {
        presenter.prepareSuccessView(new LoadDashboardOutputData(
                List.of("b1", "b2"), List.of("Family Chores", "Study Group"),
                List.of(1, 0), List.of(3, 2), List.of(1, 0),
                List.of(List.of("Milk"), List.of("Read ch. 4")),
                List.of(List.of("vida"), List.of("vida", "mavi")),
                List.of("Milk", ""), Arrays.asList(LocalDate.of(2026, 12, 8), null)));

        view.getSearchField().setText("study");

        assertEquals(2, view.getCardsPanel().getComponentCount());
    }

    /** Sign out runs whatever the app gave it. */
    @Test
    void signOutRunsTheSignOutAction() {
        final List<String> signedOut = new ArrayList<>();
        view.setOnSignOut(() -> signedOut.add("vida"));

        view.getSignOutButton().doClick();

        assertEquals(List.of("vida"), signedOut);
    }

    /** Sends a mouse click to a component, the way Swing does when the user clicks it. */
    private static void click(Component component) {
        // The cards aren't laid out on a screen in tests, so give them a size to click inside
        component.setSize(100, 100);
        final MouseEvent event = new MouseEvent(component, MouseEvent.MOUSE_RELEASED,
                System.currentTimeMillis(), 0, 5, 5, 1, false, MouseEvent.BUTTON1);
        for (MouseListener listener : component.getMouseListeners()) {
            listener.mouseReleased(event);
        }
    }
}
