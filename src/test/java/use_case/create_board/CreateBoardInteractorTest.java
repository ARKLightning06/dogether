package use_case.create_board;

import entity.Board;
import entity.BoardFactory;
import entity.Invitation;
import entity.Permission;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit test suite for {@link CreateBoardInteractor}.
 * Verifies all execution paths of the Create Board use case—including successful board
 * creation, whitespace trimming, optional invitee handling, and every input validation
 * failure condition—using lightweight in-memory test doubles instead of a real database or UI.
 */
class CreateBoardInteractorTest {

    // In-memory fake DAO to simulate user lookups and record saved boards/invitations
    private InMemoryCreateBoardDataAccess dataAccess;

    // Spy presenter to capture whether prepareSuccessView or prepareFailView was triggered
    private TestCreateBoardPresenter presenter;

    // Factory used by the interactor to instantiate new Board entities
    private BoardFactory boardFactory;

    // The system under test (SUT)
    private CreateBoardInteractor interactor;

    /**
     * Initializes a clean test environment before each test method runs.
     * Resets the in-memory data store, presenter spy, and interactor instance,
     * and seeds a few valid user accounts for invitation tests.
     */
    @BeforeEach
    void setUp() {
        dataAccess = new InMemoryCreateBoardDataAccess();
        presenter = new TestCreateBoardPresenter();
        // Adjust constructor arguments if your BoardFactory requires specific parameters
        boardFactory = new BoardFactory();
        interactor = new CreateBoardInteractor(dataAccess, presenter, boardFactory);

        // Seed existing users so userExists(...) returns true for these usernames
        dataAccess.addExistingUser("alice");
        dataAccess.addExistingUser("bob");
        dataAccess.addExistingUser("charlie");
    }

    /**
     * Tests the happy path where a valid owner, title (with leading/trailing spaces),
     * and map of existing invitees are provided.
     * Verifies that the title is trimmed, the board and invitations are saved,
     * and the presenter's success view is invoked with matching board data.
     */
    @Test
    void execute_ValidInputWithInvitees_SavesBoardAndInvitationsAndCallsSuccessView() {
        // Arrange: Use LinkedHashMap to preserve deterministic insertion order for assertions
        Map<String, Permission> invitees = new LinkedHashMap<>();
        invitees.put("bob", Permission.EDIT);
        invitees.put("charlie", Permission.VIEW);

        // Include extra whitespace around the title to verify trimming behavior
        CreateBoardInputData inputData = new CreateBoardInputData("alice", "  Project Sprint  ", invitees);

        // Act: Execute the use case
        interactor.execute(inputData);

        // Assert: Presenter received success output and no failure error
        assertNotNull(presenter.successOutput, "Expected prepareSuccessView to be called");
        assertNull(presenter.failError, "Expected prepareFailView not to be called");
        assertEquals("Project Sprint", presenter.successOutput.getTitle(), "Board title should be trimmed");
        assertNotNull(presenter.successOutput.getBoardId(), "Generated board ID should not be null");

        // Assert: Exactly one board was persisted with the expected title and ID
        assertEquals(1, dataAccess.savedBoards.size(), "Expected exactly 1 board to be saved");
        Board savedBoard = dataAccess.savedBoards.get(0);
        assertEquals("Project Sprint", savedBoard.getTitle());
        assertEquals(presenter.successOutput.getBoardId(), savedBoard.getId());

        // Assert: One invitation was persisted for each valid invitee
        assertEquals(2, dataAccess.savedInvitations.size(), "Expected 2 invitations to be saved");
    }

    /**
     * Tests board creation when the invitees map is {@code null} (i.e., no users invited).
     * Verifies that the interactor handles null invitees gracefully without throwing a
     * NullPointerException, saves the board, and triggers the success view.
     */
    @Test
    void execute_ValidInputWithNullInvitees_SavesBoardAndCallsSuccessView() {
        // Arrange: Pass null for the invitees map
        CreateBoardInputData inputData = new CreateBoardInputData("alice", "Solo Board", null);

        // Act
        interactor.execute(inputData);

        // Assert: Board is created and saved with zero invitations
        assertNotNull(presenter.successOutput, "Expected prepareSuccessView to be called");
        assertNull(presenter.failError, "Expected prepareFailView not to be called");
        assertEquals("Solo Board", presenter.successOutput.getTitle());
        assertEquals(1, dataAccess.savedBoards.size(), "Expected 1 board to be saved");
        assertTrue(dataAccess.savedInvitations.isEmpty(), "Expected no invitations to be saved");
    }

    /**
     * Tests validation when the board title is {@code null}.
     * Verifies that execution aborts early, triggers the failure view with the expected
     * message, and does not persist any board to storage.
     */
    @Test
    void execute_NullTitle_CallsFailView() {
        // Arrange
        CreateBoardInputData inputData = new CreateBoardInputData("alice", null, new HashMap<>());

        // Act
        interactor.execute(inputData);

        // Assert
        assertEquals("Board title cannot be empty.", presenter.failError);
        assertNull(presenter.successOutput, "Success view should not be called on validation failure");
        assertTrue(dataAccess.savedBoards.isEmpty(), "No board should be saved when title is null");
    }

