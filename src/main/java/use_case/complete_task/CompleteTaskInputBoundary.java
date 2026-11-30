package use_case.complete_task;

/**
 * Input boundary for the Complete Task use case.
 */
public interface CompleteTaskInputBoundary {
    /**
     * Records completion for the requesting member and reports the result.
     *
     * @param inputData the completion request
     */
    void execute(CompleteTaskInputData inputData);
}
