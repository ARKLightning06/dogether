package view;

import entity.Permission;
import interface_adapter.create_board.CreateBoardController;
import interface_adapter.create_board.CreateBoardState;
import interface_adapter.create_board.CreateBoardViewModel;

import javax.swing.*;
import java.awt.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.HashMap;
import java.util.Map;

/**
 * Swing view panel for creating a new board.
 * Allows the user to enter a board title, add invitees with specific permissions,
 * and submit the creation request via {@link CreateBoardController}.
 */
public class CreateBoardView extends JPanel implements PropertyChangeListener {
    // ViewModel and Controller following the Clean Architecture / MVVM pattern
    private final CreateBoardViewModel createBoardViewModel;
    private final CreateBoardController createBoardController;

    // Input fields and controls for board title and invitee management
    private final JTextField titleInputField = new JTextField(20);
    private final JTextField inviteeUsernameField = new JTextField(15);
    private final JComboBox<Permission> permissionComboBox = new JComboBox<>(Permission.values());
    private final DefaultListModel<String> inviteeListModel = new DefaultListModel<>();

    // Tracks staged invitees and their selected permissions before board submission
    private final Map<String, Permission> currentInvitees = new HashMap<>();

    // UI labels and action buttons
    private final JLabel errorLabel = new JLabel();
    private final JButton addInviteeButton = new JButton("Add Invitee");
    private final JButton createButton = new JButton("Create Board");

    // Username of the currently logged-in user who will own the board
    private String currentUsername;

    /**
     * Constructs a CreateBoardView panel, initializes all UI components and layout panels,
     * and attaches action listeners for adding invitees and creating the board.
     *
     * @param createBoardViewModel  The ViewModel holding the Create Board form state.
     * @param createBoardController The controller used to trigger board creation.
     */
    public CreateBoardView(CreateBoardViewModel createBoardViewModel,
                           CreateBoardController createBoardController) {
        this.createBoardViewModel = createBoardViewModel;
        this.createBoardController = createBoardController;
        this.createBoardViewModel.addPropertyChangeListener(this);

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        JLabel header = new JLabel("Create a New Board");
        header.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Board title input
        JPanel titlePanel = new JPanel();
        titlePanel.add(new JLabel("Board Title:"));
        titlePanel.add(titleInputField);

        // Invitee input
        JPanel invitePanel = new JPanel();
        invitePanel.add(new JLabel("Invite Username:"));
        invitePanel.add(inviteeUsernameField);
        invitePanel.add(permissionComboBox);
        invitePanel.add(addInviteeButton);

        // List of added invitees
        JList<String> inviteeDisplayList = new JList<>(inviteeListModel);
        JScrollPane listScrollPane = new JScrollPane(inviteeDisplayList);
        listScrollPane.setPreferredSize(new Dimension(300, 100));

        // Validation error display
        errorLabel.setForeground(Color.RED);
        errorLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Submit button
        JPanel actionPanel = new JPanel();
        actionPanel.add(createButton);

        // Stage an invitee with their selected permission when "Add Invitee" is clicked
        addInviteeButton.addActionListener(e -> {
            String username = inviteeUsernameField.getText().trim();
            Permission permission = (Permission) permissionComboBox.getSelectedItem();
            if (!username.isEmpty() && permission != null) {
                currentInvitees.put(username, permission);
                refreshInviteeList();
                inviteeUsernameField.setText("");
            }
        });

        // Delegate board creation to the controller when "Create Board" is clicked
        createButton.addActionListener(e -> {
            String title = titleInputField.getText();
            createBoardController.execute(
                    currentUsername,
                    title,
                    new HashMap<>(currentInvitees)
            );
        });

        // Assemble all sub-panels vertically into the main view
        add(header);
        add(titlePanel);
        add(invitePanel);
        add(listScrollPane);
        add(errorLabel);
        add(actionPanel);
    }

    /**
     * Sets the username of the currently logged-in user creating the board.
     *
     * @param currentUsername The active user's username.
     */
    public void setCurrentUsername(String currentUsername) {
        this.currentUsername = currentUsername;
    }

    /**
     * Synchronizes the visual {@link JList} model with the current map of staged invitees.
     */
    private void refreshInviteeList() {
        inviteeListModel.clear();
        for (Map.Entry<String, Permission> entry : currentInvitees.entrySet()) {
            inviteeListModel.addElement(entry.getKey() + " (" + entry.getValue() + ")");
        }
    }

    /**
     * Updates the UI whenever {@link CreateBoardViewModel} fires a property change event.
     * Displays validation/creation errors if non-empty, or resets/syncs the form fields otherwise.
     *
     * @param evt The property change event containing the updated {@link CreateBoardState}.
     */
    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        CreateBoardState state = (CreateBoardState) evt.getNewValue();
        // Check for both null and empty string so an empty error resets the form cleanly
        if (state.getError() != null && !state.getError().isEmpty()) {
            // Show error message without clearing user input
            errorLabel.setText(state.getError());
        } else {
            // Clear error and sync input fields with the updated state
            errorLabel.setText("");
            titleInputField.setText(state.getTitle());
            currentInvitees.clear();
            currentInvitees.putAll(state.getInvitees());
            refreshInviteeList();
        }
    }
}