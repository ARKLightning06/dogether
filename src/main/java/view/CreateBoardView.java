package view;

import entity.Permission;
import interface_adapter.create_board.CreateBoardController;
import interface_adapter.create_board.CreateBoardState;
import interface_adapter.create_board.CreateBoardViewModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.plaf.basic.BasicScrollBarUI;

/**
 * View for creating a new board and inviting collaborators with specific permissions.
 * Uses the shared colours and typography defined in {@link Theme}.
 */
public class CreateBoardView extends JPanel implements PropertyChangeListener {
    private static final int CARD_ARC = 18;
    private static final int PILL_ARC = 12;
    private static final int OUTER_PADDING = 24;
    private static final int CARD_PADDING = 20;
    private static final int INVITE_LIST_HEIGHT = 125;

    private final CreateBoardViewModel viewModel;
    private final CreateBoardController controller;

    private final JTextField titleField = new HintTextField("Enter a board title, like Sprint Plan");
    private final JTextField inviteeField = new HintTextField("Username to invite");
    private final JPanel inviteeRowsPanel = new JPanel();
    private final JLabel errorLabel = new JLabel(" ");

    private final JButton viewToggle = new JButton("View");
    private final JButton editToggle = new JButton("Edit");
    private Permission selectedPermission = Permission.EDIT;

    private final Map<String, Permission> invitees = new LinkedHashMap<>();
    private String currentUsername = "";

