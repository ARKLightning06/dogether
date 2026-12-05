package view;

import entity.TaskStatus;
import interface_adapter.add_task.AddTaskController;
import interface_adapter.edit_task.EditTaskController;
import interface_adapter.edit_task.EditTaskState;
import interface_adapter.edit_task.EditTaskViewModel;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import javax.swing.Box;
import javax.swing.BoxLayout;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.awt.GridLayout;
import javax.swing.JPopupMenu;
import javax.swing.SwingConstants;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeSet;
import javax.swing.JCheckBox;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.text.JTextComponent;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * The shared Swing view for adding and editing tasks.
 *
 * <p>The view displays the task editor state and delegates task
 * creation and editing to their respective controllers.
 */
public class EditTaskView extends JPanel implements PropertyChangeListener {
    /** Main editor background colour. */
    private static final Color BACKGROUND = new Color(0xFFF8F1);
    /** Border colour for form sections and inputs. */
    private static final Color TILE_BORDER = new Color(0xEFE3D8);
    /** Primary accent colour for interactive controls. */
    private static final Color ACCENT = new Color(0xD4537E);
    /** Primary text colour. */
    private static final Color TEXT = new Color(0x3D3A36);
    /** Secondary text colour for hints and summaries. */
    private static final Color MUTED = new Color(0x8A847C);
    /** Colour used for validation errors. */
    private static final Color ERROR = new Color(0xA32D2D);
    /** Default colour assigned to newly created tasks. */
    private static final String DEFAULT_TASK_COLOUR = "#D4537E";

    /** View model holding the task editor state. */
    private final EditTaskViewModel editTaskViewModel;
    /** Controller for creating tasks. */
    private final AddTaskController addTaskController;
    /** Controller for updating existing tasks. */
    private final EditTaskController editTaskController;

    /** Input for the task name. */
    private final JTextField nameField = new JTextField();
    /** Multiline input for the task description. */
    private final JTextArea descriptionArea = new JTextArea(4, 20);
    /** Currently selected deadline, or null if none. */
    private LocalDate selectedDeadline;
    /** Button that opens the calendar popup. */
    private final JButton deadlineButton = new JButton("Choose date");
    /** Button that removes the selected deadline. */
    private final JButton clearDeadlineButton = new JButton("Clear");
    /** Label displaying the selected deadline. */
    private final JLabel deadlineSummary = new JLabel("No deadline");
    /** Popup containing the calendar controls. */
    private final JPopupMenu calendarPopup = new JPopupMenu();
    /** Month currently displayed in the calendar. */
    private YearMonth calendarMonth;
    /** Formatter used for displayed deadline dates. */
    private static final DateTimeFormatter DEADLINE_FORMAT =
            DateTimeFormatter.ofPattern("MMM d, uuuu", Locale.ENGLISH);
    /** Panel displaying available assignees. */
    private final JPanel assigneeList = new JPanel();
    /** Label displaying assignment feedback. */
    private final JLabel assigneeSummary = new JLabel();
    /** Member selection models indexed by username. */
    private final Map<String, JCheckBox> assigneeOptions = new LinkedHashMap<>();
    /** Whether the current board member list has been supplied. */
    private boolean boardMembersLoaded;
    /** Panel containing the task status buttons. */
    private final JPanel statusSelector = new JPanel(new GridLayout(1, 3, 6, 0));
    /** Status buttons indexed by task status. */
    private final Map<TaskStatus, javax.swing.JToggleButton> statusButtons = new LinkedHashMap<>();
    /** Currently selected task status. */
    private TaskStatus selectedStatus = TaskStatus.TO_DO;

    /** Heading reflecting the current editor mode. */
    private final JLabel titleLabel = new JLabel();
    /** Label displaying task operation errors. */
    private final JLabel errorLabel = new JLabel();
    /** Label describing the status selector. */
    private final JLabel statusLabel = new JLabel("Status");
    /** Supporting text reflecting the current editor mode. */
    private final JLabel subtitleLabel = new JLabel();
    /** Button that submits the current task form. */
    private final JButton saveButton = new AccentButton("Save Task");

