package use_case.undo_complete_task;

/**
 * Input boundary for the Undo Complete Task use case.
 */
public interface UndoCompleteTaskInputBoundary {
    /**
     * Takes back the member's completion of a task.
     *
     * @param inputData who is undoing, and which board and task
     */
    void execute(UndoCompleteTaskInputData inputData);
}
