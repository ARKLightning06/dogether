package view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entity.Permission;
import entity.TaskStatus;
import interface_adapter.board.BoardViewModel;
import interface_adapter.filter_tasks_by_status.FilterTasksController;
import interface_adapter.filter_tasks_by_status.FilterTasksPresenter;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.filter_tasks_by_status.FilterTasksInputData;
import use_case.filter_tasks_by_status.FilterTasksOutputData;

/**
 * Tests that FilterTasksPanel's status buttons and checkbox send the right input
 * to the controller, and that it shows what the presenter puts in BoardViewModel.
 */
class FilterTasksPanelTest {
    private BoardViewModel viewModel;
    private FilterTasksInputData lastInput;
    private FilterTasksPanel panel;

    @BeforeEach
    void setUp() {
        viewModel = new BoardViewModel();
        viewModel.getState().setBoardId("board-1");

        viewModel.setMembers(Map.of("mavi", Permission.EDIT));
        viewModel.setTaskIds(List.of("t1", "t2"));
        viewModel.setTaskNames(List.of("Clean fridge", "Buy milk"));

        final FilterTasksController controller =
                new FilterTasksController(in -> lastInput = in);

        panel = new FilterTasksPanel(viewModel, controller);
        panel.setCurrentUsername("mavi");
    }

    @Test
    void allIsSelectedAtTheStart() {
        assertNull(panel.getSelectedStatus());
        assertTrue(isChosen(null));
        assertFalse(isChosen(TaskStatus.TO_DO));
    }

    @Test
    void clickingAStatusButtonRunsTheFilter() {
        panel.getStatusButton(TaskStatus.DONE).doClick();

        assertEquals("mavi", lastInput.getUsername());
        assertEquals("board-1", lastInput.getBoardId());
        assertEquals(TaskStatus.DONE, lastInput.getStatus());
        assertTrue(lastInput.getMembers().isEmpty());
        assertTrue(isChosen(TaskStatus.DONE));
        assertFalse(isChosen(null));
    }

    @Test
    void clickingAllSendsNoStatus() {
        panel.getStatusButton(TaskStatus.DONE).doClick();

        panel.getStatusButton(null).doClick();

        assertNull(lastInput.getStatus());
        assertTrue(isChosen(null));
        assertFalse(isChosen(TaskStatus.DONE));
    }

    @Test
    void thereIsOneButtonForAllAndEachStatus() {
        assertEquals(FilterTasksPanel.ALL_LABEL, panel.getStatusButton(null).getText());
        assertEquals("To do", panel.getStatusButton(TaskStatus.TO_DO).getText());
        assertEquals("In progress", panel.getStatusButton(TaskStatus.IN_PROGRESS).getText());
        assertEquals("Done", panel.getStatusButton(TaskStatus.DONE).getText());
    }

    @Test
    void onlyMyTasksSendsTheCurrentUserAsTheMember() {
        panel.getOnlyMineBox().doClick();

        assertEquals(List.of("mavi"), lastInput.getMembers());
    }

    @Test
    void onlyMyTasksKeepsTheChosenStatus() {
        panel.getStatusButton(TaskStatus.IN_PROGRESS).doClick();

        panel.getOnlyMineBox().doClick();

        assertEquals(TaskStatus.IN_PROGRESS, lastInput.getStatus());
        assertEquals(List.of("mavi"), lastInput.getMembers());
    }

    @Test
    void showsHowManyTasksMatch() {
        final FilterTasksPresenter presenter = new FilterTasksPresenter(viewModel);
        presenter.prepareSuccessView(new FilterTasksOutputData(
                List.of("t1", "t2"), List.of("Clean fridge", "Buy milk")));

        assertEquals("2 tasks", panel.getCountLabel().getText());

        presenter.prepareSuccessView(new FilterTasksOutputData(List.of("t1"), List.of("Clean fridge")));

        assertEquals("1 task", panel.getCountLabel().getText());
    }

    @Test
    void showsTheErrorWhenFilteringFails() {
        final FilterTasksPresenter presenter = new FilterTasksPresenter(viewModel);
        presenter.prepareFailView("You are not a member of this board");

        assertEquals("You are not a member of this board", panel.getErrorLabel().getText());
    }

    @Test
    void eachStatusButtonHasItsOwnColour() {
        assertEquals(Theme.ACCENT, FilterTasksPanel.chosenColour(null));
        assertEquals(Theme.LAVENDER, FilterTasksPanel.chosenColour(TaskStatus.TO_DO));
        assertEquals(Theme.LEMON, FilterTasksPanel.chosenColour(TaskStatus.IN_PROGRESS));
        assertEquals(Theme.MINT, FilterTasksPanel.chosenColour(TaskStatus.DONE));
    }

    @Test
    void chosenStatusButtonsUseDarkTextOnTheirPastel() {
        panel.getStatusButton(TaskStatus.TO_DO).doClick();

        assertEquals(Theme.TEXT, panel.getStatusButton(TaskStatus.TO_DO).getForeground());
        assertEquals(Theme.MUTED, panel.getStatusButton(null).getForeground());
    }

    @Test
    void statusesAreShownInPlainWords() {
        assertEquals("To do", FilterTasksPanel.readable(TaskStatus.TO_DO));
        assertEquals("In progress", FilterTasksPanel.readable(TaskStatus.IN_PROGRESS));
        assertEquals("Done", FilterTasksPanel.readable(TaskStatus.DONE));
    }

    @Test
    void noUsernameShowsAMessageInsteadOfFiltering() {
        panel.setCurrentUsername(null);
        lastInput = null;

        panel.getOnlyMineBox().doClick();

        assertNull(lastInput);
        assertEquals("Log in to filter tasks", panel.getErrorLabel().getText());
    }

    private boolean isChosen(TaskStatus status) {
        return panel.isChosen(status);
    }
}
