package view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import interface_adapter.add_task.AddTaskController;
import interface_adapter.edit_task.EditTaskController;
import interface_adapter.edit_task.EditTaskState;
import interface_adapter.edit_task.EditTaskViewModel;
import java.awt.Component;
import java.awt.Container;
import java.lang.reflect.InvocationTargetException;
import java.util.List;
import javax.swing.AbstractButton;
import javax.swing.JButton;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.add_task.AddTaskInputData;

/**
 * Tests the List row in the task editor.
 */
class EditTaskViewListTest {
    private EditTaskViewModel model;
    private EditTaskView view;
    private AddTaskInputData added;

    @BeforeEach
    void setUp() {
        model = new EditTaskViewModel();
        view = new EditTaskView(model, new AddTaskController(in -> added = in),
                new EditTaskController(in -> { }));
        view.setEditorContext("mavi", "b", List.of("mavi", "andrew"));
        view.setSharedLists(List.of("Kitchen", "Shared"));
    }

    private void openNewTask(List<String> assignees) {
        final EditTaskState state = new EditTaskState();
        state.setName("Wash dishes");
        state.setAssignees(assignees);
        model.setState(state);
        model.firePropertyChanged();
        // The editor updates its fields on the Swing thread, so wait for that.
        try {
            SwingUtilities.invokeAndWait(() -> { });
        } catch (InterruptedException | InvocationTargetException exception) {
            throw new IllegalStateException(exception);
        }
    }

    @Test
    void aSharedTaskCanPickAListFromTheChips() {
        openNewTask(List.of("mavi", "andrew"));

        assertTrue(view.getListField().isEnabled());
        findButton(view.getListChips(), "Kitchen").doClick();

        assertEquals("Kitchen", view.getListField().getText());
    }

    @Test
    void savingSendsTheChosenList() {
        openNewTask(List.of("mavi", "andrew"));
        view.getListField().setText("Trash");

        findButton(view, "Create Task").doClick();

        assertEquals("Trash", added.getListName());
    }

    @Test
    void aTaskWithOnePersonCantPickASharedList() {
        openNewTask(List.of("mavi"));

        assertFalse(view.getListField().isEnabled());
        assertEquals(0, view.getListChips().getComponentCount());
        assertEquals("Tasks with one person go in mavi's list.", view.getListHint().getText());
    }

    @Test
    void savingATaskWithOnePersonSendsNoList() {
        openNewTask(List.of("mavi"));

        findButton(view, "Create Task").doClick();

        assertEquals(null, added.getListName());
    }

    @Test
    void aTaskWithNobodyCantPickAList() {
        openNewTask(List.of());

        assertFalse(view.getListField().isEnabled());
        assertEquals(0, view.getListChips().getComponentCount());
        assertTrue(view.getListHint().getText().startsWith("Tasks with nobody assigned go in Unassigned."));
    }

    private static JButton findButton(Container root, String text) {
        for (Component child : root.getComponents()) {
            if (child instanceof JButton && text.equals(((AbstractButton) child).getText())) {
                return (JButton) child;
            }
            if (child instanceof Container) {
                final JButton found = findButton((Container) child, text);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }
}
