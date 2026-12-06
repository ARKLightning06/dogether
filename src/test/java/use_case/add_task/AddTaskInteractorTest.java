package use_case.add_task;

import entity.Board;
import entity.PlacedSticker;
import entity.Sticker;
import entity.Permission;
import entity.Task;
import entity.TaskFactory;
import entity.TaskStatus;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Unit tests for the Add Task interactor. */
class AddTaskInteractorTest {
    private Board board;
    private RecordingDAO dao;
    private RecordingPresenter presenter;
    private AddTaskInteractor interactor;
    private static final LocalDate DEADLINE = LocalDate.of(2026, 12, 5);

    private static final class RecordingDAO implements AddTaskDataAccessInterface {
        private Board board;
        private int saves;
        private boolean loadFails;
        private boolean saveFails;

        @Override
        public Board getBoard(String boardId) {
            if (loadFails) {
                throw new RuntimeException("load failed");
            }
            return board.getId().equals(boardId) ? board : null;
        }

        @Override
        public void saveBoard(Board savedBoard) {
            if (saveFails) {
                throw new RuntimeException("save failed");
            }
            board = savedBoard;
            saves++;
        }
    }

    private static final class RecordingPresenter implements AddTaskOutputBoundary {
        private AddTaskOutputData success;
        private String error;

        @Override
        public void prepareSuccessView(AddTaskOutputData outputData) {
            success = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            error = errorMessage;
        }
    }

    @BeforeEach
    void setUp() {
        board = new Board("board1", "Test board", "alice");
        board.addMember("bob", Permission.EDIT);
        board.addMember("viewer", Permission.VIEW);
        board.addTask(new Task("existing", "Original", "", null,
                "#FFFFFF", List.of("alice")));
        dao = new RecordingDAO();
        dao.board = board;
        presenter = new RecordingPresenter();
        interactor = new AddTaskInteractor(dao, presenter, new TaskFactory());
    }

    private void execute(String user, String boardId, String name, String description,
                         LocalDate deadline, String colour, List<String> assignees) {
        interactor.execute(new AddTaskInputData(user, boardId, name, description,
                deadline, colour, assignees));
    }

    private void validInput() {
        execute("alice", "board1", "New task", "Description", DEADLINE,
                "#D4537E", List.of("bob", "viewer"));
    }

    private void assertFailure(String error) {
        assertEquals(error, presenter.error);
        assertNull(presenter.success);
        assertEquals(0, dao.saves);
        assertEquals(1, dao.board.getTasks().size());
        assertEquals("Original", dao.board.getTask("existing").getName());
    }

    @Test
    void successfulExecution() {
        validInput();
        assertNull(presenter.error);
        assertNotNull(presenter.success);
        assertEquals(1, dao.saves);
        assertEquals(2, dao.board.getTasks().size());
        Task created = dao.board.getTask(presenter.success.getTaskId());
        assertNotNull(created);
        assertEquals("New task", created.getName());
        assertEquals(created.getName(), presenter.success.getName());
        assertEquals("Description", created.getDescription());
        assertEquals(DEADLINE, created.getDeadline());
        assertEquals("#D4537E", created.getColour());
        assertEquals(List.of("bob", "viewer"), created.getAssignees());
        assertEquals(TaskStatus.TO_DO, created.getStatus());
        assertTrue(created.getCompletedBy().isEmpty());
        assertEquals("Original", dao.board.getTask("existing").getName());
        assertEquals(1, board.getTasks().size());
    }

    @Test
    void editorCanAddTask() {
        execute("bob", "board1", "Task", "", null, "#FFFFFF", List.of());
        assertNotNull(presenter.success);
        assertEquals(1, dao.saves);
    }

    @Test
    void acceptsNoDeadlineAndNoAssignees() {
        execute("alice", "board1", "Task", "", null, "#FFFFFF", List.of());
        Task created = dao.board.getTask(presenter.success.getTaskId());
        assertNull(created.getDeadline());
        assertTrue(created.getAssignees().isEmpty());
        assertFalse(created.isFullyComplete());
    }

    @Test
    void createsUniqueTaskIds() {
        validInput();
        String firstId = presenter.success.getTaskId();
        validInput();
        assertNotEquals(firstId, presenter.success.getTaskId());
        assertEquals(3, dao.board.getTasks().size());
        assertEquals(2, dao.saves);
    }

    @Test
    void loadFailureShowsError() {
        dao.loadFails = true;
        validInput();
        assertFailure("Unable to load the board.");
    }

    @Test
    void saveFailureShowsErrorAndPreservesBoard() {
        dao.saveFails = true;
        validInput();
        assertFailure("Unable to save the task.");
        assertSame(board, dao.board);
        assertEquals(1, board.getTasks().size());
    }

