package view;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import interface_adapter.signup.SignupController;
import interface_adapter.signup.SignupState;
import interface_adapter.signup.SignupViewModel;

/**
 * The Signup View.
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
        final JPanel card = Theme.createCard();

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
        card.add(Theme.labeled(SignupViewModel.USERNAME_LABEL, usernameField));
        card.add(Box.createVerticalStrut(12));
        card.add(Theme.labeled(SignupViewModel.PASSWORD_LABEL, passwordField));
        card.add(Box.createVerticalStrut(12));
        card.add(Theme.labeled(SignupViewModel.REPEAT_PASSWORD_LABEL, repeatField));
        card.add(Box.createVerticalStrut(8));
        card.add(errorLabel);
        card.add(Box.createVerticalStrut(12));
        card.add(signupButton);
        card.add(Box.createVerticalStrut(8));
        card.add(loginLink);
        return card;
    }

    @Override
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