    /** Input used to filter available board members. */
    private final JTextField memberSearch = new JTextField();
    /** Panel containing removable selected-member buttons. */
    private final JPanel memberChips = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 3));
    /** Label indicating unsaved changes or saving progress. */
    private final JLabel changesLabel = new JLabel();
    /** Label displaying task name validation feedback. */
    private final JLabel nameError = new JLabel();
    /** Label displaying the description character count. */
    private final JLabel descriptionCount = new JLabel();
    /** Scrollable container for the task form. */
    private final JScrollPane formScroll = new JScrollPane();
    /** Button that restores the original task state. */
    private final JButton discardButton = new JButton("Discard");
    /** Snapshot used for change detection and discarding edits. */
    private EditTaskState original;
    /** Whether form controls are being synchronized with the state. */
    private boolean loadingFields;
    /** Whether a task submission is currently in progress. */
    private boolean saving;
    /** Most recently submitted state, used to detect failed saves. */
    private EditTaskState lastSubmittedState;
    /** Username of the current user. */
    private String username;
    /** Identifier of the currently selected board. */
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

        setLayout(new BorderLayout(0, 16));
        setBackground(BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 20, 28));

        initializeComponents();

        editTaskViewModel.addPropertyChangeListener(this);
        updateFields();
        addHierarchyListener(event -> {
            if ((event.getChangeFlags() & java.awt.event.HierarchyEvent.SHOWING_CHANGED) != 0
                    && isShowing()) {
                scrollToTop();
            }
        });
    }

    /**
     * Schedules a reset of the form scroll position on the event dispatch thread.
     */
    private void scrollToTop() {
        javax.swing.SwingUtilities.invokeLater(() -> {
            formScroll.getViewport().setViewPosition(new java.awt.Point(0, 0));
            formScroll.getVerticalScrollBar().setValue(0);
        });
    }

    /**
     * Initializes and arranges the Swing components.
     */
    private void initializeComponents() {
        JPanel header = createHeader();
        JScrollPane descriptionScroll = createDescriptionInput();
        initializeStatusSelector();
        initializeForm(descriptionScroll);
        JPanel bottomPanel = createBottomPanel();
        add(header, BorderLayout.NORTH);
        add(formScroll, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
        initializeActions();
    }

    /**
     * Builds the editor header containing the title and subtitle.
     *
     * @return the configured header panel
     */
    private JPanel createHeader() {
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 28f));
        titleLabel.setForeground(TEXT);
        subtitleLabel.setFont(subtitleLabel.getFont().deriveFont(13f));
        subtitleLabel.setForeground(MUTED);
        JLabel eyebrow = new JLabel("DOGETHER  /  TASKS");
        eyebrow.setForeground(ACCENT);
        eyebrow.setFont(eyebrow.getFont().deriveFont(Font.BOLD, 11f));
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.add(eyebrow);
        header.add(Box.createVerticalStrut(8));
        header.add(titleLabel);
        header.add(Box.createVerticalStrut(5));
        header.add(subtitleLabel);

        return header;
    }

    /**
     * Styles the text inputs and wraps the description area in a scroll pane.
     *
     * @return the description scroll pane
     */
    private JScrollPane createDescriptionInput() {
        styleInput(nameField);
        styleInput(descriptionArea);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        JScrollPane descriptionScroll = new JScrollPane(descriptionArea);
        descriptionScroll.setBorder(BorderFactory.createLineBorder(TILE_BORDER));
        descriptionScroll.setPreferredSize(new Dimension(200, 108));

        return descriptionScroll;
    }

    /**
     * Creates mutually exclusive status buttons and selects the default status.
     */
    private void initializeStatusSelector() {
        statusSelector.setOpaque(false);
        javax.swing.ButtonGroup group = new javax.swing.ButtonGroup();
        for (TaskStatus status : TaskStatus.values()) {
            javax.swing.JToggleButton button = new javax.swing.JToggleButton(statusText(status));
            button.setFont(button.getFont().deriveFont(Font.BOLD, 12f));
            button.setMargin(new Insets(8, 4, 8, 4));
            button.setOpaque(true);
            button.setContentAreaFilled(true);
            button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            button.addActionListener(event -> setSelectedStatus(status));
            group.add(button);
            statusButtons.put(status, button);
            statusSelector.add(button);
        }
        setSelectedStatus(TaskStatus.TO_DO);
    }

    /**
     * Arranges the task details and planning sections inside the form scroll pane.
     *
     * @param descriptionScroll the scrollable description input
     */
    private void initializeForm(JScrollPane descriptionScroll) {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        JPanel details = createSection("Task details", "Give your task a clear name and description.");
        nameError.setForeground(ERROR);
        addFormRow(details, 1, new JLabel("Task name *"), withHint(nameField, nameError));
        addFormRow(details, 2, new JLabel("Description"), withHint(descriptionScroll, descriptionCount));
        JPanel planning = createSection("Planning", "Set a due date, ownership and workflow status.");
        addFormRow(planning, 1, new JLabel("Deadline (optional)"), createDeadlinePicker());
        addFormRow(planning, 2, new JLabel("Assignees"), createAssigneePicker());
        addFormRow(planning, 3, statusLabel, statusSelector);
        GridBagConstraints section = new GridBagConstraints();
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
        formScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        formScroll.getVerticalScrollBar().setUnitIncrement(18);
    }

    /**
     * Builds the footer containing validation messages and editor actions.
     *
     * @return the configured footer panel
     */
    private JPanel createBottomPanel() {
        errorLabel.setForeground(ERROR);
        errorLabel.setFont(errorLabel.getFont().deriveFont(13f));
        saveButton.setFont(saveButton.getFont().deriveFont(Font.BOLD, 14f));
        saveButton.setForeground(Color.WHITE);
        saveButton.setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 24));
        saveButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        JPanel actions = new JPanel(new BorderLayout());
        actions.setOpaque(false);
        actions.add(changesLabel, BorderLayout.WEST);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(discardButton);
        buttons.add(saveButton);
        actions.add(buttons, BorderLayout.EAST);
        discardButton.addActionListener(event -> discardChanges());
        JPanel bottomPanel = new JPanel(new BorderLayout(0, 8));
        bottomPanel.setOpaque(false);
        bottomPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, TILE_BORDER),
                BorderFactory.createEmptyBorder(12, 0, 0, 0)));
        bottomPanel.add(errorLabel, BorderLayout.NORTH);
        bottomPanel.add(actions, BorderLayout.SOUTH);
        return bottomPanel;
    }

    /**
     * Registers save and discard shortcuts and text change listeners.
     */
    private void initializeActions() {
        saveButton.addActionListener(event -> saveTask());
        watch(nameField, this::refreshEditor);
        watch(descriptionArea, this::refreshEditor);

        int shortcut = java.awt.GraphicsEnvironment.isHeadless() ? java.awt.event.InputEvent.CTRL_DOWN_MASK
                : java.awt.Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx();
        getInputMap(WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(
                javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_S, shortcut), "save");
        getInputMap(WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(
                javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_ESCAPE, 0), "discard");
        getActionMap().put("save", new javax.swing.AbstractAction() {
            /** {@inheritDoc} */
            @Override
            public void actionPerformed(java.awt.event.ActionEvent event) {
                if (saveButton.isEnabled()) {
                    saveTask();
                }
            }
        });
        getActionMap().put("discard", new javax.swing.AbstractAction() {
            /** {@inheritDoc} */
            @Override
            public void actionPerformed(java.awt.event.ActionEvent event) {
                discardChanges();
            }
        });
    }

    /**
     * Registers an action to run whenever the text document changes.
     *
     * @param field the text component to observe
     * @param action the callback to run after a document change
     */
    private void watch(JTextComponent field, Runnable action) {
        field.getDocument().addDocumentListener(new DocumentListener() {
            /** {@inheritDoc} */
            @Override
            public void insertUpdate(DocumentEvent event) {
                action.run();
            }
            /** {@inheritDoc} */
            @Override
            public void removeUpdate(DocumentEvent event) {
                action.run();
            }
            /** {@inheritDoc} */
            @Override
            public void changedUpdate(DocumentEvent event) {
                action.run();
            }
        });
    }

    /**
     * Places a hint label below a form input.
     *
     * @param field the input component
     * @param hint the accompanying hint label
     * @return the panel containing the input and hint
     */
    private JPanel withHint(JComponent field, JLabel hint) {
        JPanel panel = new JPanel(new BorderLayout(0, 4));
        panel.setOpaque(false);
        hint.setFont(hint.getFont().deriveFont(12f));
        panel.add(field, BorderLayout.CENTER);
        panel.add(hint, BorderLayout.SOUTH);
        return panel;
    }

    /**
     * Converts a task status into a display label.
     *
     * @param status the task status to display
     * @return the human-readable status label
     */
    private String statusText(TaskStatus status) {
        return status == TaskStatus.DONE ? "Done"
                : status == TaskStatus.IN_PROGRESS ? "In progress" : "To do";
    }

    /**
     * Updates the selected status, button styling, and editor feedback.
     *
     * @param status the desired status, or null to select To do
     */
    private void setSelectedStatus(TaskStatus status) {
        selectedStatus = status == null ? TaskStatus.TO_DO : status;
        statusButtons.forEach((value, button) -> {
            boolean active = value == selectedStatus;
            Color ink = value == TaskStatus.DONE ? new Color(0x38734E)
                    : value == TaskStatus.IN_PROGRESS ? new Color(0x92651F) : new Color(0x626B78);
            Color tint = value == TaskStatus.DONE ? new Color(0xE6F3E9)
                    : value == TaskStatus.IN_PROGRESS ? new Color(0xFFF4DC) : new Color(0xF0F1F3);
            button.setSelected(active);
            button.setForeground(ink);
            button.setBackground(active ? tint : Color.WHITE);
            button.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(active ? ink : TILE_BORDER, 1, true),
                    BorderFactory.createEmptyBorder(9, 5, 9, 5)));
        });
        refreshEditor();
    }

    /**
     * Displays unassigned board members matching the current search query.
     */
    private void filterMembers() {
        String query = memberSearch.getText().strip().toLowerCase(Locale.ROOT);
        assigneeList.removeAll();
        assigneeOptions.forEach((name, option) -> {
            if (!option.isSelected() && name.toLowerCase(Locale.ROOT).contains(query)) {
                JPanel row = new JPanel(new BorderLayout(8, 0));
                row.setBackground(Color.WHITE);
                row.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
                row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
                JLabel label = new JLabel(name);
                label.setForeground(TEXT);
                JButton add = new JButton("+");
                add.setForeground(ACCENT);
                add.setToolTipText("Assign " + name);
                add.getAccessibleContext().setAccessibleName("Assign " + name);
                add.addActionListener(event -> option.setSelected(true));
                row.add(label, BorderLayout.CENTER);
                row.add(add, BorderLayout.EAST);
                assigneeList.add(row);
            }
        });
        if (assigneeList.getComponentCount() == 0) {
            JLabel empty = new JLabel(!boardMembersLoaded ? "Board members not loaded."
                    : "No matching unassigned members.");
            empty.setForeground(MUTED);
            empty.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
            assigneeList.add(empty);
        }
        assigneeList.revalidate();
        assigneeList.repaint();
    }


    /**
     * Copies task fields into a separate editor state without copying errors.
     *
     * @param source the state whose task fields are copied
     * @return the new editor state
     */
    private EditTaskState copyState(EditTaskState source) {
        EditTaskState copy = new EditTaskState();
        copy.setTaskId(source.getTaskId());
        copy.setName(source.getName());
        copy.setDescription(source.getDescription());
        copy.setDeadline(source.getDeadline());
        copy.setColour(source.getColour());
        copy.setAssignees(source.getAssignees());
        copy.setStatus(source.getStatus());
        return copy;
    }

    /**
     * Compares the current form values with the original editor state.
     *
     * @return whether the form contains unsaved changes
     */
    private boolean hasChanges() {
        if (original == null) {
            return false;
        }
        return !java.util.Objects.equals(nameField.getText(), original.getName())
                || !java.util.Objects.equals(descriptionArea.getText(), original.getDescription())
                || !java.util.Objects.equals(selectedDeadline, original.getDeadline())
                || (boardMembersLoaded
                && !new TreeSet<>(parseAssignees()).equals(new TreeSet<>(original.getAssignees())))
                || (isEditMode() && selectedStatus != original.getStatus());
    }

    /**
     * Restores the original state after the user confirms discarding changes.
     */
    private void discardChanges() {
        if (saving || !hasChanges()) {
            return;
        }
        int result = javax.swing.JOptionPane.showConfirmDialog(this,
                "Discard your unsaved changes?", "Discard changes",
                javax.swing.JOptionPane.YES_NO_OPTION);
        if (result == javax.swing.JOptionPane.YES_OPTION) {
            editTaskViewModel.setState(copyState(original));
            editTaskViewModel.firePropertyChanged();
        }
    }

    /**
     * Refreshes validation feedback, change indicators, and action availability.
     * Skips updates while the form is loading or no original state is available.
     */
    private void refreshEditor() {
        if (loadingFields || original == null) {
            return;
        }
        boolean validName = !nameField.getText().isBlank();
        boolean dirty = hasChanges();
        nameError.setText(!validName && dirty ? "Enter a task name." : " ");
        descriptionCount.setForeground(MUTED);
        descriptionCount.setText(descriptionArea.getText().length() + " characters");
        changesLabel.setForeground(dirty ? new Color(0x92651F) : MUTED);
        changesLabel.setText(saving ? "Saving..." : dirty ? "Unsaved changes" : "No unsaved changes");
        saveButton.setEnabled(!saving && validName && boardMembersLoaded
                && username != null && !username.isBlank() && boardId != null && !boardId.isBlank()
                && (!isEditMode() || dirty));
        discardButton.setEnabled(!saving && dirty);
    }

    /**
     * Creates a styled form section with a heading and explanatory text.
     *
     * @param heading the section title
     * @param description the explanatory text
     * @return the configured section panel
     */
    private JPanel createSection(String heading, String description) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(TILE_BORDER, 1, true),
                BorderFactory.createEmptyBorder(16, 18, 7, 18)));
        JLabel title = new JLabel(heading);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
        title.setForeground(TEXT);
        JLabel subtitle = new JLabel(description);
        subtitle.setFont(subtitle.getFont().deriveFont(12f));
        subtitle.setForeground(MUTED);
        JPanel header = new JPanel(new BorderLayout(0, 4));
        header.setOpaque(false);
        header.add(title, BorderLayout.NORTH);
        header.add(subtitle, BorderLayout.SOUTH);
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = 0;
        constraints.weightx = 1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.insets = new Insets(0, 0, 16, 0);
        panel.add(header, constraints);
        return panel;
    }

    /**
     * Button that paints a rounded accent background according to its state.
     */
    private static final class AccentButton extends JButton {
        /**
         * Creates a button with custom background painting.
         *
         * @param text the button label
         */
        AccentButton(String text) {
            super(text);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
        }

        /**
         * Paints the rounded background before rendering the standard button content.
         *
         * @param graphics the graphics context used for painting
         */
        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(!isEnabled() ? new Color(0xC6B9BE) : getModel().isPressed() ? ACCENT.darker()
                    : getModel().isRollover() ? new Color(0xBD416C) : ACCENT);
            g.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            g.dispose();
            super.paintComponent(graphics);
        }
    }

    /**
     * Builds the searchable member list and selected-assignee controls.
     *
     * @return the configured assignee picker
     */
    private JPanel createAssigneePicker() {
        assigneeList.setLayout(new BoxLayout(assigneeList, BoxLayout.Y_AXIS));
        assigneeList.setBackground(Color.WHITE);
        JScrollPane scroll = new JScrollPane(assigneeList);
        scroll.setBorder(BorderFactory.createLineBorder(TILE_BORDER, 1, true));
        scroll.setPreferredSize(new Dimension(200, 132));
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        assigneeSummary.setFont(assigneeSummary.getFont().deriveFont(12f));
        JPanel picker = new JPanel(new BorderLayout(0, 6));
        picker.setOpaque(false);
        styleInput(memberSearch);
        memberSearch.setToolTipText("Search board members");
        memberSearch.getAccessibleContext().setAccessibleName("Search board members");
        memberChips.setOpaque(false);
        JPanel searchPanel = new JPanel(new BorderLayout(0, 4));
        searchPanel.setOpaque(false);
        searchPanel.add(new JLabel("Search members"), BorderLayout.NORTH);
        searchPanel.add(memberSearch, BorderLayout.CENTER);
        searchPanel.add(memberChips, BorderLayout.SOUTH);
        picker.add(searchPanel, BorderLayout.NORTH);
        watch(memberSearch, this::filterMembers);
        picker.add(scroll, BorderLayout.CENTER);
        picker.add(assigneeSummary, BorderLayout.SOUTH);
        populateAssignees(java.util.Collections.emptyList());
        return picker;
    }

    /**
     * Rebuilds available member options and restores selections from the view model.
     *
     * @param members the usernames available for assignment
     */
    private void populateAssignees(Collection<String> members) {
        assigneeList.removeAll();
        assigneeOptions.clear();
        for (String member : new TreeSet<>(members)) {
            JCheckBox option = new JCheckBox(member);
            option.setForeground(TEXT);
            option.setBackground(Color.WHITE);
            option.setFont(option.getFont().deriveFont(14f));
            option.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
            option.setAlignmentX(LEFT_ALIGNMENT);
            option.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            option.addItemListener(event -> updateAssigneeSummary());
            assigneeOptions.put(member, option);
            assigneeList.add(option);
        }
        if (assigneeOptions.isEmpty()) {
            JLabel empty = new JLabel(boardMembersLoaded
                    ? "No board members available." : "Board members not loaded.");
            empty.setForeground(MUTED);
            empty.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
            assigneeList.add(empty);
        }
        selectAssignees(editTaskViewModel.getState().getAssignees());
        assigneeList.revalidate();
        assigneeList.repaint();
        filterMembers();
        refreshEditor();
    }

    /**
     * Synchronizes member selections with the supplied usernames.
     *
     * @param selected the usernames that should be selected
     */
    private void selectAssignees(List<String> selected) {
        assigneeOptions.forEach((member, option) -> option.setSelected(selected.contains(member)));
        updateAssigneeSummary();
    }

    /**
     * Refreshes the selected-member count, removable chips, and search results.
     */
    private void updateAssigneeSummary() {
        assigneeSummary.setForeground(boardMembersLoaded ? MUTED : ERROR);
        assigneeSummary.setText(boardMembersLoaded
                ? parseAssignees().size() + " selected · Select all members assigned to this task."
                : "Board members have not been loaded.");
        memberChips.removeAll();
        for (String member : parseAssignees()) {
            JButton chip = new JButton(member + " ×");
            chip.setForeground(new Color(0x88405B));
            chip.setBackground(new Color(0xFBE8EF));
            chip.setToolTipText("Remove " + member);
            chip.addActionListener(event -> assigneeOptions.get(member).setSelected(false));
            memberChips.add(chip);
        }
        memberChips.revalidate();
        memberChips.repaint();
        filterMembers();
        refreshEditor();
    }

    /**
     * Builds the calendar picker, clear action, and quick-date shortcuts.
     *
     * @return the configured deadline picker
     */
    private JPanel createDeadlinePicker() {
        JPanel picker = new JPanel(new BorderLayout(8, 0));
        picker.setBackground(Color.WHITE);
        picker.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(TILE_BORDER, 1, true),
                BorderFactory.createEmptyBorder(8, 12, 8, 8)));
        deadlineSummary.setFont(deadlineSummary.getFont().deriveFont(14f));
        picker.add(deadlineSummary, BorderLayout.CENTER);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        actions.setOpaque(false);
        deadlineButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        clearDeadlineButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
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
        JPanel wrapper = new JPanel(new BorderLayout(0, 6));
        wrapper.setOpaque(false);
        wrapper.add(picker, BorderLayout.NORTH);
        JPanel quickDates = new JPanel(new GridLayout(1, 3, 6, 0));
        quickDates.setOpaque(false);
        String[] labels = {"Today", "Tomorrow", "Next week"};
        int[] offsets = {0, 1, 7};
        for (int i = 0; i < labels.length; i++) {
            final int offset = offsets[i];
            JButton quick = new JButton(labels[i]);
            quick.setForeground(ACCENT);
            quick.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            quick.addActionListener(event -> setSelectedDeadline(LocalDate.now().plusDays(offset)));
            quickDates.add(quick);
        }
        wrapper.add(quickDates, BorderLayout.SOUTH);
        return wrapper;
    }

    /**
     * Updates the selected deadline and its displayed summary.
     *
     * @param deadline the selected date, or null to remove the deadline
     */
    private void setSelectedDeadline(LocalDate deadline) {
        selectedDeadline = deadline;
        deadlineSummary.setText(deadline == null ? "No deadline" : deadline.format(DEADLINE_FORMAT));
        deadlineSummary.setForeground(deadline == null ? MUTED : TEXT);
        deadlineButton.setText(deadline == null ? "Choose date" : "Change date");
        clearDeadlineButton.setEnabled(deadline != null);
        refreshEditor();
    }

    /**
     * Rebuilds and refreshes the calendar popup for the displayed month.
     */
    private void renderCalendar() {
        calendarPopup.removeAll();
        JPanel calendar = new JPanel(new BorderLayout(0, 8));
        calendar.setBackground(Color.WHITE);
        calendar.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        calendar.add(createCalendarNavigation(), BorderLayout.NORTH);
        calendar.add(createCalendarDays(), BorderLayout.CENTER);
        calendar.add(createCalendarShortcuts(), BorderLayout.SOUTH);
        calendarPopup.setBorder(BorderFactory.createLineBorder(TILE_BORDER));
        calendarPopup.add(calendar);
        calendarPopup.pack();
        calendarPopup.revalidate();
        calendarPopup.repaint();
    }


    /**
     * Creates the month label and previous and next month controls.
     *
     * @return the calendar navigation panel
     */
    private JPanel createCalendarNavigation() {
        JPanel navigation = new JPanel(new BorderLayout(6, 0));
        navigation.setOpaque(false);
        JLabel monthLabel = new JLabel(calendarMonth.format(
                DateTimeFormatter.ofPattern("MMMM uuuu", Locale.ENGLISH)), SwingConstants.CENTER);
        monthLabel.setForeground(TEXT);
        monthLabel.setFont(monthLabel.getFont().deriveFont(Font.BOLD, 14f));
        JButton previous = new JButton("<");
        JButton next = new JButton(">");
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

    /**
     * Builds the weekday headings and selectable dates for the displayed month.
     *
     * @return the calendar day grid
     */
    private JPanel createCalendarDays() {
        JPanel days = new JPanel(new GridLayout(7, 7, 3, 3));
        days.setOpaque(false);
        days.setPreferredSize(new Dimension(294, 238));
        for (String weekday : new String[] {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"}) {
            JLabel label = new JLabel(weekday, SwingConstants.CENTER);
            label.setForeground(MUTED);
            days.add(label);
        }
        int offset = calendarMonth.atDay(1).getDayOfWeek().getValue() - 1;
        for (int cell = 0; cell < 42; cell++) {
            int day = cell - offset + 1;
            if (day < 1 || day > calendarMonth.lengthOfMonth()) {
                days.add(new JLabel());
            } else {
                LocalDate date = calendarMonth.atDay(day);
                boolean selected = date.equals(selectedDeadline);
                JButton button = selected ? new AccentButton(Integer.toString(day))
                        : new JButton(Integer.toString(day));
                button.setMargin(new Insets(0, 0, 0, 0));
                button.setForeground(selected ? Color.WHITE : TEXT);
                button.setBackground(Color.WHITE);
                button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                button.getAccessibleContext().setAccessibleName(date.format(DEADLINE_FORMAT));
                if (!selected) {
                    button.setBorder(BorderFactory.createLineBorder(
                            date.equals(LocalDate.now()) ? ACCENT : TILE_BORDER, 1, true));
                }
                button.addActionListener(event -> {
                    setSelectedDeadline(date);
                    calendarPopup.setVisible(false);
                });
                days.add(button);
            }
        }
        return days;
    }

    /**
     * Creates shortcuts for common deadlines and clearing the selected date.
     *
     * @return the calendar shortcut panel
     */
    private JPanel createCalendarShortcuts() {
        JPanel shortcuts = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        shortcuts.setOpaque(false);
        JButton today = new JButton("Today");
        today.addActionListener(event -> {
            setSelectedDeadline(LocalDate.now());
            calendarPopup.setVisible(false);
        });
        JButton none = new JButton("No deadline");
        none.addActionListener(event -> {
            setSelectedDeadline(null);
            calendarPopup.setVisible(false);
        });
        for (int daysAhead : new int[] {1, 7}) {
            JButton quick = new JButton(daysAhead == 1 ? "Tomorrow" : "Next week");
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

    /**
     * Applies shared input styling and registers focus-dependent border updates.
     *
     * @param input the text component to style
     */
    private void styleInput(JTextComponent input) {
        input.setFont(input.getFont().deriveFont(14f));
        input.setForeground(TEXT);
        input.setBackground(Color.WHITE);
        input.setCaretColor(TEXT);
        setInputBorder(input, false);
        input.addFocusListener(new FocusAdapter() {
            /** {@inheritDoc} */
            @Override
            public void focusGained(FocusEvent event) {
                if (input != descriptionArea) {
                    setInputBorder(input, true);
                }
            }
            /** {@inheritDoc} */
            @Override
            public void focusLost(FocusEvent event) {
                if (input != descriptionArea) {
                    setInputBorder(input, false);
                }
            }
        });
    }

    /**
     * Applies the input border appropriate to its focus state.
     *
     * @param input the text component whose border is updated
     * @param focused whether the component should use the focused border
     */
    private void setInputBorder(JTextComponent input, boolean focused) {
        input.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(focused ? ACCENT : TILE_BORDER, 1, true),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));
    }

    /**
     * Places a label and input in consecutive rows of a form section.
     *
     * @param panel the section using a grid bag layout
     * @param row the logical form row index
     * @param label the label associated with the input
     * @param input the component placed below the label
     */
    private void addFormRow(JPanel panel, int row, JLabel label, JComponent input) {
        label.setFont(label.getFont().deriveFont(Font.BOLD, 12f));
        label.setForeground(TEXT);
        label.setLabelFor(input);

        GridBagConstraints constraints = new GridBagConstraints();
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
        populateAssignees(java.util.Collections.emptyList());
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
        populateAssignees(members == null ? java.util.Collections.emptyList() : members);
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
        if (saving || !saveButton.isEnabled()) {
            return;
        }
        if (!validateTaskInput()) {
            return;
        }

        final LocalDate deadline = selectedDeadline;

        List<String> assignees = parseAssignees();
        EditTaskState state = editTaskViewModel.getState();

        state.setName(nameField.getText());
        state.setDescription(descriptionArea.getText());
        state.setDeadline(deadline);
        if (!isEditMode()) {
            state.setColour(DEFAULT_TASK_COLOUR);
        }
        state.setAssignees(assignees);
        state.setStatus(selectedStatus);
        state.setError("");

        errorLabel.setText("");

        lastSubmittedState = state;
        saving = true;
        refreshEditor();
        try {
            executeTaskOperation(state);
        } catch (IllegalArgumentException exception) {
            state.setError(exception.getMessage());
            errorLabel.setText(state.getError());
        } finally {
            saving = false;
            refreshEditor();
        }
    }

    /**
     * Checks editor context, member availability, task name, and controller wiring.
     * Displays the relevant error when a check fails.
     *
     * @return whether the form can be submitted
     */
    private boolean validateTaskInput() {
        if (username == null || username.isBlank()
                || boardId == null || boardId.isBlank()) {
            errorLabel.setText("No user or board selected.");
            return false;
        }

        if (!boardMembersLoaded) {
            errorLabel.setText("Board members have not been loaded.");
            return false;
        }

        if (nameField.getText().isBlank()) {
            errorLabel.setText("Enter a task name.");
            nameField.requestFocusInWindow();
            return false;
        }
        if ((isEditMode() && editTaskController == null)
                || (!isEditMode() && addTaskController == null)) {
            errorLabel.setText("This task operation is not connected.");
            return false;
        }
        return true;
    }

    /**
     * Delegates the submitted state to the add or edit task controller.
     *
     * @param state the task editor state to submit
     */
    private void executeTaskOperation(EditTaskState state) {
        if (isEditMode()) {
            editTaskController.execute(
                    username,
                    boardId,
                    state.getTaskId(),
                    state.getName(),
                    state.getDescription(),
                    state.getDeadline(),
                    state.getColour(),
                    state.getAssignees(),
                    state.getStatus());
        } else {
            addTaskController.execute(
                    username,
                    boardId,
                    state.getName(),
                    state.getDescription(),
                    state.getDeadline(),
                    state.getColour(),
                    state.getAssignees());
        }
    }

    /**
     * Returns the selected board member usernames.
     *
     * @return the list of selected usernames
     */
    private List<String> parseAssignees() {
        List<String> assignees = new ArrayList<>();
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
        String taskId = editTaskViewModel.getState().getTaskId();
        return taskId != null && !taskId.isBlank();
    }

    /**
     * Updates the Swing components to reflect the current editor state.
     */
    private void updateFields() {
        EditTaskState state = editTaskViewModel.getState();

        if (state == null) {
            return;
        }

        boolean openingTask = original == null
                || !java.util.Objects.equals(original.getTaskId(), state.getTaskId());
        boolean failedSave = saving && state == lastSubmittedState
                && state.getError() != null && !state.getError().isBlank();
        loadingFields = true;
        if (!failedSave) {
            original = copyState(state);
        }
        nameField.setText(state.getName());
        descriptionArea.setText(state.getDescription());

        setSelectedDeadline(state.getDeadline());

        selectAssignees(state.getAssignees());
        setSelectedStatus(state.getStatus());

        boolean editing = isEditMode();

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
            if (javax.swing.SwingUtilities.isEventDispatchThread()) {
                updateFields();
            } else {
                javax.swing.SwingUtilities.invokeLater(this::updateFields);
            }
        }
    }
}