    @Test
    void inputDataDefensivelyCopiesAssignees() {
        List<String> assignees = new ArrayList<>(List.of("bob"));
        AddTaskInputData input = new AddTaskInputData("alice", "board1", "Task",
                "", null, "#FFFFFF", assignees);
        assignees.clear();
        assertEquals(List.of("bob"), input.getAssignees());
        assertThrows(UnsupportedOperationException.class,
                () -> input.getAssignees().add("alice"));
    }

    @Test
    void boardNotFound() {
        execute("alice", "missing", "Task", "", null, "#FFFFFF", List.of());
        assertFailure("Board not found.");
    }

    @Test
    void nonMemberRejected() {
        execute("stranger", "board1", "Task", "", null, "#FFFFFF", List.of());
        assertFailure("You do not have permission to add tasks to this board.");
    }

    @Test
    void viewOnlyRejected() {
        execute("viewer", "board1", "Task", "", null, "#FFFFFF", List.of());
        assertFailure("You do not have permission to add tasks to this board.");
    }

    @Test
    void nullAssigneesRejected() {
        execute("alice", "board1", "Task", "", null, "#FFFFFF", null);
        assertFailure("Task assignees cannot be null.");
    }

    @Test
    void nullAssigneeElementRejected() {
        execute("alice", "board1", "Task", "", null, "#FFFFFF", Arrays.asList("bob", null));
        assertFailure("All task assignees must be board members.");
    }

    @Test
    void nonMemberAssigneeRejected() {
        execute("alice", "board1", "Task", "", null, "#FFFFFF", List.of("stranger"));
        assertFailure("All task assignees must be board members.");
    }

    @Test
    void duplicateAssigneesRejected() {
        execute("alice", "board1", "Task", "", null, "#FFFFFF", List.of("bob", "bob"));
        assertFailure("Task cannot contain duplicate assignees.");
    }

    @Test
    void blankNameRejected() {
        execute("alice", "board1", "  ", "", null, "#FFFFFF", List.of());
        assertFailure("Task name cannot be empty.");
    }

    @Test
    void nullNameRejected() {
        execute("alice", "board1", null, "", null, "#FFFFFF", List.of());
        assertFailure("Task name cannot be empty.");
    }

    @Test
    void nullDescriptionRejected() {
        execute("alice", "board1", "Task", null, null, "#FFFFFF", List.of());
        assertFailure("Task description cannot be null.");
    }

    @Test
    void malformedColourRejected() {
        execute("alice", "board1", "Task", "", null, "#GGGGGG", List.of());
        assertFailure("Enter a valid colour.");
    }

    @Test
    void nullColourRejected() {
        execute("alice", "board1", "Task", "", null, null, List.of());
        assertFailure("Enter a valid colour.");
    }

    @Test
    void preservesExistingTaskCompletionRecords() {
        board.getTask("existing").markCompleteBy("alice");
        validInput();
        assertNotNull(presenter.success);
        Task existing = dao.board.getTask("existing");
        assertTrue(existing.isCompletedBy("alice"));
        assertTrue(existing.isFullyComplete());
        assertEquals(TaskStatus.DONE, existing.getStatus());
        assertEquals(List.of("alice"), existing.getAssignees());
        assertEquals(2, dao.board.getTasks().size());
    }

    @Test
    void preservesBoardMembersAndStickers() {
        board.addSticker(new PlacedSticker("placement1",
                new Sticker("sticker1", "Star", "https://example.com/star.png"),
                12, 34, "alice"));
        validInput();
        assertNotNull(presenter.success);
        assertEquals(board.getMembers(), dao.board.getMembers());
        assertEquals(board.getId(), dao.board.getId());
        assertEquals(board.getTitle(), dao.board.getTitle());
        assertEquals(board.getOwnerUsername(), dao.board.getOwnerUsername());
        assertEquals(1, dao.board.getStickers().size());
        PlacedSticker saved = dao.board.getStickers().get(0);
        assertEquals("placement1", saved.getPlacementId());
        assertEquals("sticker1", saved.getSticker().getId());
        assertEquals("Star", saved.getSticker().getTitle());
        assertEquals("https://example.com/star.png", saved.getSticker().getImageUrl());
        assertEquals(12, saved.getX());
        assertEquals(34, saved.getY());
        assertEquals("alice", saved.getAddedBy());
    }

    @Test
    void nullRequestingUsernameRejected() {
        execute(null, "board1", "Task", "", null, "#FFFFFF", List.of());
        assertFailure("You do not have permission to add tasks to this board.");
    }

    @Test
    void successfulRetryAfterSaveFailure() {
        dao.saveFails = true;
        validInput();
        assertFailure("Unable to save the task.");
        dao.saveFails = false;
        presenter.error = null;
        validInput();
        assertNull(presenter.error);
        assertNotNull(presenter.success);
        assertEquals(1, dao.saves);
        assertEquals(2, dao.board.getTasks().size());
        assertEquals("New task", dao.board.getTask(presenter.success.getTaskId()).getName());
        assertEquals(1, board.getTasks().size());
    }
}
