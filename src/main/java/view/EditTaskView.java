package view;

import entity.TaskStatus;
import interface_adapter.add_task.AddTaskController;
import interface_adapter.edit_task.EditTaskController;
import interface_adapter.edit_task.EditTaskState;
import interface_adapter.edit_task.EditTaskViewModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.HierarchyEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.TreeSet;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.text.JTextComponent;

/**
 * The shared Swing view for adding and editing tasks.
 *
 * <p>The view displays the task editor state and delegates task
 * creation and editing to their respective controllers.
 */
public class EditTaskView extends JPanel implements PropertyChangeListener {
    private static final int CARD_ARC = 18;
    private static final int SCROLLBAR_WIDTH = 8;
    private static final int SCROLL_INCREMENT = 18;
    private static final int INNER_SCROLL_INCREMENT = 12;
    private static final int DESCRIPTION_ROWS = 4;
    private static final int DESCRIPTION_COLS = 20;
    private static final int DESCRIPTION_HEIGHT = 108;
    private static final int ASSIGNEE_LIST_HEIGHT = 132;
    private static final int FIELD_MIN_WIDTH = 200;
    private static final int CALENDAR_WIDTH = 294;
    private static final int CALENDAR_HEIGHT = 238;
    private static final int CALENDAR_GRID_SIZE = 7;
    private static final int CALENDAR_CELL_COUNT = 42;
    private static final int NEXT_WEEK_DAYS = 7;
    private static final String DEFAULT_TASK_COLOUR = "#D4537E";
    private static final DateTimeFormatter DEADLINE_FORMAT =
            DateTimeFormatter.ofPattern("MMM d, uuuu", Locale.ENGLISH);

    private final EditTaskViewModel editTaskViewModel;
    private final AddTaskController addTaskController;
    private final EditTaskController editTaskController;

    private final JTextField nameField = new JTextField();
    private final JTextArea descriptionArea = new JTextArea(DESCRIPTION_ROWS, DESCRIPTION_COLS);
    private LocalDate selectedDeadline;
    private final JButton deadlineButton = createSecondaryButton("Choose date");
    private final JButton clearDeadlineButton = createSecondaryButton("Clear");
    private final JLabel deadlineSummary = new JLabel("No deadline");
    private final JPopupMenu calendarPopup = new JPopupMenu();
    private YearMonth calendarMonth;

    private final JPanel assigneeList = new JPanel();
    private final JLabel assigneeSummary = new JLabel();
    private final Map<String, JCheckBox> assigneeOptions = new LinkedHashMap<>();
    private boolean boardMembersLoaded;
    private final JPanel statusSelector = new JPanel(new GridLayout(1, 3, 6, 0));
    private final Map<TaskStatus, JButton> statusButtons = new LinkedHashMap<>();
    private TaskStatus selectedStatus = TaskStatus.TO_DO;

    private final JLabel titleLabel = new JLabel();
    private final JLabel errorLabel = new JLabel();
    private final JLabel statusLabel = new JLabel("Status");
    private final JLabel subtitleLabel = new JLabel();
    private final JButton saveButton = createPrimaryButton("Save Task");

