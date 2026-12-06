package view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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
    void eachStatusHasItsOwnDrawnMarker() {
        assertEquals(StatusIcon.Shape.RING, TaskListsPanel.marker(TaskStatus.TO_DO, false).getShape());
        assertEquals(StatusIcon.Shape.HALF, TaskListsPanel.marker(TaskStatus.IN_PROGRESS, false).getShape());
        assertEquals(StatusIcon.Shape.FILLED_TICK, TaskListsPanel.marker(TaskStatus.DONE, false).getShape());
    }

    @Test
    void doingYourPartShowsALighterTick() {
        final StatusIcon mine = TaskListsPanel.marker(TaskStatus.TO_DO, true);
        final StatusIcon done = TaskListsPanel.marker(TaskStatus.DONE, false);

        assertEquals(StatusIcon.Shape.FILLED_TICK, mine.getShape());
        assertFalse(mine.getColour().equals(done.getColour()));
    }

    @Test
    void markersPaintWithoutAFont() {
        final java.awt.image.BufferedImage image =
                new java.awt.image.BufferedImage(20, 20, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        final java.awt.Graphics2D g = image.createGraphics();
        TaskListsPanel.marker(TaskStatus.DONE, false).paintIcon(null, g, 0, 0);
        g.dispose();

        assertTrue((image.getRGB(2, 8) >>> 24) > 0);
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

    @Test
    void doingYourPartOfASharedTaskShowsItOnTheRow() {
        viewModel.setTaskIds(List.of("t1"));
        viewModel.setTaskNames(List.of("Finish README"));
        viewModel.setTaskStatuses(List.of(TaskStatus.TO_DO));
        viewModel.setTaskAssignees(List.of(List.of("mavi", "andrew")));
        panel.setTaskCompleteListener(id -> { });
        panel.setPersonalCompletion("mavi", java.util.Set.of("t1"));
        viewModel.firePropertyChanged();

        assertTrue(hasLabel(panel.getCards(), "To do" + TaskListsPanel.MY_PART_DONE_SUFFIX));
    }

    @Test
    void aTaskYouHaventDoneShowsJustItsStatus() {
        viewModel.setTaskIds(List.of("t1"));
        viewModel.setTaskNames(List.of("Finish README"));
        viewModel.setTaskStatuses(List.of(TaskStatus.TO_DO));
        viewModel.setTaskAssignees(List.of(List.of("mavi", "andrew")));
        panel.setTaskCompleteListener(id -> { });
        panel.setPersonalCompletion("mavi", java.util.Set.of());
        viewModel.firePropertyChanged();

        assertTrue(hasLabel(panel.getCards(), "To do"));
    }

    @Test
    void clickingCompletedAgainMarksItNotDone() {
        final String[] undone = new String[1];
        viewModel.setTaskIds(List.of("t1"));
        viewModel.setTaskNames(List.of("Finish README"));
        viewModel.setTaskStatuses(List.of(TaskStatus.DONE));
        viewModel.setTaskAssignees(List.of(List.of("mavi")));
        viewModel.setStars(1);
        panel.setTaskCompleteListener(id -> { });
        panel.setTaskUndoListener(id -> undone[0] = id);
        panel.setPersonalCompletion("mavi", java.util.Set.of("t1"));
        viewModel.firePropertyChanged();

        final javax.swing.JButton completed = findButton(panel.getCards(), TaskListsPanel.COMPLETED_TEXT);
        assertTrue(completed.isEnabled());
        assertTrue(completed.getIcon() instanceof StatusIcon);
        completed.doClick();

        assertEquals("t1", undone[0]);
    }

    @Test
    void aFinishedTaskWhoseStarWasSpentCantBeReopened() {
        viewModel.setTaskIds(List.of("t1"));
        viewModel.setTaskNames(List.of("Finish README"));
        viewModel.setTaskStatuses(List.of(TaskStatus.DONE));
        viewModel.setTaskAssignees(List.of(List.of("mavi")));
        viewModel.setStars(0);
        panel.setTaskCompleteListener(id -> { });
        panel.setTaskUndoListener(id -> { });
        panel.setPersonalCompletion("mavi", java.util.Set.of("t1"));
        viewModel.firePropertyChanged();

        final javax.swing.JButton completed = findButton(panel.getCards(), TaskListsPanel.COMPLETED_TEXT);
        assertFalse(completed.isEnabled());
        assertEquals(TaskListsPanel.STAR_SPENT_TEXT, completed.getToolTipText());
    }

    @Test
    void yourPartOfATaskInProgressCanBeTakenBackWithNoStarsLeft() {
        viewModel.setTaskIds(List.of("t1"));
        viewModel.setTaskNames(List.of("Finish README"));
        viewModel.setTaskStatuses(List.of(TaskStatus.IN_PROGRESS));
        viewModel.setTaskAssignees(List.of(List.of("mavi", "andrew")));
        viewModel.setStars(0);
        panel.setTaskCompleteListener(id -> { });
        panel.setTaskUndoListener(id -> { });
        panel.setPersonalCompletion("mavi", java.util.Set.of("t1"));
        viewModel.firePropertyChanged();

        assertTrue(findButton(panel.getCards(), TaskListsPanel.COMPLETED_TEXT).isEnabled());
    }

    @Test
    void drawingBeforeTheUserIsKnownDoesNotCrash() {
        viewModel.setMembers(java.util.Map.of("mavi", entity.Permission.EDIT));
        viewModel.setTaskIds(List.of("t1"));
        viewModel.setTaskNames(List.of("Finish README"));
        viewModel.setTaskStatuses(List.of(TaskStatus.TO_DO));
        viewModel.setTaskAssignees(List.of(List.of("mavi")));
        panel.setTaskCompleteListener(id -> { });

        viewModel.firePropertyChanged();

        assertEquals(1, panel.getCards().getComponentCount());
    }

    @Test
    void clickingASharedListTitleLetsYouTypeANewName() {
        final String[] renamed = new String[2];
        showTwoLists();
        panel.setListRenameListener((oldName, newName) -> {
            renamed[0] = oldName;
            renamed[1] = newName;
        });

        final ListTitle title = findTitle(panel.getCards(), "Kitchen");
        title.startEditing();
        assertTrue(title.isEditing());
        title.getField().setText("Dishes");
        title.getField().postActionEvent();

        assertEquals("Kitchen", renamed[0]);
        assertEquals("Dishes", renamed[1]);
        assertFalse(title.isEditing());
    }

    @Test
    void cancellingOrKeepingTheNameChangesNothing() {
        final boolean[] called = {false};
        showTwoLists();
        panel.setListRenameListener((oldName, newName) -> called[0] = true);
        final ListTitle title = findTitle(panel.getCards(), "Kitchen");

        title.startEditing();
        title.getField().setText("Dishes");
        title.finishEditing(false);
        title.startEditing();
        title.getField().postActionEvent();

        assertFalse(called[0]);
    }

    @Test
    void personalListTitlesCantBeRenamed() {
        showTwoLists();
        panel.setListRenameListener((oldName, newName) -> { });
        final ListTitle title = findTitle(panel.getCards(), "mavi's list");

        title.startEditing();

        assertFalse(title.isEditing());
    }

    @Test
    void theMoveMenuOffersOnlySharedListsAndPassesTheChoiceOn() {
        final String[] moved = new String[2];
        showTwoLists();
        panel.setTaskMoveListener((id, listName) -> {
            moved[0] = id;
            moved[1] = listName;
        });

        findButton(panel.getCards(), TaskListsPanel.MOVE_TEXT).doClick();
        final MoveMenu menu = panel.getLastMoveMenu();

        assertFalse(menu.getOption("Kitchen").isEnabled());
        assertEquals(null, menu.getOption("mavi's list"));
        menu.getNewListField().setText("Trash");
        menu.getNewListField().postActionEvent();
        assertEquals("t1", moved[0]);
        assertEquals("Trash", moved[1]);
    }

    @Test
    void aTaskWithOnePersonCantMove() {
        showTwoLists();
        panel.setTaskMoveListener((id, listName) -> { });

        final javax.swing.JButton soloMove = findButtons(panel.getCards(), TaskListsPanel.MOVE_TEXT).get(1);

        assertFalse(soloMove.isEnabled());
    }

    @Test
    void aTaskWithNobodyCantMoveAndUnassignedCantBeRenamed() {
        viewModel.setMembers(java.util.Map.of("mavi", entity.Permission.EDIT));
        viewModel.setTaskIds(List.of("t1"));
        viewModel.setTaskNames(List.of("Wash dishes"));
        viewModel.setTaskListNames(List.of("Unassigned"));
        viewModel.setTaskAssignees(List.of(List.of()));
        panel.setTaskCompleteListener(id -> { });
        panel.setTaskMoveListener((id, listName) -> { });
        panel.setListRenameListener((oldName, newName) -> { });
        panel.setPersonalCompletion("mavi", java.util.Set.of());
        viewModel.firePropertyChanged();

        assertFalse(findButton(panel.getCards(), TaskListsPanel.MOVE_TEXT).isEnabled());
        final ListTitle title = findTitle(panel.getCards(), "Unassigned");
        title.startEditing();
        assertFalse(title.isEditing());
    }

    @Test
    void theMoveMenuTicksTheCurrentListWithADrawnIcon() {
        showTwoLists();
        panel.setTaskMoveListener((id, listName) -> { });

        findButton(panel.getCards(), TaskListsPanel.MOVE_TEXT).doClick();

        assertEquals("Kitchen", panel.getLastMoveMenu().getOption("Kitchen").getText());
        assertTrue(panel.getLastMoveMenu().getOption("Kitchen").getIcon() instanceof StatusIcon);
    }

    @Test
    void viewOnlyMembersCantMoveTasks() {
        showTwoLists();
        viewModel.setMembers(java.util.Map.of("mavi", entity.Permission.VIEW));
        panel.setTaskMoveListener((id, listName) -> { });
        viewModel.firePropertyChanged();

        assertFalse(findButton(panel.getCards(), TaskListsPanel.MOVE_TEXT).isEnabled());
    }

    /** A shared Kitchen list with one task, and mavi's own list with one task. */
    private void showTwoLists() {
        viewModel.setMembers(java.util.Map.of("mavi", entity.Permission.EDIT));
        viewModel.setTaskIds(List.of("t1", "t2"));
        viewModel.setTaskNames(List.of("Wash dishes", "Essay"));
        viewModel.setTaskListNames(List.of("Kitchen", "mavi's list"));
        viewModel.setTaskAssignees(List.of(List.of("mavi", "andrew"), List.of("mavi")));
        panel.setTaskCompleteListener(id -> { });
        panel.setPersonalCompletion("mavi", java.util.Set.of());
        viewModel.firePropertyChanged();
    }

    @Test
    void everyButtonIsWideEnoughForItsText() {
        viewModel.setTaskIds(List.of("t1"));
        viewModel.setTaskNames(List.of("Finish README"));
        viewModel.setTaskStatuses(List.of(TaskStatus.DONE));
        viewModel.setTaskAssignees(List.of(List.of("mavi", "andrew")));
        panel.setTaskCompleteListener(id -> { });
        panel.setTaskUndoListener(id -> { });
        panel.setTaskMoveListener((id, listName) -> { });
        panel.setPersonalCompletion("mavi", java.util.Set.of("t1"));
        viewModel.firePropertyChanged();
        panel.getCards().setSize(800, 600);
        layOut(panel.getCards());

        for (String text : List.of("Edit", TaskListsPanel.MOVE_TEXT, TaskListsPanel.COMPLETED_TEXT)) {
            final javax.swing.JButton button = findButton(panel.getCards(), text);
            final java.awt.Insets insets = button.getInsets();
            int needed = button.getFontMetrics(button.getFont()).stringWidth(text) + insets.left + insets.right;
            if (button.getIcon() != null) {
                needed += button.getIcon().getIconWidth() + button.getIconTextGap();
            }
            assertTrue(button.getWidth() >= needed, text + " is cut off");
        }
    }

    private static void layOut(java.awt.Container root) {
        root.doLayout();
        for (java.awt.Component child : root.getComponents()) {
            if (child instanceof java.awt.Container) {
                layOut((java.awt.Container) child);
            }
        }
    }

    private static ListTitle findTitle(java.awt.Container root, String listName) {
        for (java.awt.Component child : root.getComponents()) {
            if (child instanceof ListTitle && listName.equals(child.getName())) {
                return (ListTitle) child;
            }
            if (child instanceof java.awt.Container) {
                final ListTitle found = findTitle((java.awt.Container) child, listName);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static List<javax.swing.JButton> findButtons(java.awt.Container root, String text) {
        final List<javax.swing.JButton> found = new java.util.ArrayList<>();
        for (java.awt.Component child : root.getComponents()) {
            if (child instanceof javax.swing.JButton && text.equals(((javax.swing.JButton) child).getText())) {
                found.add((javax.swing.JButton) child);
            }
            if (child instanceof java.awt.Container) {
                found.addAll(findButtons((java.awt.Container) child, text));
            }
        }
        return found;
    }

    @Test
    void withoutAnUndoActionCompletedCantBeClicked() {
        viewModel.setTaskIds(List.of("t1"));
        viewModel.setTaskNames(List.of("Finish README"));
        viewModel.setTaskStatuses(List.of(TaskStatus.DONE));
        viewModel.setTaskAssignees(List.of(List.of("mavi")));
        panel.setTaskCompleteListener(id -> { });
        panel.setPersonalCompletion("mavi", java.util.Set.of("t1"));
        viewModel.firePropertyChanged();

        assertFalse(findButton(panel.getCards(), TaskListsPanel.COMPLETED_TEXT).isEnabled());
    }

    private static javax.swing.JButton findButton(java.awt.Container root, String text) {
        for (java.awt.Component child : root.getComponents()) {
            if (child instanceof javax.swing.JButton && text.equals(((javax.swing.JButton) child).getText())) {
                return (javax.swing.JButton) child;
            }
            if (child instanceof java.awt.Container) {
                final javax.swing.JButton found = findButton((java.awt.Container) child, text);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static boolean hasLabel(java.awt.Container root, String text) {
        for (java.awt.Component child : root.getComponents()) {
            if (child instanceof JLabel && text.equals(((JLabel) child).getText())) {
                return true;
            }
            if (child instanceof java.awt.Container && hasLabel((java.awt.Container) child, text)) {
                return true;
            }
        }
        return false;
    }
}