    /**
     * Tests validation when the board title consists solely of whitespace characters.
     * Verifies that blank titles are rejected just like null titles.
     */
    @Test
    void execute_BlankTitle_CallsFailView() {
        // Arrange
        CreateBoardInputData inputData = new CreateBoardInputData("alice", "   ", new HashMap<>());

        // Act
        interactor.execute(inputData);

        // Assert
        assertEquals("Board title cannot be empty.", presenter.failError);
        assertNull(presenter.successOutput, "Success view should not be called on validation failure");
        assertTrue(dataAccess.savedBoards.isEmpty(), "No board should be saved when title is blank");
    }

    /**
     * Tests validation when {@code ownerUsername} is {@code null}.
     * Verifies the null-owner guard added during pull request review.
     */
    @Test
    void execute_NullOwnerUsername_CallsFailView() {
        // Arrange
        CreateBoardInputData inputData = new CreateBoardInputData(null, "Team Board", new HashMap<>());

        // Act
        interactor.execute(inputData);

        // Assert
        assertEquals("Owner username cannot be empty.", presenter.failError);
        assertNull(presenter.successOutput, "Success view should not be called when owner is null");
        assertTrue(dataAccess.savedBoards.isEmpty(), "No board should be saved when owner is null");
    }

    /**
     * Tests validation when {@code ownerUsername} contains only whitespace characters.
     * Verifies the blank-owner guard added during pull request review.
     */
    @Test
    void execute_BlankOwnerUsername_CallsFailView() {
        // Arrange
        CreateBoardInputData inputData = new CreateBoardInputData("   ", "Team Board", new HashMap<>());

        // Act
        interactor.execute(inputData);

        // Assert
        assertEquals("Owner username cannot be empty.", presenter.failError);
        assertNull(presenter.successOutput, "Success view should not be called when owner is blank");
        assertTrue(dataAccess.savedBoards.isEmpty(), "No board should be saved when owner is blank");
    }

    /**
     * Tests validation preventing a board owner from inviting themselves to their own board.
     * Verifies that self-invitation triggers the failure view before any board or invitation is saved.
     */
    @Test
    void execute_InvitingSelf_CallsFailViewAndDoesNotSave() {
        // Arrange: Add the board owner ("alice") to the invitees map
        Map<String, Permission> invitees = new HashMap<>();
        invitees.put("alice", Permission.EDIT);

        CreateBoardInputData inputData = new CreateBoardInputData("alice", "Team Board", invitees);

        // Act
        interactor.execute(inputData);

        // Assert: Failure view is called and nothing is persisted
        assertEquals("You cannot invite yourself to the board.", presenter.failError);
        assertNull(presenter.successOutput);
        assertTrue(dataAccess.savedBoards.isEmpty(), "Board should not be saved if invitee validation fails");
        assertTrue(dataAccess.savedInvitations.isEmpty(), "Invitations should not be saved on failure");
    }

    /**
     * Tests validation when an invited username does not exist in the data store.
     * Verifies that the interactor rejects unknown users and aborts before saving anything.
     */
    @Test
    void execute_NonExistentInvitee_CallsFailViewAndDoesNotSave() {
        // Arrange: Include a username that was never registered in dataAccess
        Map<String, Permission> invitees = new HashMap<>();
        invitees.put("unknown_user", Permission.VIEW);

        CreateBoardInputData inputData = new CreateBoardInputData("alice", "Team Board", invitees);

        // Act
        interactor.execute(inputData);

        // Assert: Error message identifies the missing user and nothing is persisted
        assertEquals("User does not exist: unknown_user", presenter.failError);
        assertNull(presenter.successOutput);
        assertTrue(dataAccess.savedBoards.isEmpty(), "Board should not be saved if an invitee does not exist");
        assertTrue(dataAccess.savedInvitations.isEmpty(), "Invitations should not be saved on failure");
    }

    // =========================================================================
    // Test Doubles (In-Memory Data Access & Spy Presenter)
    // =========================================================================

    /**
     * Lightweight in-memory implementation of {@link CreateBoardDataAccessInterface}.
     * Simulates database lookups and records saved boards and invitations in lists
     * so unit tests can inspect persisted state directly.
     */
    private static final class InMemoryCreateBoardDataAccess implements CreateBoardDataAccessInterface {
        // Set of usernames considered registered in the test environment
        private final Set<String> existingUsers = new HashSet<>();

        // Captures all boards passed to saveBoard(...) during a test
        private final List<Board> savedBoards = new ArrayList<>();

        // Captures all invitations passed to saveInvitation(...) during a test
        private final List<Invitation> savedInvitations = new ArrayList<>();

        /**
         * Registers a mock user so {@link #userExists(String)} returns {@code true} for them.
         *
         * @param username The username to register.
         */
        void addExistingUser(String username) {
            existingUsers.add(username);
        }

        @Override
        public boolean userExists(String username) {
            return existingUsers.contains(username);
        }

        @Override
        public void saveBoard(Board board) {
            savedBoards.add(board);
        }

        @Override
        public void saveInvitation(Invitation invitation) {
            savedInvitations.add(invitation);
        }
    }

    /**
     * Spy implementation of {@link CreateBoardOutputBoundary}.
     * Captures the output data or error string passed by the interactor so test assertions
     * can verify which presenter method was called and with what values.
     */
    private static final class TestCreateBoardPresenter implements CreateBoardOutputBoundary {
        // Stores the output data if prepareSuccessView(...) was called; otherwise null
        private CreateBoardOutputData successOutput;

        // Stores the error message if prepareFailView(...) was called; otherwise null
        private String failError;

        @Override
        public void prepareSuccessView(CreateBoardOutputData out) {
            this.successOutput = out;
        }

        @Override
        public void prepareFailView(String error) {
            this.failError = error;
        }
    }
}
