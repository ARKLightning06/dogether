package use_case.rename_list;

/**
 * Input boundary for the Rename List use case.
 */
public interface RenameListInputBoundary {
    /**
     * Renames a list for every task in it.
     *
     * @param inputData the request
     */
    void execute(RenameListInputData inputData);
}
