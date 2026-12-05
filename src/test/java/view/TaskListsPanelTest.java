package view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entity.TaskStatus;
import interface_adapter.board.BoardState;
import interface_adapter.board.BoardViewModel;
import java.time.LocalDate;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.awt.Color;
import java.awt.event.MouseEvent;
import javax.swing.JPanel;
import javax.swing.JLabel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests that TaskListsPanel groups the board's tasks into lists and redraws
 * when BoardViewModel fires.
 */
class TaskListsPanelTest {
    private BoardViewModel viewModel;
    private TaskListsPanel panel;

    @BeforeEach
    void setUp() {
        viewModel = new BoardViewModel();
        panel = new TaskListsPanel(viewModel);
    }

    @Test
    void groupsTasksByListInTheOrderListsFirstAppear() {
        final BoardState state = new BoardState();
        state.setTaskIds(List.of("t1", "t2", "t3"));
        state.setTaskNames(List.of("Buy milk", "Walk dog", "Clean fridge"));
        state.setTaskListNames(List.of("Shared", "mavi's list", "Shared"));

        final Map<String, List<Integer>> lists = TaskListsPanel.groupByList(state);

        assertEquals(List.of("Shared", "mavi's list"), List.copyOf(lists.keySet()));
        assertEquals(List.of(0, 2), lists.get("Shared"));
        assertEquals(List.of(1), lists.get("mavi's list"));
    }

    @Test
    void taskWithNoListGoesInTheDefaultList() {
        final BoardState state = new BoardState();
        state.setTaskIds(List.of("t1", "t2"));
        state.setTaskNames(List.of("Buy milk", "New task"));
        state.setTaskListNames(List.of("mavi's list"));

        final Map<String, List<Integer>> lists = TaskListsPanel.groupByList(state);

        assertEquals(List.of(1), lists.get(TaskListsPanel.DEFAULT_LIST));
    }

    @Test
    void drawsOneCardPerListWhenTheViewModelFires() {
        viewModel.setTaskIds(List.of("t1", "t2", "t3"));
        viewModel.setTaskNames(List.of("Buy milk", "Walk dog", "Clean fridge"));
        viewModel.setTaskListNames(List.of("Shared", "mavi's list", "andrew's list"));
        viewModel.firePropertyChanged();

        assertEquals(3, panel.getCards().getComponentCount());
    }

    @Test
    void showsAMessageWhenTheBoardHasNoTasks() {
        viewModel.firePropertyChanged();

        assertEquals(1, panel.getCards().getComponentCount());
        assertTrue(panel.getCards().getComponent(0) instanceof JLabel);
    }

    @Test
    void eachStatusHasItsOwnMarker() {
        assertEquals("○", TaskListsPanel.marker(TaskStatus.TO_DO));
        assertEquals("◐", TaskListsPanel.marker(TaskStatus.IN_PROGRESS));
        assertEquals("✓", TaskListsPanel.marker(TaskStatus.DONE));
    }

    @Test
    void detailsShowTheDeadlineAndAssignees() {
        assertEquals("Dec 3  ·  mavi, andrew",
                TaskListsPanel.details(LocalDate.of(2026, 12, 3), List.of("mavi", "andrew")));
        assertEquals("mavi", TaskListsPanel.details(null, List.of("mavi")));
        assertEquals("", TaskListsPanel.details(null, Collections.emptyList()));
    }

    @Test
    void clickingATaskPassesOnItsId() {
        final List<String> clicked = new java.util.ArrayList<>();
        panel.setTaskClickListener(clicked::add);
        viewModel.setTaskIds(List.of("t1", "t2"));
        viewModel.setTaskNames(List.of("Buy milk", "Walk dog"));
        viewModel.setTaskListNames(List.of("Shared", "Shared"));
        viewModel.firePropertyChanged();

        final JPanel card = (JPanel) panel.getCards().getComponent(0);
        final JPanel secondRow = (JPanel) card.getComponent(2);
        secondRow.dispatchEvent(new MouseEvent(secondRow, MouseEvent.MOUSE_CLICKED,
                0, 0, 1, 1, 1, false));

        assertEquals(List.of("t2"), clicked);
    }

