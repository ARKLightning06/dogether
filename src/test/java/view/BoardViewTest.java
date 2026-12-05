package view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entity.Permission;
import interface_adapter.board.BoardViewModel;
import interface_adapter.filter_tasks_by_status.FilterTasksController;
import interface_adapter.filter_tasks_by_status.FilterTasksPresenter;
import interface_adapter.view_completion_count.ViewCompletionCountController;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.filter_tasks_by_status.FilterTasksInputData;
import use_case.filter_tasks_by_status.FilterTasksOutputData;
import use_case.view_completion_count.ViewCompletionCountInputData;

/**
 * Tests that BoardView shows the board's title, passes the user to its panels,
 * and runs the add task action. The stars bar and sticker layer are left out here,
 * because the shop opens a window, which tests can't do without a screen.
 */
class BoardViewTest {
    private BoardViewModel viewModel;
    private BoardView boardView;
    private FilterTasksInputData lastFilter;
    private ViewCompletionCountInputData lastCount;
    private int addTaskClicks;
    private FilterTasksPanel filter;

    @BeforeEach
    void setUp() {
        viewModel = new BoardViewModel();
        viewModel.setBoardId("board-1");
        final CompletionCountPanel completion = new CompletionCountPanel(viewModel,
                new ViewCompletionCountController(in -> lastCount = in));
        filter = new FilterTasksPanel(viewModel,
                new FilterTasksController(in -> lastFilter = in));
        boardView = new BoardView(viewModel, null, completion, filter,
                new TaskListsPanel(viewModel), null, () -> addTaskClicks++);
    }

    @Test
    void showsTheBoardTitle() {
        viewModel.setTitle("Study group");
        viewModel.firePropertyChanged();

        assertEquals("Study group", boardView.getTitleLabel().getText());
    }

    @Test
    void showsADefaultTitleWhenTheBoardHasNone() {
        viewModel.firePropertyChanged();

        assertEquals("Board", boardView.getTitleLabel().getText());
    }

    @Test
    void refreshAsksBothPanelsForTheCurrentUser() {
        boardView.setCurrentUsername("mavi");

        boardView.refresh();

        assertEquals("mavi", lastCount.getUsername());
        assertEquals("mavi", lastFilter.getUsername());
        assertEquals("board-1", lastFilter.getBoardId());
    }

    @Test
    void addTaskButtonRunsTheAddTaskAction() {
        boardView.getAddTaskButton().doClick();

        assertEquals(1, addTaskClicks);
    }

    @Test
    void worksWithoutTheStarsBarAndStickerLayer() {
        assertTrue(boardView.getComponentCount() > 0);
    }

    @Test
    void showsTheErrorOnlyWhenThereIsOne() {
        viewModel.setError("Board not found");
        viewModel.firePropertyChanged();

        assertTrue(boardView.getErrorLabel().isVisible());
        assertEquals("Board not found", boardView.getErrorLabel().getText());

        viewModel.setError("");
        viewModel.firePropertyChanged();

        assertFalse(boardView.getErrorLabel().isVisible());
    }

    /**
     * Tests that clicking an editable filtered task invokes
     * the board's task click listener.
     */
    @Test
    void taskClickListenerAlsoWorksForFilterResults() {
        final List<String> clicked = new ArrayList<>();

        boardView.setCurrentUsername("mavi");

        viewModel.setMembers(Map.of("mavi", Permission.EDIT));
        viewModel.setTaskIds(List.of("t1"));
        viewModel.setTaskNames(List.of("Buy milk"));

        boardView.setTaskClickListener(clicked::add);

        new FilterTasksPresenter(viewModel).prepareSuccessView(
                new FilterTasksOutputData(
                        List.of("t1"), List.of("Buy milk")));

        filter.clickRow(0);

        assertEquals(List.of("t1"), clicked);
    }
}
