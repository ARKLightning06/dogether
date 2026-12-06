package use_case.move_task_to_list;

/**
 * Input boundary for the Move Task To List use case.
 */
public interface MoveTaskToListInputBoundary {
    /**
     * Moves a task into a list.
     *
     * @param inputData the request
     */
    void execute(MoveTaskToListInputData inputData);
}
