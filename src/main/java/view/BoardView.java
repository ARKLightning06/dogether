package view;

import interface_adapter.board.BoardState;
import interface_adapter.board.BoardViewModel;

import javax.swing.*;
import java.awt.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

/**
 * Swing view panel for displaying an active board.
 * Listens for state updates in {@link BoardViewModel} and refreshes the board header UI accordingly.
 */
public class BoardView extends JPanel implements PropertyChangeListener {
    // ViewModel supplying the current board's title, ID, and error state
    private final BoardViewModel boardViewModel;

    // UI labels for displaying the board title, board ID, and any error messages
    private final JLabel titleLabel = new JLabel("Board Title");
    private final JLabel boardIdLabel = new JLabel("Board ID: ");
    private final JLabel errorLabel = new JLabel();

    /**
     * Constructs a BoardView panel, registers it as a listener on the ViewModel,
     * and initializes the header layout.
     *
     * @param boardViewModel The ViewModel managing the board view's state.
     */
    public BoardView(BoardViewModel boardViewModel) {
        this.boardViewModel = boardViewModel;
        this.boardViewModel.addPropertyChangeListener(this);

        setLayout(new BorderLayout());

        // Create a vertically stacked panel for the board title, ID, and error display
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));

        // Style and center-align the header labels
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        boardIdLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        errorLabel.setForeground(Color.RED);
        errorLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Assemble header components and place them at the top of the panel
        headerPanel.add(titleLabel);
        headerPanel.add(boardIdLabel);
        headerPanel.add(errorLabel);

        add(headerPanel, BorderLayout.NORTH);
    }

    /**
     * Responds to state changes in {@link BoardViewModel} by updating the UI labels.
     * Displays an error message if non-empty, or updates the board title and ID otherwise.
     *
     * @param evt The property change event containing the updated {@link BoardState}.
     */
    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        BoardState state = (BoardState) evt.getNewValue();
        // Check for both null and empty string since BoardState defaults/resets error to ""
        if (state.getError() != null && !state.getError().isEmpty()) {
            // Display the error message if one occurred
            errorLabel.setText(state.getError());
        } else {
            // Clear any previous error and populate the board details
            errorLabel.setText("");
            titleLabel.setText(state.getTitle() != null ? state.getTitle() : "Board Title");
            boardIdLabel.setText("Board ID: " + (state.getBoardId() != null ? state.getBoardId() : ""));
        }
    }
}