    private final JTextField memberSearch = new JTextField();
    private final JPanel memberChips = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 3));
    private final JLabel changesLabel = new JLabel();
    private final JLabel nameError = new JLabel();
    private final JLabel descriptionCount = new JLabel();
    private final JScrollPane formScroll = new JScrollPane();
    private final JButton discardButton = createSecondaryButton("Discard");
    /** Where the user types or picks the shared list the task goes in. */
    private final JTextField listField = new JTextField();
    private final JPanel listChips = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 3));
    private final JLabel listHint = new JLabel();
    private List<String> sharedLists = Collections.emptyList();
    private EditTaskState original;
    private boolean loadingFields;
    private boolean saving;
    private EditTaskState lastSubmittedState;
    private String username;
    private String boardId;

    /**
     * Constructs the shared task editor view.
     *
     * @param editTaskViewModel the view model for the editor
     * @param addTaskController the controller for creating tasks
     * @param editTaskController the controller for editing tasks
     */
    public EditTaskView(EditTaskViewModel editTaskViewModel,
                        AddTaskController addTaskController,
                        EditTaskController editTaskController) {
        this.editTaskViewModel = editTaskViewModel;
        this.addTaskController = addTaskController;
        this.editTaskController = editTaskController;

        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 20, 24));

        initializeComponents();

        editTaskViewModel.addPropertyChangeListener(this);
        updateFields();
        addHierarchyListener(event -> {
            if ((event.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0
                    && isShowing()) {
                scrollToTop();
            }
        });
    }

    private void scrollToTop() {
        SwingUtilities.invokeLater(() -> {
            formScroll.getViewport().setViewPosition(new Point(0, 0));
            formScroll.getVerticalScrollBar().setValue(0);
        });
    }

    /**
     * Initializes and arranges the Swing components.
     */
    private void initializeComponents() {
        final JPanel header = buildHeader();
        final JScrollPane descriptionScroll = buildDescriptionScroll();
        initializeStatusButtons();
        buildFormScroll(descriptionScroll);
        final JPanel bottomPanel = buildBottomPanel();

        add(header, BorderLayout.NORTH);
        add(formScroll, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        registerShortcuts();
    }

    private JPanel buildHeader() {
        titleLabel.setFont(Theme.getTitleFont(24f));
        titleLabel.setForeground(Theme.TEXT);
        subtitleLabel.setFont(Theme.getBodyFont(Font.PLAIN, 12f));
        subtitleLabel.setForeground(Theme.MUTED);

        final JPanel header = new JPanel(new BorderLayout(0, 4));
        header.setOpaque(false);
        header.add(titleLabel, BorderLayout.NORTH);
        header.add(subtitleLabel, BorderLayout.SOUTH);
        return header;
    }

    private JScrollPane buildDescriptionScroll() {
        styleInput(nameField);
        styleInput(descriptionArea);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

        final JScrollPane descriptionScroll = new JScrollPane(descriptionArea);
        styleScrollPane(descriptionScroll, Theme.WHITEBOARD);
        descriptionScroll.setPreferredSize(new Dimension(FIELD_MIN_WIDTH, DESCRIPTION_HEIGHT));
        forwardScrollToParent(descriptionScroll);
        return descriptionScroll;
    }

    private void initializeStatusButtons() {
        statusSelector.setBackground(Theme.BACKGROUND);
        statusSelector.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.FRAME, 1, true),
                BorderFactory.createEmptyBorder(3, 3, 3, 3)));
        for (TaskStatus status : TaskStatus.values()) {
            final JButton button = new JButton(statusText(status));
            button.setFont(Theme.getBodyFont(Font.BOLD, 12f));
            button.setFocusPainted(false);
            button.setBorderPainted(false);
            button.setOpaque(true);
            button.setBorder(BorderFactory.createEmptyBorder(7, 6, 7, 6));
            button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            button.addActionListener(event -> setSelectedStatus(status));
            statusButtons.put(status, button);
            statusSelector.add(button);
        }
        setSelectedStatus(TaskStatus.TO_DO);
    }

    private void buildFormScroll(JScrollPane descriptionScroll) {
        final JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);

        final JPanel details = createSection(
                "Task details", "Give your task a clear name and description.");
        nameError.setForeground(Theme.ERROR);
        addFormRow(details, 1, new JLabel("Task name *"), withHint(nameField, nameError));
        addFormRow(details, 2, new JLabel("Description"),
                withHint(descriptionScroll, descriptionCount));

        final JPanel planning = createSection(
                "Planning", "Set a due date, ownership and workflow status.");
        addFormRow(planning, 1, new JLabel("Deadline (optional)"), createDeadlinePicker());
        addFormRow(planning, 2, new JLabel("Assignees"), createAssigneePicker());
        addFormRow(planning, 3, new JLabel("List"), createListPicker());
        addFormRow(planning, 4, statusLabel, statusSelector);

        final GridBagConstraints section = new GridBagConstraints();
        section.gridx = 0;
        section.weightx = 1;
        section.fill = GridBagConstraints.HORIZONTAL;
        section.insets = new Insets(0, 0, 12, 0);
        for (JPanel card : new JPanel[] {details, planning}) {
            section.gridy = GridBagConstraints.RELATIVE;
            formPanel.add(card, section);
        }
        section.weighty = 1;
        section.fill = GridBagConstraints.BOTH;
        formPanel.add(Box.createGlue(), section);

        formScroll.setViewportView(formPanel);
        formScroll.setBorder(null);
        formScroll.setOpaque(false);
        formScroll.getViewport().setOpaque(false);
        formScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        formScroll.getVerticalScrollBar().setUnitIncrement(SCROLL_INCREMENT);
        formScroll.getVerticalScrollBar().setPreferredSize(new Dimension(SCROLLBAR_WIDTH, 0));
        formScroll.getVerticalScrollBar().setUI(new SlimScrollBarUI());
    }

    private JPanel buildBottomPanel() {
        errorLabel.setForeground(Theme.ERROR);
        errorLabel.setFont(Theme.getBodyFont(Font.PLAIN, 12f));
        changesLabel.setFont(Theme.getBodyFont(Font.PLAIN, 12f));

        final JPanel actions = new JPanel(new BorderLayout());
        actions.setOpaque(false);
        actions.add(changesLabel, BorderLayout.WEST);

        final JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(discardButton);
        buttons.add(saveButton);
        actions.add(buttons, BorderLayout.EAST);

        discardButton.addActionListener(event -> discardChanges());
        saveButton.addActionListener(event -> saveTask());
        watch(nameField, this::refreshEditor);
        watch(descriptionArea, this::refreshEditor);

        final JPanel bottomPanel = new JPanel(new BorderLayout(0, 8));
        bottomPanel.setOpaque(false);
        bottomPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.FRAME),
                BorderFactory.createEmptyBorder(12, 0, 0, 0)));
        bottomPanel.add(errorLabel, BorderLayout.NORTH);
        bottomPanel.add(actions, BorderLayout.SOUTH);
        return bottomPanel;
    }

    private void registerShortcuts() {
        final int shortcut = GraphicsEnvironment.isHeadless() ? InputEvent.CTRL_DOWN_MASK
                : Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx();
        getInputMap(WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(
                KeyStroke.getKeyStroke(KeyEvent.VK_S, shortcut), "save");
        getInputMap(WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "discard");
        getActionMap().put("save", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                if (saveButton.isEnabled()) {
                    saveTask();
                }
            }
        });
        getActionMap().put("discard", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                discardChanges();
            }
        });
    }

    private void watch(JTextComponent field, Runnable action) {
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent event) {
                action.run();
            }

            @Override
            public void removeUpdate(DocumentEvent event) {
                action.run();
            }

            @Override
            public void changedUpdate(DocumentEvent event) {
                action.run();
            }
        });
    }

    private JPanel withHint(JComponent field, JLabel hint) {
        final JPanel panel = new JPanel(new BorderLayout(0, 4));
        panel.setOpaque(false);
        hint.setFont(Theme.getBodyFont(Font.PLAIN, 12f));
        panel.add(field, BorderLayout.CENTER);
        panel.add(hint, BorderLayout.SOUTH);
        return panel;
    }

    private String statusText(TaskStatus status) {
        final String text;
        if (status == TaskStatus.DONE) {
            text = "Done";
        } else if (status == TaskStatus.IN_PROGRESS) {
            text = "In progress";
        } else {
            text = "To do";
        }
        return text;
    }

    private void setSelectedStatus(TaskStatus status) {
        selectedStatus = status == null ? TaskStatus.TO_DO : status;
        statusButtons.forEach((value, button) -> {
            final boolean active = value == selectedStatus;
            if (active) {
                button.setBackground(Theme.MINT);
                button.setForeground(Theme.TEXT);
            } else {
                button.setBackground(Theme.BACKGROUND);
                button.setForeground(Theme.MUTED);
            }
        });
        refreshEditor();
    }

    private void filterMembers() {
        final String query = memberSearch.getText().strip().toLowerCase(Locale.ROOT);
        assigneeList.removeAll();
        assigneeOptions.forEach((name, option) -> {
            if (!option.isSelected() && name.toLowerCase(Locale.ROOT).contains(query)) {
                final JPanel row = new JPanel(new BorderLayout(8, 0));
                row.setBackground(Theme.WHITEBOARD);
                row.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
                row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
                final JLabel label = new JLabel(name);
                label.setFont(Theme.getBodyFont(Font.BOLD, 13f));
                label.setForeground(Theme.TEXT);
                final JButton add = createSecondaryButton("+");
                add.setForeground(Theme.ACCENT);
                add.setFont(Theme.getBodyFont(Font.BOLD, 13f));
                add.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(Theme.FRAME, 1, true),
                        BorderFactory.createEmptyBorder(2, 9, 2, 9)));
                add.setToolTipText("Assign " + name);
                add.getAccessibleContext().setAccessibleName("Assign " + name);
                add.addActionListener(event -> option.setSelected(true));
                row.add(label, BorderLayout.CENTER);
                row.add(add, BorderLayout.EAST);
                assigneeList.add(row);
            }
        });
        if (assigneeList.getComponentCount() == 0) {
            final JLabel empty = new JLabel(!boardMembersLoaded ? "Board members not loaded."
                    : "No matching unassigned members.");
            empty.setFont(Theme.getBodyFont(Font.PLAIN, 12f));
            empty.setForeground(Theme.MUTED);
            empty.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
            assigneeList.add(empty);
        }
        assigneeList.revalidate();
        assigneeList.repaint();
    }

    private EditTaskState copyState(EditTaskState source) {
        final EditTaskState copy = new EditTaskState();
        copy.setTaskId(source.getTaskId());
        copy.setName(source.getName());
        copy.setDescription(source.getDescription());
        copy.setDeadline(source.getDeadline());
        copy.setColour(source.getColour());
        copy.setAssignees(source.getAssignees());
        copy.setStatus(source.getStatus());
        copy.setListName(source.getListName());
        return copy;
    }

    private boolean hasChanges() {
        if (original == null) {
            return false;
        }
        return !Objects.equals(nameField.getText(), original.getName())
                || !Objects.equals(descriptionArea.getText(), original.getDescription())
                || !Objects.equals(selectedDeadline, original.getDeadline())
                || (boardMembersLoaded
                && !new TreeSet<>(parseAssignees())
                .equals(new TreeSet<>(original.getAssignees())))
                || (isEditMode() && selectedStatus != original.getStatus())
                || !Objects.equals(chosenList(), blankToNull(original.getListName()));
    }

    private void discardChanges() {
        if (saving || !hasChanges()) {
            return;
        }
        if (confirmDiscard()) {
            editTaskViewModel.setState(copyState(original));
            editTaskViewModel.firePropertyChanged();
        }
    }

    private boolean confirmDiscard() {
        final Window owner = SwingUtilities.getWindowAncestor(this);
        final JDialog dialog = new JDialog(owner, "Discard changes",
                Dialog.ModalityType.APPLICATION_MODAL);
        final boolean[] confirmed = {false};

        final JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(Theme.WHITEBOARD);
        root.setBorder(BorderFactory.createEmptyBorder(16, 18, 14, 18));

        final JLabel message = new JLabel("Discard your unsaved changes?");
        message.setFont(Theme.getBodyFont(Font.PLAIN, 13f));
        message.setForeground(Theme.TEXT);

        final JButton cancelButton = createSecondaryButton("No");
        cancelButton.addActionListener(event -> dialog.dispose());

        final JButton discardConfirmButton = createSecondaryButton("Yes");
        discardConfirmButton.setBackground(Theme.PINK);
        discardConfirmButton.setFont(Theme.getBodyFont(Font.BOLD, 13f));
        discardConfirmButton.addActionListener(event -> {
            confirmed[0] = true;
            dialog.dispose();
        });

        final JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(cancelButton);
        buttons.add(discardConfirmButton);

        root.add(message, BorderLayout.CENTER);
        root.add(buttons, BorderLayout.SOUTH);

        dialog.getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "closeDiscard");
        dialog.getRootPane().getActionMap().put("closeDiscard", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                dialog.dispose();
            }
        });

        dialog.setContentPane(root);
        dialog.setResizable(false);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
        return confirmed[0];
    }

    private void refreshEditor() {
        if (loadingFields || original == null) {
            return;
        }
        final boolean validName = !nameField.getText().isBlank();
        final boolean dirty = hasChanges();
        nameError.setText(!validName && dirty ? "Enter a task name." : " ");
        descriptionCount.setForeground(Theme.MUTED);
        descriptionCount.setText(descriptionArea.getText().length() + " characters");
        changesLabel.setForeground(dirty ? Theme.ACCENT : Theme.MUTED);
        changesLabel.setText(saving ? "Saving..." : dirty ? "Unsaved changes" : "No unsaved changes");
        final boolean canSave = !saving && validName && boardMembersLoaded
                && username != null && !username.isBlank() && boardId != null && !boardId.isBlank()
                && (!isEditMode() || dirty);
        saveButton.setEnabled(canSave);
        saveButton.setBackground(canSave ? Theme.MINT : Theme.BACKGROUND);
        saveButton.setForeground(canSave ? Theme.TEXT : Theme.MUTED);
        discardButton.setEnabled(!saving && dirty);
    }

    private JPanel createSection(String heading, String description) {
        final JPanel panel = new RoundedCardPanel();
        panel.setLayout(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(18, 20, 8, 20));
        final JLabel title = new JLabel(heading);
        title.setFont(Theme.getTitleFont(18f));
        title.setForeground(Theme.TEXT);
        final JLabel subtitle = new JLabel(description);
        subtitle.setFont(Theme.getBodyFont(Font.PLAIN, 12f));
        subtitle.setForeground(Theme.MUTED);
        final JPanel header = new JPanel(new BorderLayout(0, 3));
        header.setOpaque(false);
        header.add(title, BorderLayout.NORTH);
        header.add(subtitle, BorderLayout.SOUTH);
        final GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = 0;
        constraints.weightx = 1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.insets = new Insets(0, 0, 14, 0);
        panel.add(header, constraints);
        return panel;
    }

    private static JButton createPrimaryButton(String text) {
        final JButton button = new JButton(text);
        button.setFocusPainted(false);
        button.setForeground(Theme.TEXT);
        button.setBackground(Theme.MINT);
        button.setOpaque(true);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.FRAME, 1, true),
                BorderFactory.createEmptyBorder(7, 17, 7, 17)));
        button.setFont(Theme.getBodyFont(Font.BOLD, 13f));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private static JButton createSecondaryButton(String text) {
        final JButton button = new JButton(text);
        button.setFocusPainted(false);
        button.setForeground(Theme.TEXT);
        button.setBackground(Theme.WHITEBOARD);
        button.setOpaque(true);
        button.setFont(Theme.getBodyFont(Font.PLAIN, 13f));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.FRAME, 1, true),
                BorderFactory.createEmptyBorder(7, 14, 7, 14)));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private static void styleScrollPane(JScrollPane scroll, Color viewportBackground) {
        scroll.setBorder(BorderFactory.createLineBorder(Theme.FRAME, 1, true));
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getViewport().setBackground(viewportBackground);
        scroll.getVerticalScrollBar().setUnitIncrement(INNER_SCROLL_INCREMENT);
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(SCROLLBAR_WIDTH, 0));
        scroll.getVerticalScrollBar().setUI(new SlimScrollBarUI());
    }

    private void forwardScrollToParent(JScrollPane innerScrollPane) {
        innerScrollPane.addMouseWheelListener(event -> {
            final JScrollBar bar = innerScrollPane.getVerticalScrollBar();
            final boolean canScroll = bar != null && bar.isVisible()
                    && bar.getMaximum() > bar.getVisibleAmount();
            final int rotation = event.getWheelRotation();
            final boolean atTop = bar == null || (rotation < 0 && bar.getValue() <= bar.getMinimum());
            final boolean atBottom = bar == null || (rotation > 0
                    && bar.getValue() + bar.getVisibleAmount() >= bar.getMaximum());
            if (!canScroll || atTop || atBottom) {
                formScroll.dispatchEvent(
                        SwingUtilities.convertMouseEvent(innerScrollPane, event, formScroll));
            }
        });
    }

    /**
     * The List row: a box to type a list's name, the board's shared lists as chips to
     * pick from, and a hint. Only shared tasks can go in a named list, so it's turned
     * off while exactly one person is assigned.
     */
    private JPanel createListPicker() {
        styleInput(listField);
        listField.setToolTipText("The shared list this task goes in");
        listField.getAccessibleContext().setAccessibleName("List");
        watch(listField, this::refreshEditor);
        listChips.setOpaque(false);
        listHint.setFont(Theme.getBodyFont(Font.PLAIN, 12f));
        listHint.setForeground(Theme.MUTED);
        final JPanel picker = new JPanel(new BorderLayout(0, 4));
        picker.setOpaque(false);
        picker.add(listField, BorderLayout.NORTH);
        picker.add(listChips, BorderLayout.CENTER);
        picker.add(listHint, BorderLayout.SOUTH);
        updateListPicker();
        return picker;
    }

    /**
     * Sets the board's shared lists, shown as chips in the List row.
     *
     * @param lists the names of the board's shared lists
     */
    public void setSharedLists(Collection<String> lists) {
        sharedLists = new ArrayList<>(new TreeSet<>(lists));
        updateListPicker();
    }

    JTextField getListField() {
        return listField;
    }

    JLabel getListHint() {
        return listHint;
    }

    JPanel getListChips() {
        return listChips;
    }

    /** Turns the List row on or off for the chosen assignees and redraws its chips. */
    private void updateListPicker() {
        final List<String> assignees = parseAssignees();
        final boolean shared = assignees.size() >= 2;
        listField.setEnabled(shared);
        listChips.removeAll();
        if (shared) {
            for (String list : sharedLists) {
                final JButton chip = new JButton(list);
                chip.setFont(Theme.getBodyFont(Font.BOLD, 12f));
                chip.setForeground(Theme.TEXT);
                chip.setBackground(list.equals(listField.getText().trim()) ? Theme.PINK : Theme.WHITEBOARD);
                chip.setOpaque(true);
                chip.setFocusPainted(false);
                chip.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(Theme.FRAME, 1, true),
                        BorderFactory.createEmptyBorder(3, 9, 3, 9)));
                chip.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                chip.addActionListener(event -> {
                    listField.setText(list);
                    updateListPicker();
                });
                listChips.add(chip);
            }
            listHint.setText("Pick a shared list or type a new one. Leave it empty for Shared.");
        } else if (assignees.isEmpty()) {
            listHint.setText("Tasks with nobody assigned go in Unassigned. "
                    + "Pick two or more people to choose a list.");
        } else {
            listHint.setText("Tasks with one person go in " + assignees.get(0) + "'s list.");
        }
        listChips.revalidate();
        listChips.repaint();
    }

    /** The list typed or picked, or null when the task stays in its default list. */
    private String chosenList() {
        if (parseAssignees().size() < 2) {
            return null;
        }
        return blankToNull(listField.getText());
    }

    private static String blankToNull(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        return text.trim();
    }

    private JPanel createAssigneePicker() {
        assigneeList.setLayout(new BoxLayout(assigneeList, BoxLayout.Y_AXIS));
        assigneeList.setBackground(Theme.WHITEBOARD);
        final JScrollPane scroll = new JScrollPane(assigneeList);
        styleScrollPane(scroll, Theme.WHITEBOARD);
        scroll.setPreferredSize(new Dimension(FIELD_MIN_WIDTH, ASSIGNEE_LIST_HEIGHT));
        forwardScrollToParent(scroll);

        assigneeSummary.setFont(Theme.getBodyFont(Font.PLAIN, 12f));
        final JPanel picker = new JPanel(new BorderLayout(0, 6));
        picker.setOpaque(false);
        styleInput(memberSearch);
        memberSearch.setToolTipText("Search board members");
        memberSearch.getAccessibleContext().setAccessibleName("Search board members");
        memberChips.setOpaque(false);
        final JLabel searchLabel = new JLabel("Search members");
        searchLabel.setFont(Theme.getBodyFont(Font.BOLD, 12f));
        searchLabel.setForeground(Theme.TEXT);
        final JPanel searchPanel = new JPanel(new BorderLayout(0, 4));
        searchPanel.setOpaque(false);
        searchPanel.add(searchLabel, BorderLayout.NORTH);
        searchPanel.add(memberSearch, BorderLayout.CENTER);
        searchPanel.add(memberChips, BorderLayout.SOUTH);
        picker.add(searchPanel, BorderLayout.NORTH);
        watch(memberSearch, this::filterMembers);
        picker.add(scroll, BorderLayout.CENTER);
        picker.add(assigneeSummary, BorderLayout.SOUTH);
        populateAssignees(Collections.emptyList());
        return picker;
    }

    private void populateAssignees(Collection<String> members) {
        assigneeList.removeAll();
        assigneeOptions.clear();
        for (String member : new TreeSet<>(members)) {
            final JCheckBox option = new JCheckBox(member);
            option.setForeground(Theme.TEXT);
            option.setBackground(Theme.WHITEBOARD);
            option.setFont(Theme.getBodyFont(Font.PLAIN, 14f));
            option.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
            option.setAlignmentX(LEFT_ALIGNMENT);
            option.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            option.addItemListener(event -> updateAssigneeSummary());
            assigneeOptions.put(member, option);
            assigneeList.add(option);
        }
        if (assigneeOptions.isEmpty()) {
            final JLabel empty = new JLabel(boardMembersLoaded
                    ? "No board members available." : "Board members not loaded.");
            empty.setFont(Theme.getBodyFont(Font.PLAIN, 12f));
            empty.setForeground(Theme.MUTED);
            empty.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
            assigneeList.add(empty);
        }
        selectAssignees(editTaskViewModel.getState().getAssignees());
        assigneeList.revalidate();
        assigneeList.repaint();
        filterMembers();
        refreshEditor();
    }

    private void selectAssignees(List<String> selected) {
        assigneeOptions.forEach((member, option) -> option.setSelected(selected.contains(member)));
        updateAssigneeSummary();
    }

    private void updateAssigneeSummary() {
        assigneeSummary.setForeground(boardMembersLoaded ? Theme.MUTED : Theme.ERROR);
        assigneeSummary.setText(boardMembersLoaded
                ? parseAssignees().size() + " selected · Select all members assigned to this task."
                : "Board members have not been loaded.");
        memberChips.removeAll();
        for (String member : parseAssignees()) {
            final JButton chip = new JButton(member + " ×");
            chip.setFont(Theme.getBodyFont(Font.BOLD, 12f));
            chip.setForeground(Theme.TEXT);
            chip.setBackground(Theme.PINK);
            chip.setOpaque(true);
            chip.setFocusPainted(false);
            chip.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Theme.FRAME, 1, true),
                    BorderFactory.createEmptyBorder(3, 9, 3, 9)));
            chip.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            chip.setToolTipText("Remove " + member);
            chip.addActionListener(event -> assigneeOptions.get(member).setSelected(false));
            memberChips.add(chip);
        }
        memberChips.revalidate();
        memberChips.repaint();
        updateListPicker();
        filterMembers();
        refreshEditor();
    }

    private JPanel createDeadlinePicker() {
        final JPanel picker = new JPanel(new BorderLayout(8, 0));
        picker.setBackground(Theme.WHITEBOARD);
        picker.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.FRAME, 1, true),
                BorderFactory.createEmptyBorder(8, 12, 8, 8)));
        deadlineSummary.setFont(Theme.getBodyFont(Font.PLAIN, 14f));
        picker.add(deadlineSummary, BorderLayout.CENTER);
        final JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        actions.setOpaque(false);
        deadlineButton.setFont(Theme.getBodyFont(Font.BOLD, 12f));
        deadlineButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.FRAME, 1, true),
                BorderFactory.createEmptyBorder(5, 11, 5, 11)));
        clearDeadlineButton.setFont(Theme.getBodyFont(Font.BOLD, 12f));
        clearDeadlineButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.FRAME, 1, true),
                BorderFactory.createEmptyBorder(5, 11, 5, 11)));
        deadlineButton.addActionListener(event -> {
            calendarMonth = YearMonth.from(selectedDeadline == null
                    ? LocalDate.now() : selectedDeadline);
            renderCalendar();
            calendarPopup.show(deadlineButton, 0, deadlineButton.getHeight());
        });
        clearDeadlineButton.addActionListener(event -> {
            calendarPopup.setVisible(false);
            setSelectedDeadline(null);
        });
        actions.add(deadlineButton);
        actions.add(clearDeadlineButton);
        picker.add(actions, BorderLayout.EAST);
        setSelectedDeadline(selectedDeadline);

        final JPanel wrapper = new JPanel(new BorderLayout(0, 6));
        wrapper.setOpaque(false);
        wrapper.add(picker, BorderLayout.NORTH);
        final JPanel quickDates = new JPanel(new GridLayout(1, 3, 6, 0));
        quickDates.setOpaque(false);
        final String[] labels = {"Today", "Tomorrow", "Next week"};
        final int[] offsets = {0, 1, NEXT_WEEK_DAYS};
        for (int i = 0; i < labels.length; i++) {
            final int offset = offsets[i];
            final JButton quick = createSecondaryButton(labels[i]);
            quick.setForeground(Theme.ACCENT);
            quick.setFont(Theme.getBodyFont(Font.BOLD, 12f));
            quick.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Theme.FRAME, 1, true),
                    BorderFactory.createEmptyBorder(5, 10, 5, 10)));
            quick.addActionListener(event -> setSelectedDeadline(LocalDate.now().plusDays(offset)));
            quickDates.add(quick);
        }
        wrapper.add(quickDates, BorderLayout.SOUTH);
        return wrapper;
    }

    private void setSelectedDeadline(LocalDate deadline) {
        selectedDeadline = deadline;
        deadlineSummary.setText(deadline == null ? "No deadline" : deadline.format(DEADLINE_FORMAT));
        deadlineSummary.setForeground(deadline == null ? Theme.MUTED : Theme.TEXT);
        deadlineButton.setText(deadline == null ? "Choose date" : "Change date");
        clearDeadlineButton.setEnabled(deadline != null);
        refreshEditor();
    }

    private void renderCalendar() {
        calendarPopup.removeAll();
        final JPanel calendar = new JPanel(new BorderLayout(0, 8));
        calendar.setBackground(Theme.WHITEBOARD);
        calendar.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        calendar.add(buildCalendarNavigation(), BorderLayout.NORTH);
        calendar.add(buildCalendarDays(), BorderLayout.CENTER);
        calendar.add(buildCalendarShortcuts(), BorderLayout.SOUTH);

        calendarPopup.setBorder(BorderFactory.createLineBorder(Theme.FRAME, 1, true));
        calendarPopup.add(calendar);
        calendarPopup.pack();
        calendarPopup.revalidate();
        calendarPopup.repaint();
    }

    private JPanel buildCalendarNavigation() {
        final JPanel navigation = new JPanel(new BorderLayout(6, 0));
        navigation.setOpaque(false);
        final JLabel monthLabel = new JLabel(calendarMonth.format(
                DateTimeFormatter.ofPattern("MMMM uuuu", Locale.ENGLISH)), SwingConstants.CENTER);
        monthLabel.setForeground(Theme.TEXT);
        monthLabel.setFont(Theme.getBodyFont(Font.BOLD, 14f));
        final JButton previous = createSecondaryButton("<");
        previous.setFont(Theme.getBodyFont(Font.BOLD, 12f));
        previous.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.FRAME, 1, true),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)));
        final JButton next = createSecondaryButton(">");
        next.setFont(Theme.getBodyFont(Font.BOLD, 12f));
        next.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.FRAME, 1, true),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)));
        previous.addActionListener(event -> {
            calendarMonth = calendarMonth.minusMonths(1);
            renderCalendar();
        });
        next.addActionListener(event -> {
            calendarMonth = calendarMonth.plusMonths(1);
            renderCalendar();
        });
        navigation.add(previous, BorderLayout.WEST);
        navigation.add(monthLabel, BorderLayout.CENTER);
        navigation.add(next, BorderLayout.EAST);
        return navigation;
    }

    private JPanel buildCalendarDays() {
        final JPanel days = new JPanel(new GridLayout(CALENDAR_GRID_SIZE, CALENDAR_GRID_SIZE, 3, 3));
        days.setOpaque(false);
        days.setPreferredSize(new Dimension(CALENDAR_WIDTH, CALENDAR_HEIGHT));
        for (String weekday : new String[] {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"}) {
            final JLabel label = new JLabel(weekday, SwingConstants.CENTER);
            label.setFont(Theme.getBodyFont(Font.BOLD, 12f));
            label.setForeground(Theme.MUTED);
            days.add(label);
        }
        final int offset = calendarMonth.atDay(1).getDayOfWeek().getValue() - 1;
        for (int cell = 0; cell < CALENDAR_CELL_COUNT; cell++) {
            final int day = cell - offset + 1;
            if (day < 1 || day > calendarMonth.lengthOfMonth()) {
                days.add(new JLabel());
            } else {
                days.add(createCalendarDayButton(calendarMonth.atDay(day), day));
            }
        }
        return days;
    }

    private JButton createCalendarDayButton(LocalDate date, int day) {
        final boolean selected = date.equals(selectedDeadline);
        final JButton button = selected
                ? createPrimaryButton(Integer.toString(day))
                : createSecondaryButton(Integer.toString(day));
        button.setMargin(new Insets(0, 0, 0, 0));
        button.setFont(Theme.getBodyFont(Font.BOLD, 12f));
        button.getAccessibleContext().setAccessibleName(date.format(DEADLINE_FORMAT));
        if (!selected) {
            button.setBorder(BorderFactory.createLineBorder(
                    date.equals(LocalDate.now()) ? Theme.ACCENT : Theme.FRAME, 1, true));
        } else {
            button.setBorder(BorderFactory.createLineBorder(Theme.FRAME, 1, true));
        }
        button.addActionListener(event -> {
            setSelectedDeadline(date);
            calendarPopup.setVisible(false);
        });
        return button;
    }

    private JPanel buildCalendarShortcuts() {
        final JPanel shortcuts = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        shortcuts.setOpaque(false);
        final JButton today = createCalendarShortcutButton("Today");
        today.addActionListener(event -> {
            setSelectedDeadline(LocalDate.now());
            calendarPopup.setVisible(false);
        });
        final JButton none = createCalendarShortcutButton("No deadline");
        none.addActionListener(event -> {
            setSelectedDeadline(null);
            calendarPopup.setVisible(false);
        });
        for (int daysAhead : new int[] {1, NEXT_WEEK_DAYS}) {
            final JButton quick = createCalendarShortcutButton(
                    daysAhead == 1 ? "Tomorrow" : "Next week");
            quick.addActionListener(event -> {
                setSelectedDeadline(LocalDate.now().plusDays(daysAhead));
                calendarPopup.setVisible(false);
            });
            shortcuts.add(quick);
        }
        shortcuts.add(none);
        shortcuts.add(today);
        return shortcuts;
    }

    private JButton createCalendarShortcutButton(String text) {
        final JButton button = createSecondaryButton(text);
        button.setFont(Theme.getBodyFont(Font.BOLD, 12f));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.FRAME, 1, true),
                BorderFactory.createEmptyBorder(4, 9, 4, 9)));
        return button;
    }

    private void styleInput(JTextComponent input) {
        input.setFont(Theme.getBodyFont(Font.PLAIN, 14f));
        input.setForeground(Theme.TEXT);
        input.setBackground(Theme.WHITEBOARD);
        input.setCaretColor(Theme.TEXT);
        setInputBorder(input, false);
        input.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent event) {
                if (input != descriptionArea) {
                    setInputBorder(input, true);
                }
            }

            @Override
            public void focusLost(FocusEvent event) {
                if (input != descriptionArea) {
                    setInputBorder(input, false);
                }
            }
        });
    }

    private void setInputBorder(JTextComponent input, boolean focused) {
        input.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(focused ? Theme.ACCENT : Theme.FRAME, 1, true),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
    }

    private void addFormRow(JPanel panel, int row, JLabel label, JComponent input) {
        label.setFont(Theme.getBodyFont(Font.BOLD, 13f));
        label.setForeground(Theme.TEXT);
        label.setLabelFor(input);

        final GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = row * 2;
        constraints.weightx = 1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.insets = new Insets(0, 0, 5, 0);
        panel.add(label, constraints);

        constraints.gridy++;
        constraints.insets = new Insets(0, 0, 12, 0);
        panel.add(input, constraints);
    }

    /**
     * Sets the current user and selected board for task operations.
     *
     * @param username the logged-in user's username
     * @param boardId the ID of the currently selected board
     */
    public void setEditorContext(String username, String boardId) {
        this.username = username;
        this.boardId = boardId;
        boardMembersLoaded = false;
        populateAssignees(Collections.emptyList());
    }

    /**
     * Sets the editor context and the available board member usernames.
     * Call when opening the editor, with the selected board's current members.
     *
     * @param username the logged-in user's username
     * @param boardId the selected board ID
     * @param members the usernames belonging to the selected board
     */
    public void setEditorContext(String username, String boardId, Collection<String> members) {
        this.username = username;
        this.boardId = boardId;
        boardMembersLoaded = members != null;
        populateAssignees(members == null ? Collections.emptyList() : members);
    }

    /**
     * Returns the name used to identify this view.
     *
     * @return the task editor view name
     */
    public String getViewName() {
        return editTaskViewModel.getViewName();
    }

    /**
     * Executes the appropriate task use case using the form input.
     */
    private void saveTask() {
        if (saving || !saveButton.isEnabled() || !validateSaveInputs()) {
            return;
        }

        final LocalDate deadline = selectedDeadline;
        final List<String> assignees = parseAssignees();
        final EditTaskState state = editTaskViewModel.getState();

        state.setName(nameField.getText());
        state.setDescription(descriptionArea.getText());
        state.setDeadline(deadline);
        if (!isEditMode()) {
            state.setColour(DEFAULT_TASK_COLOUR);
        }
        state.setAssignees(assignees);
        state.setStatus(selectedStatus);
        state.setListName(chosenList());
        state.setError("");
        errorLabel.setText("");

        lastSubmittedState = state;
        saving = true;
        refreshEditor();
        try {
            dispatchSave(state);
        } catch (IllegalArgumentException exception) {
            state.setError(exception.getMessage());
            errorLabel.setText(state.getError());
        } finally {
            saving = false;
            refreshEditor();
        }
    }

    private boolean validateSaveInputs() {
        boolean valid = true;
        if (username == null || username.isBlank() || boardId == null || boardId.isBlank()) {
            errorLabel.setText("No user or board selected.");
            valid = false;
        } else if (!boardMembersLoaded) {
            errorLabel.setText("Board members have not been loaded.");
            valid = false;
        } else if (nameField.getText().isBlank()) {
            errorLabel.setText("Enter a task name.");
            nameField.requestFocusInWindow();
            valid = false;
        } else if ((isEditMode() && editTaskController == null)
                || (!isEditMode() && addTaskController == null)) {
            errorLabel.setText("This task operation is not connected.");
            valid = false;
        }
        return valid;
    }

    private void dispatchSave(EditTaskState state) {
        if (isEditMode()) {
            editTaskController.execute(username, boardId, state, listToSave(state));
        } else {
            addTaskController.execute(
                    username,
                    boardId,
                    state.getName(),
                    state.getDescription(),
                    state.getDeadline(),
                    state.getColour(),
                    state.getAssignees(),
                    listToSave(state));
        }
    }

    /**
     * The list to send when saving: the chosen list, an empty name to put a shared
     * task back in Shared, or null for a task with fewer than two people (it stays in
     * their own list or in Unassigned).
     */
    private static String listToSave(EditTaskState state) {
        if (state.getAssignees().size() < 2) {
            return null;
        }
        return state.getListName() == null ? "" : state.getListName();
    }

    /**
     * Returns the selected board member usernames.
     *
     * @return the list of selected usernames
     */
    private List<String> parseAssignees() {
        final List<String> assignees = new ArrayList<>();
        assigneeOptions.forEach((member, option) -> {
            if (option.isSelected()) {
                assignees.add(member);
            }
        });
        return assignees;
    }

    /**
     * Returns whether the editor is modifying an existing task.
     *
     * @return true if an existing task ID is present
     */
    private boolean isEditMode() {
        final String taskId = editTaskViewModel.getState().getTaskId();
        return taskId != null && !taskId.isBlank();
    }

    /**
     * Updates the Swing components to reflect the current editor state.
     */
    private void updateFields() {
        final EditTaskState state = editTaskViewModel.getState();

        if (state == null) {
            return;
        }

        final boolean openingTask = original == null
                || !Objects.equals(original.getTaskId(), state.getTaskId());
        final boolean failedSave = saving && state == lastSubmittedState
                && state.getError() != null && !state.getError().isBlank();
        loadingFields = true;
        if (!failedSave) {
            original = copyState(state);
        }
        nameField.setText(state.getName());
        descriptionArea.setText(state.getDescription());

        setSelectedDeadline(state.getDeadline());

        listField.setText(state.getListName() == null ? "" : state.getListName());
        selectAssignees(state.getAssignees());
        setSelectedStatus(state.getStatus());

        final boolean editing = isEditMode();

        titleLabel.setText(editing ? "Edit Task" : "Add Task");
        saveButton.setText(editing ? "Save Changes" : "Create Task");
        subtitleLabel.setText(editing ? "Update the details of your task."
                : "Create a new task for your board.");

        statusSelector.setVisible(true);
        statusLabel.setVisible(true);
        statusButtons.forEach((value, button) -> button.setEnabled(editing));
        if (!editing) {
            setSelectedStatus(TaskStatus.TO_DO);
        }
        statusLabel.setText(editing ? "Status" : "Status (new tasks start as To do)");

        errorLabel.setText(state.getError());
        loadingFields = false;
        refreshEditor();
        if (openingTask && !failedSave) {
            scrollToTop();
        }
    }

    /**
     * Updates the view when the task editor state changes.
     *
     * @param event the property change event
     */
    @Override
    public void propertyChange(PropertyChangeEvent event) {
        if ("state".equals(event.getPropertyName())) {
            if (SwingUtilities.isEventDispatchThread()) {
                updateFields();
            } else {
                SwingUtilities.invokeLater(this::updateFields);
            }
        }
    }

    /**
     * White rounded surface container styled with {@link Theme#WHITEBOARD} and {@link Theme#FRAME}.
     */
    private static final class RoundedCardPanel extends JPanel {
        private RoundedCardPanel() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            final Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(Theme.WHITEBOARD);
            g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, CARD_ARC, CARD_ARC);
            g.setColor(Theme.FRAME);
            g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, CARD_ARC, CARD_ARC);
            g.dispose();
            super.paintComponent(graphics);
        }
    }

    /**
     * Slim, rounded scrollbar matching the {@link Theme} palette without arrow buttons.
     */
    private static final class SlimScrollBarUI extends BasicScrollBarUI {
        private static final int THUMB_ARC = 8;

        @Override
        protected void configureScrollBarColors() {
            this.trackColor = Theme.BACKGROUND;
            this.thumbColor = Theme.FRAME;
        }

        @Override
        protected JButton createDecreaseButton(int orientation) {
            return zeroButton();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return zeroButton();
        }

        private JButton zeroButton() {
            final JButton button = new JButton();
            button.setPreferredSize(new Dimension(0, 0));
            button.setMinimumSize(new Dimension(0, 0));
            button.setMaximumSize(new Dimension(0, 0));
            return button;
        }

        @Override
        protected void paintTrack(Graphics graphics, JComponent component, Rectangle trackBounds) {
            graphics.setColor(Theme.BACKGROUND);
            graphics.fillRect(trackBounds.x, trackBounds.y, trackBounds.width, trackBounds.height);
        }

        @Override
        protected void paintThumb(Graphics graphics, JComponent component, Rectangle thumbBounds) {
            if (thumbBounds.isEmpty() || !scrollbar.isEnabled()) {
                return;
            }
            final Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(isDragging || isThumbRollover() ? Theme.MUTED : Theme.FRAME);
            g.fillRoundRect(thumbBounds.x + 1, thumbBounds.y + 2,
                    thumbBounds.width - 3, thumbBounds.height - 4, THUMB_ARC, THUMB_ARC);
            g.dispose();
        }
    }
}
