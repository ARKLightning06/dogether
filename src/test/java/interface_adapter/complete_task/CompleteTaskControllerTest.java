package interface_adapter.complete_task;

import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import use_case.complete_task.CompleteTaskInputData;
import static org.junit.jupiter.api.Assertions.assertEquals;

/** Verifies adaptation of controller arguments. */
class CompleteTaskControllerTest {
    @Test
    void forwardsAllIdentifiers() {
        AtomicReference<CompleteTaskInputData> received = new AtomicReference<>();
        new CompleteTaskController(received::set).execute("alice", "b", "t");
        assertEquals("alice", received.get().getUsername());
        assertEquals("b", received.get().getBoardId());
        assertEquals("t", received.get().getTaskId());
    }
}
