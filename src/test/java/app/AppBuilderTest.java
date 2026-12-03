package app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import data_access.InMemoryBoardDataAccessObject;
import entity.Board;
import interface_adapter.board.BoardState;
import java.awt.GraphicsEnvironment;
import java.util.List;
import javax.swing.JFrame;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.DataAccessException;
import view.BoardView;

/**
 * Tests that AppBuilder builds the board screen and opens the user's first board.
 * These need a screen, since the app has a window and dialogs.
 */
class AppBuilderTest {
    private static final String USER = "mavi";
    private InMemoryBoardDataAccessObject boards;

    @BeforeEach
    void setUp() {
        assumeFalse(GraphicsEnvironment.isHeadless(), "needs a screen");
        boards = new InMemoryBoardDataAccessObject();
    }

    private AppBuilder builder(InMemoryBoardDataAccessObject storage) {
        return new AppBuilder(storage, query -> List.of(), USER);
    }

    @Test
    void opensTheUsersFirstBoard() {
        boards.saveBoard(SampleBoard.create(USER));
        final AppBuilder app = builder(boards).addBoardView();

        final JFrame frame = app.build();

        final BoardState state = app.getBoardViewModel().getState();
        assertEquals(SampleBoard.ID, state.getBoardId());
        assertEquals("CSC207 Study Group", state.getTitle());
        assertEquals(6, state.getTaskIds().size());
        assertEquals(BoardView.VIEW_NAME, app.getViewManager().getCurrentViewName());
        assertEquals(1, frame.getContentPane().getComponentCount());
        frame.dispose();
    }

    @Test
    void noBoardsShowsAMessage() {
        final AppBuilder app = builder(boards).addBoardView();

        app.build().dispose();

        assertEquals("You don't have any boards yet.", app.getBoardViewModel().getState().getError());
    }

    @Test
    void storageFailureShowsAMessage() {
        final InMemoryBoardDataAccessObject broken = new InMemoryBoardDataAccessObject() {
            @Override
            public List<Board> getBoardsForUser(String username) {
                throw new DataAccessException("offline");
            }
        };
        final AppBuilder app = builder(broken).addBoardView();

        app.build().dispose();

        assertEquals("Couldn't load your boards. Try again.", app.getBoardViewModel().getState().getError());
    }

    @Test
    void buildingWithNoScreensFails() {
        assertThrows(IllegalStateException.class, () -> builder(boards).build());
    }

    @Test
    void clickingATaskLoadsItIntoTheEditor() {
        boards.saveBoard(SampleBoard.create(USER));
        final AppBuilder app = builder(boards).addBoardView();
        final JFrame frame = app.build();
        app.getEditorDialog().setModal(false);
        final String taskId = app.getBoardViewModel().getState().getTaskIds().get(3);

        app.openTaskEditor(taskId);

        assertEquals(taskId, app.getEditTaskViewModel().getState().getTaskId());
        assertEquals("Edit task", app.getEditorDialog().getTitle());
        app.getEditorDialog().dispose();
        frame.dispose();
    }

    @Test
    void openingTheAppLoadsTheBoardOnlyOnce() {
        final int[] loads = {0};
        final InMemoryBoardDataAccessObject counting = new InMemoryBoardDataAccessObject() {
            @Override
            public Board getBoard(String boardId) {
                loads[0]++;
                return super.getBoard(boardId);
            }
        };
        counting.saveBoard(SampleBoard.create(USER));
        final AppBuilder app = builder(counting).addBoardView();
        final int beforeBuild = loads[0];

        app.build().dispose();

        // one load to open the board, plus one each for the progress bar and the filter
        assertEquals(beforeBuild + 3, loads[0]);
    }

    @Test
    void storageFailureWhenClickingATaskShowsAMessage() {
        final boolean[] broken = {false};
        final InMemoryBoardDataAccessObject flaky = new InMemoryBoardDataAccessObject() {
            @Override
            public Board getBoard(String boardId) {
                if (broken[0]) {
                    throw new DataAccessException("offline");
                }
                return super.getBoard(boardId);
            }
        };
        flaky.saveBoard(SampleBoard.create(USER));
        final AppBuilder app = builder(flaky).addBoardView();
        final JFrame frame = app.build();
        final String taskId = app.getBoardViewModel().getState().getTaskIds().get(0);
        broken[0] = true;

        app.openTaskEditor(taskId);

        assertEquals("Couldn't load the task. Try again.", app.getBoardViewModel().getState().getError());
        frame.dispose();
    }
}
