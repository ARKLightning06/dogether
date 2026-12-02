package view;

import interface_adapter.signup.SignupController;
import interface_adapter.signup.SignupState;
import interface_adapter.signup.SignupViewModel;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;
import java.awt.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

/**
 * The Signup View
 */
public class SignupView extends JPanel implements PropertyChangeListener {

    private final SignupViewModel signupViewModel;
    private SignupController signupController;

    private final JTextField usernameField = new JTextField(20);
    private final JPasswordField passwordField = new JPasswordField(20);
    private final JPasswordField repeatField = new JPasswordField(20);
    private final JLabel errorLabel = new JLabel(" ");

    public SignupView(SignupViewModel signupViewModel) {
        this.signupViewModel = signupViewModel;
        signupViewModel.addPropertyChangeListener(this);

        setBackground(Theme.BACKGROUND);
        setLayout(new GridBagLayout());
        add(buildCard());
    }

    private JPanel buildCard() {
        final JPanel card = createCard();

        final JLabel title = new JLabel("DoGether");
        title.setFont(Theme.getTitleFont(40f));
        title.setForeground(Theme.TEXT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        final JLabel subtitle = new JLabel("Create your account");
        subtitle.setFont(Theme.getBodyFont(Font.PLAIN, 14f));
        subtitle.setForeground(Theme.MUTED);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        errorLabel.setFont(Theme.getBodyFont(Font.PLAIN, 12f));
        errorLabel.setForeground(Theme.ERROR);
        errorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        final JButton signupButton = new JButton(SignupViewModel.SIGNUP_BUTTON_LABEL);
        signupButton.setFont(Theme.getBodyFont(Font.BOLD, 14f));
        signupButton.setBackground(Theme.TEXT);
        signupButton.setForeground(Color.WHITE);
        signupButton.setOpaque(true);
        signupButton.setBorderPainted(false);
        signupButton.setFocusPainted(false);
        signupButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        signupButton.addActionListener(e -> {
            signupController.execute(
                    usernameField.getText(),
                    new String(passwordField.getPassword()),
                    new String(repeatField.getPassword()));
        });

        final JButton loginLink = new JButton("Already have an account? " + SignupViewModel.LOGIN_BUTTON_LABEL);
        loginLink.setFont(Theme.getBodyFont(Font.PLAIN, 13f));
        loginLink.setForeground(Theme.MUTED);
        loginLink.setBorderPainted(false);
        loginLink.setContentAreaFilled(false);
        loginLink.setFocusPainted(false);
        loginLink.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginLink.addActionListener(e -> signupController.switchToLoginView());

        card.add(title);
        card.add(subtitle);
        card.add(Box.createVerticalStrut(24));
        card.add(labeled(SignupViewModel.USERNAME_LABEL, usernameField));
        card.add(Box.createVerticalStrut(12));
        card.add(labeled(SignupViewModel.PASSWORD_LABEL, passwordField));
        card.add(Box.createVerticalStrut(12));
        card.add(labeled(SignupViewModel.REPEAT_PASSWORD_LABEL, repeatField));
        card.add(Box.createVerticalStrut(8));
        card.add(errorLabel);
        card.add(Box.createVerticalStrut(12));
        card.add(signupButton);
        card.add(Box.createVerticalStrut(8));
        card.add(loginLink);
        return card;
    }

    @NotNull
    private JPanel createCard() {
        final JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                final Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.WHITEBOARD);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 28, 28);
                g2.setColor(Theme.FRAME);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 28, 28);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(36, 44, 36, 44));
        return card;
    }

    private JPanel labeled(String text, JComponent field) {
        final JPanel row = new JPanel();
        row.setOpaque(false);
        row.setLayout(new BoxLayout(row, BoxLayout.Y_AXIS));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        final JLabel label = new JLabel(text);
        label.setFont(Theme.getBodyFont(Font.PLAIN, 12f));
        label.setForeground(Theme.MUTED);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        field.setFont(Theme.getBodyFont(Font.PLAIN, 14f));
        field.setForeground(Theme.TEXT);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.FRAME),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);

        row.add(label);
        row.add(Box.createVerticalStrut(4));
        row.add(field);
        return row;
    }

    public void propertyChange(PropertyChangeEvent evt) {
        final SignupState state = signupViewModel.getState();
        errorLabel.setText(state.getError() == null ? " " : state.getError());
    }

    public String getViewName() {
        return SignupViewModel.VIEW_NAME;
    }

    public void setSignupController(SignupController signupController) {
        this.signupController = signupController;
    }
}