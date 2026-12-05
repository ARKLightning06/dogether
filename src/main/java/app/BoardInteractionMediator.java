package app;

import java.util.function.Consumer;
import javax.swing.SwingUtilities;

/** Coordinates board UI actions and refreshes after successful mutations. */
public final class BoardInteractionMediator {
    private final Consumer<String> openEditor;
    private final Consumer<String> completeTask;
    private final Runnable closeEditor;
    private final Runnable reloadBoard;
    private final Runnable refreshPanels;

    /**
     * Creates the mediator with the application's wired operations.
     *
     * @param openEditor opens an editor, with null indicating creation
     * @param completeTask executes the completion controller
     * @param closeEditor closes the editor dialog
     * @param reloadBoard reloads the board display data
     * @param refreshPanels refreshes progress and filter results
     */
    public BoardInteractionMediator(Consumer<String> openEditor, Consumer<String> completeTask,
                                    Runnable closeEditor, Runnable reloadBoard, Runnable refreshPanels) {
        this.openEditor = openEditor;
        this.completeTask = completeTask;
        this.closeEditor = closeEditor;
        this.reloadBoard = reloadBoard;
        this.refreshPanels = refreshPanels;
    }

    /** Opens the editor for a new task. */
    public void addTaskRequested() {
        openEditor.accept(null);
    }

    /** Opens an existing task for editing.
     * @param taskId the selected task identifier
     */
    public void editTaskRequested(String taskId) {
        openEditor.accept(taskId);
    }

    /** Requests completion of an assignment.
     * @param taskId the selected task identifier
     */
    public void completeTaskRequested(String taskId) {
        completeTask.accept(taskId);
    }

    /** Closes the editor and refreshes after a successful add or edit. */
    public void editorSaved() {
        closeEditor.run();
        mutationSucceeded();
    }

    /** Refreshes the board only after a successful mutation or initial load. */
    public void mutationSucceeded() {
        if (SwingUtilities.isEventDispatchThread()) {
            reloadBoard.run();
            refreshPanels.run();
        } else {
            SwingUtilities.invokeLater(this::mutationSucceeded);
        }
    }
}
