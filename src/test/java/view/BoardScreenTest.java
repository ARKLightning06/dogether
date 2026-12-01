package view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import interface_adapter.board.BoardViewModel;
import interface_adapter.filter_tasks_by_status.FilterTasksController;
import interface_adapter.view_completion_count.ViewCompletionCountController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.filter_tasks_by_status.FilterTasksInputData;
import use_case.view_completion_count.ViewCompletionCountInputData;

/**
 * Tests that BoardScreen shows the board's title, passes the user to its panels,
 * and runs the add task action. The stars bar and sticker layer are left out here,
 * because the shop opens a window, which tests can't do without a screen.
 */
class BoardScreenTest {
    private BoardViewModel viewModel;
    private BoardScreen screen;
    private FilterTasksInputData lastFilter;
    private ViewCompletionCountInputData lastCount;
    private int addTaskClicks;

    @BeforeEach
    void setUp() {
        viewModel = new BoardViewModel();
        viewModel.setBoardId("board-1");
        final CompletionCountPanel completion = new CompletionCountPanel(viewModel,
                new ViewCompletionCountController(in -> lastCount = in));
        final FilterTasksPanel filter = new FilterTasksPanel(viewModel,
                new FilterTasksController(in -> lastFilter = in));
        screen = new BoardScreen(viewModel, null, completion, filter,
                new TaskListsPanel(viewModel), null, () -> addTaskClicks++);
    }

    @Test
    void showsTheBoardTitle() {
        viewModel.setTitle("Study group");
        viewModel.firePropertyChanged();

        assertEquals("Study group", screen.getTitleLabel().getText());
    }

    @Test
    void showsADefaultTitleWhenTheBoardHasNone() {
        viewModel.firePropertyChanged();

        assertEquals("Board", screen.getTitleLabel().getText());
    }

    @Test
    void refreshAsksBothPanelsForTheCurrentUser() {
        screen.setCurrentUsername("mavi");

        screen.refresh();

        assertEquals("mavi", lastCount.getUsername());
        assertEquals("mavi", lastFilter.getUsername());
        assertEquals("board-1", lastFilter.getBoardId());
    }

    @Test
    void addTaskButtonRunsTheAddTaskAction() {
        screen.getAddTaskButton().doClick();

        assertEquals(1, addTaskClicks);
    }

    @Test
    void worksWithoutTheStarsBarAndStickerLayer() {
        assertTrue(screen.getComponentCount() > 0);
    }
}
