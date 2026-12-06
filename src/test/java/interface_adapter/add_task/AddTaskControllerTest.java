package interface_adapter.add_task;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.add_task.AddTaskInputData;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/** Unit tests for the Add Task controller. */
class AddTaskControllerTest {
    private AddTaskController controller;
    private AddTaskInputData received;

    @BeforeEach
    void setUp() {
        controller = new AddTaskController(input -> received = input);
    }

    @Test
    void forwardsAllInputFields() {
        LocalDate deadline = LocalDate.of(2026, 12, 5);
        controller.execute("alice", "board1", "Task", "Description", deadline,
                "#D4537E", List.of("bob"));
        assertNotNull(received);
        assertEquals("alice", received.getUsername());
        assertEquals("board1", received.getBoardId());
        assertEquals("Task", received.getName());
        assertEquals("Description", received.getDescription());
        assertEquals(deadline, received.getDeadline());
        assertEquals("#D4537E", received.getColour());
        assertEquals(List.of("bob"), received.getAssignees());
    }
}