    /**
     * Constructs the Create Board view and listens to its view model.
     *
     * @param viewModel the view model holding the form state and validation errors
     * @param controller the controller executing the Create Board use case
     */
    public CreateBoardView(CreateBoardViewModel viewModel, CreateBoardController controller) {
        this.viewModel = viewModel;
        this.controller = controller;
        this.viewModel.addPropertyChangeListener(this);

        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(
                OUTER_PADDING, OUTER_PADDING, OUTER_PADDING, OUTER_PADDING));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildFormCard(), BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);
        refreshInviteeList();
    }

    /**
     * Sets the username of the currently logged-in user who will own the board.
     *
     * @param currentUsername the logged-in user's username
     */
    public void setCurrentUsername(String currentUsername) {
        this.currentUsername = currentUsername;
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        final CreateBoardState state = viewModel.getState();
        final String error = state.getError();
        if (error != null && !error.isEmpty()) {
            errorLabel.setText(error);
        } else {
            errorLabel.setText(" ");
            resetForm();
        }
    }

    private JPanel buildHeader() {
        final JLabel title = new JLabel("Create a New Board");
        title.setFont(Theme.getTitleFont(24f));
        title.setForeground(Theme.TEXT);

        final JLabel subtitle = new JLabel("Give your board a name and invite teammates to collaborate.");
        subtitle.setFont(Theme.getBodyFont(Font.PLAIN, 12f));
        subtitle.setForeground(Theme.MUTED);

        final JPanel header = new JPanel(new BorderLayout(0, 4));
        header.setOpaque(false);
        header.add(title, BorderLayout.NORTH);
        header.add(subtitle, BorderLayout.SOUTH);
        return header;
    }

    private JPanel buildFormCard() {
        final JPanel card = new RoundedCardPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(
                CARD_PADDING, CARD_PADDING, CARD_PADDING, CARD_PADDING));

        card.add(buildSectionLabel("Board title"));
        card.add(Box.createVerticalStrut(6));
        styleTextField(titleField);
        card.add(titleField);

        card.add(Box.createVerticalStrut(16));
        card.add(buildSectionLabel("Invite members (optional)"));
        card.add(Box.createVerticalStrut(6));
        card.add(buildInviteInputRow());

        card.add(Box.createVerticalStrut(10));
        card.add(buildInviteeListScroll());

        card.add(Box.createVerticalStrut(8));
        errorLabel.setForeground(Theme.ERROR);
        errorLabel.setFont(Theme.getBodyFont(Font.PLAIN, 12f));
        errorLabel.setAlignmentX(LEFT_ALIGNMENT);
        card.add(errorLabel);

        return card;
    }

    private JPanel buildInviteInputRow() {
        styleTextField(inviteeField);
        inviteeField.addActionListener(event -> handleAddInvitee());

        final JButton addButton = createSecondaryButton("Add");
        addButton.addActionListener(event -> handleAddInvitee());

        final JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        controls.setOpaque(false);
        controls.add(buildPermissionToggle());
        controls.add(addButton);

        final JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        row.setAlignmentX(LEFT_ALIGNMENT);
        row.add(inviteeField, BorderLayout.CENTER);
        row.add(controls, BorderLayout.EAST);
        return row;
    }

    private JPanel buildPermissionToggle() {
        final JPanel toggleGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 2));
        toggleGroup.setBackground(Theme.BACKGROUND);
        toggleGroup.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.FRAME, 1, true),
                BorderFactory.createEmptyBorder(1, 2, 1, 2)));

        styleToggleButton(viewToggle, Permission.VIEW);
        styleToggleButton(editToggle, Permission.EDIT);
        updatePermissionToggleStyles();

        toggleGroup.add(viewToggle);
        toggleGroup.add(editToggle);
        return toggleGroup;
    }

    private void styleToggleButton(JButton button, Permission permission) {
        button.setFont(Theme.getBodyFont(Font.BOLD, 12f));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setBorder(BorderFactory.createEmptyBorder(5, 11, 5, 11));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.addActionListener(event -> {
            selectedPermission = permission;
            updatePermissionToggleStyles();
        });
    }

    private void updatePermissionToggleStyles() {
        applyToggleState(viewToggle, selectedPermission == Permission.VIEW);
        applyToggleState(editToggle, selectedPermission == Permission.EDIT);
    }

    private void applyToggleState(JButton button, boolean active) {
        if (active) {
            button.setBackground(Theme.MINT);
            button.setForeground(Theme.TEXT);
        } else {
            button.setBackground(Theme.BACKGROUND);
            button.setForeground(Theme.MUTED);
        }
    }

    private JScrollPane buildInviteeListScroll() {
        inviteeRowsPanel.setLayout(new BoxLayout(inviteeRowsPanel, BoxLayout.Y_AXIS));
        inviteeRowsPanel.setBackground(Theme.BACKGROUND);
        inviteeRowsPanel.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));

        final JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(Theme.BACKGROUND);
        wrapper.add(inviteeRowsPanel, BorderLayout.NORTH);

        final JScrollPane scroll = new JScrollPane(wrapper);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.FRAME, 1, true));
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getViewport().setBackground(Theme.BACKGROUND);
        scroll.getVerticalScrollBar().setUnitIncrement(12);
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(8, 0));
        scroll.getVerticalScrollBar().setUI(new SlimScrollBarUI());
        scroll.setPreferredSize(new Dimension(0, INVITE_LIST_HEIGHT));
        scroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, INVITE_LIST_HEIGHT));
        scroll.setAlignmentX(LEFT_ALIGNMENT);
        return scroll;
    }

    private JPanel buildFooter() {
        final JButton clearButton = createSecondaryButton("Clear");
        clearButton.addActionListener(event -> resetForm());

        final JButton createButton = createPrimaryButton("Create Board");
        createButton.addActionListener(event -> handleCreateBoard());

        final JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        footer.setOpaque(false);
        footer.add(clearButton);
        footer.add(createButton);
        return footer;
    }

    private JLabel buildSectionLabel(String text) {
        final JLabel label = new JLabel(text);
        label.setFont(Theme.getBodyFont(Font.BOLD, 13f));
        label.setForeground(Theme.TEXT);
        label.setAlignmentX(LEFT_ALIGNMENT);
        return label;
    }

    private void styleTextField(JTextField field) {
        final Border inputBorder = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.FRAME, 1, true),
                BorderFactory.createEmptyBorder(8, 10, 8, 10));
        field.setFont(Theme.getBodyFont(Font.PLAIN, 14f));
        field.setForeground(Theme.TEXT);
        field.setBackground(Theme.WHITEBOARD);
        field.setBorder(inputBorder);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        field.setAlignmentX(LEFT_ALIGNMENT);
    }

    private JButton createPrimaryButton(String text) {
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

    private JButton createSecondaryButton(String text) {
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

    private void handleAddInvitee() {
        final String username = inviteeField.getText().trim();
        if (username.isEmpty()) {
            errorLabel.setText("Enter a username to invite.");
            return;
        }
        invitees.put(username, selectedPermission);
        refreshInviteeList();
        inviteeField.setText("");
        errorLabel.setText(" ");
    }

    private void handleRemoveInvitee(String username) {
        invitees.remove(username);
        refreshInviteeList();
    }

    private void handleCreateBoard() {
        controller.execute(currentUsername, titleField.getText(), new LinkedHashMap<>(invitees));
    }

    private void resetForm() {
        titleField.setText("");
        inviteeField.setText("");
        selectedPermission = Permission.EDIT;
        updatePermissionToggleStyles();
        invitees.clear();
        refreshInviteeList();
        errorLabel.setText(" ");
    }

    private void refreshInviteeList() {
        inviteeRowsPanel.removeAll();
        if (invitees.isEmpty()) {
            final JLabel empty = new JLabel("No members added yet.");
            empty.setFont(Theme.getBodyFont(Font.PLAIN, 12f));
            empty.setForeground(Theme.MUTED);
            empty.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
            inviteeRowsPanel.add(empty);
        } else {
            boolean first = true;
            for (Map.Entry<String, Permission> entry : invitees.entrySet()) {
                if (!first) {
                    inviteeRowsPanel.add(Box.createVerticalStrut(6));
                }
                inviteeRowsPanel.add(buildInviteeRow(entry.getKey(), entry.getValue()));
                first = false;
            }
        }
        inviteeRowsPanel.revalidate();
        inviteeRowsPanel.repaint();
    }

    private JPanel buildInviteeRow(String username, Permission permission) {
        final JLabel nameLabel = new JLabel(username);
        nameLabel.setFont(Theme.getBodyFont(Font.BOLD, 13f));
        nameLabel.setForeground(Theme.TEXT);

        final String badgeText = permission == Permission.EDIT ? "Edit" : "View";
        final Color badgeColor = permission == Permission.EDIT ? Theme.MINT : Theme.LAVENDER;
        final JLabel permBadge = new JLabel(badgeText);
        permBadge.setFont(Theme.getBodyFont(Font.BOLD, 11f));
        permBadge.setForeground(Theme.TEXT);
        permBadge.setBackground(badgeColor);
        permBadge.setOpaque(true);
        permBadge.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));

        final JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);
        left.add(nameLabel);
        left.add(permBadge);

        final JButton removeButton = createRemoveButton(username);

        final JPanel row = new InviteeRowPanel();
        row.setLayout(new BorderLayout(8, 0));
        row.setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 6));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        row.setAlignmentX(LEFT_ALIGNMENT);
        row.add(left, BorderLayout.CENTER);
        row.add(removeButton, BorderLayout.EAST);
        return row;
    }

    private JButton createRemoveButton(String username) {
        final JButton removeButton = new JButton("×");
        removeButton.setFont(Theme.getBodyFont(Font.BOLD, 15f));
        removeButton.setForeground(Theme.MUTED);
        removeButton.setBackground(Theme.WHITEBOARD);
        removeButton.setOpaque(true);
        removeButton.setFocusPainted(false);
        removeButton.setBorderPainted(false);
        removeButton.setMargin(new Insets(0, 0, 0, 0));
        removeButton.setBorder(BorderFactory.createEmptyBorder());
        removeButton.setHorizontalAlignment(SwingConstants.CENTER);
        removeButton.setPreferredSize(new Dimension(24, 24));
        removeButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        removeButton.setToolTipText("Remove " + username);
        removeButton.addActionListener(event -> handleRemoveInvitee(username));
        removeButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent event) {
                removeButton.setBackground(Theme.PINK);
                removeButton.setForeground(Theme.TEXT);
            }

            @Override
            public void mouseExited(MouseEvent event) {
                removeButton.setBackground(Theme.WHITEBOARD);
                removeButton.setForeground(Theme.MUTED);
            }
        });
        return removeButton;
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
     * Rounded white chip for a single added invitee row.
     */
    private static final class InviteeRowPanel extends JPanel {
        private InviteeRowPanel() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            final Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(Theme.WHITEBOARD);
            g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, PILL_ARC, PILL_ARC);
            g.setColor(Theme.FRAME);
            g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, PILL_ARC, PILL_ARC);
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

    /**
     * A text field that shows grey hint text while it is empty.
     */
    private static final class HintTextField extends JTextField {
        private final String hint;

        private HintTextField(String hint) {
            this.hint = hint;
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            if (getText().isEmpty()) {
                final Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                        RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g.setColor(Theme.MUTED);
                g.setFont(getFont());
                final int baseline = (getHeight() + g.getFontMetrics().getAscent()
                        - g.getFontMetrics().getDescent()) / 2;
                g.drawString(hint, getInsets().left, baseline);
                g.dispose();
            }
        }
    }
}