    @Test
    void filteringHidesTasksThatDontMatchAndEmptyLists() {
        viewModel.setTaskIds(List.of("t1", "t2", "t3"));
        viewModel.setTaskNames(List.of("Buy milk", "Walk dog", "Clean fridge"));
        viewModel.setTaskListNames(List.of("Shared", "mavi's list", "Shared"));
        viewModel.setVisibleTaskIds(List.of("t1", "t3"));
        viewModel.setFiltered(true);

        final Map<String, List<Integer>> lists = TaskListsPanel.groupByList(viewModel.getState());

        assertEquals(List.of("Shared"), List.copyOf(lists.keySet()));
        assertEquals(List.of(0, 2), lists.get("Shared"));
    }

    @Test
    void showsEveryTaskUntilAFilterHasRun() {
        viewModel.setTaskIds(List.of("t1", "t2"));
        viewModel.setTaskListNames(List.of("Shared", "mavi's list"));

        assertEquals(2, TaskListsPanel.groupByList(viewModel.getState()).size());
    }

    @Test
    void showsAMessageWhenNoTasksMatchTheFilter() {
        viewModel.setTaskIds(List.of("t1"));
        viewModel.setTaskNames(List.of("Buy milk"));
        viewModel.setVisibleTaskIds(Collections.emptyList());
        viewModel.setFiltered(true);
        viewModel.firePropertyChanged();

        final JLabel message = (JLabel) panel.getCards().getComponent(0);
        assertEquals(TaskListsPanel.NO_MATCHES_TEXT, message.getText());
    }

    @Test
    void aListKeepsItsColourWhenTheOrderChanges() {
        viewModel.setTaskIds(List.of("t1", "t2"));
        viewModel.setTaskNames(List.of("Buy milk", "Walk dog"));
        viewModel.setTaskListNames(List.of("Shared", "mavi's list"));
        viewModel.firePropertyChanged();
        final Color before = panel.getCards().getComponent(1).getBackground();

        viewModel.setTaskListNames(List.of("mavi's list", "Shared"));
        viewModel.firePropertyChanged();

        assertEquals(before, panel.getCards().getComponent(0).getBackground());
    }

    @Test
    void differentListsGetDifferentColours() {
        viewModel.setTaskIds(List.of("t1", "t2", "t3", "t4"));
        viewModel.setTaskListNames(List.of("Shared", "andrew's list", "mavi's list", "marina's list"));

        final Map<String, Color> colours = TaskListsPanel.coloursByList(viewModel.getState());

        assertEquals(4, new HashSet<>(colours.values()).size());
    }

    @Test
    void filteringDoesNotChangeAListsColour() {
        viewModel.setTaskIds(List.of("t1", "t2"));
        viewModel.setTaskListNames(List.of("andrew's list", "mavi's list"));
        final Color before = TaskListsPanel.coloursByList(viewModel.getState()).get("mavi's list");

        viewModel.setVisibleTaskIds(List.of("t2"));
        viewModel.setFiltered(true);

        assertEquals(before, TaskListsPanel.coloursByList(viewModel.getState()).get("mavi's list"));
    }

    @Test
    void columnLayoutPutsTheNextCardUnderTheShortestColumn() {
        final JPanel parent = new JPanel(new TaskListsPanel.CardColumnLayout(10));
        final JPanel tall = sized(100, 300);
        final JPanel shortCard = sized(100, 50);
        final JPanel third = sized(100, 50);
        parent.add(tall);
        parent.add(shortCard);
        parent.add(third);
        parent.setSize(2 * 270 + 3 * 10, 1000);

        parent.doLayout();

        assertEquals(tall.getY(), shortCard.getY());
        assertEquals(shortCard.getX(), third.getX());
        assertTrue(third.getY() > shortCard.getY());
    }

    private static JPanel sized(int width, int height) {
        final JPanel card = new JPanel();
        card.setPreferredSize(new java.awt.Dimension(width, height));
        return card;
    }
}
