package interface_adapter.add_task;

import interface_adapter.ViewManagerModel;
import interface_adapter.board.BoardViewModel;
import interface_adapter.edit_task.EditTaskViewModel;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import use_case.add_task.AddTaskOutputData;

/** Unit tests for the Add Task presenter. */
class AddTaskPresenterTest {
    private AddTaskPresenter presenter;
    private EditTaskViewModel editor;
    private BoardViewModel board;
    private ViewManagerModel navigation;
    private int editorEvents;
    private int boardEvents;
    private int navigationEvents;

    @BeforeEach
    void setUp() {
        editor = new EditTaskViewModel();
        board = new BoardViewModel();
        navigation = new ViewManagerModel();
        editor.getState().setName("Draft");
        editor.getState().setDescription("Draft description");
        editor.getState().setAssignees(List.of("alice"));
        board.setTaskIds(List.of("existing"));
        board.setTaskNames(List.of("Original"));
        board.setTotalCount(1);
        board.setCompletedCount(1);
        navigation.setActiveViewName(editor.getViewName());
        presenter = new AddTaskPresenter(editor, board, navigation);
        editor.addPropertyChangeListener(evt -> editorEvents++);
        board.addPropertyChangeListener(evt -> boardEvents++);
        navigation.addPropertyChangeListener(evt -> navigationEvents++);
    }

    @Test
    void successAppendsTaskAndNavigates() {
        presenter.prepareSuccessView(new AddTaskOutputData("new", "New task"));
        assertEquals(List.of("existing", "new"), board.getState().getTaskIds());
        assertEquals(List.of("Original", "New task"), board.getState().getTaskNames());
        assertEquals(2, board.getState().getTotalCount());
        assertEquals(1, board.getState().getCompletedCount());
        assertEquals("", editor.getState().getName());
        assertEquals("", editor.getState().getDescription());
        assertTrue(editor.getState().getAssignees().isEmpty());
        assertEquals(board.getViewName(), navigation.getActiveViewName());
        assertEquals(1, editorEvents);
        assertEquals(1, boardEvents);
        assertEquals(1, navigationEvents);
    }

    @Test
    void failurePreservesDraftAndBoard() {
        presenter.prepareFailView("Unable to save the task.");
        assertEquals("Draft", editor.getState().getName());
        assertEquals("Draft description", editor.getState().getDescription());
        assertEquals(List.of("alice"), editor.getState().getAssignees());
        assertEquals("Unable to save the task.", editor.getState().getError());
        assertEquals(List.of("existing"), board.getState().getTaskIds());
        assertEquals(1, board.getState().getTotalCount());
        assertEquals(editor.getViewName(), navigation.getActiveViewName());
        assertEquals(1, editorEvents);
        assertEquals(0, boardEvents);
        assertEquals(0, navigationEvents);
    }

    @Test
    void successHandlesEmptyBoard() {
        board.setTaskIds(List.of());
        board.setTaskNames(List.of());
        board.setTotalCount(0);
        board.setCompletedCount(0);
        presenter.prepareSuccessView(new AddTaskOutputData("first", "First task"));
        assertEquals(List.of("first"), board.getState().getTaskIds());
        assertEquals(List.of("First task"), board.getState().getTaskNames());
        assertEquals(1, board.getState().getTotalCount());
        assertEquals(0, board.getState().getCompletedCount());
    }

    @Test
    void successUpdatesCompletionLabel() {
        board.setCompletionLabel("1 of 1 tasks completed");
        presenter.prepareSuccessView(new AddTaskOutputData("new", "New task"));
        assertEquals("1 of 2 tasks completed", board.getState().getCompletionLabel());
    }
}
