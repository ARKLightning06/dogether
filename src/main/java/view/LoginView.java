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

import interface_adapter.login.LoginController;
import interface_adapter.login.LoginState;
import interface_adapter.login.LoginViewModel;

/**
 * The Login View.
 */
public class LoginView extends JPanel implements PropertyChangeListener {

    private final LoginViewModel loginViewModel;
    private LoginController loginController;
    private Runnable goToSignup = () -> { };

    private final JTextField usernameField = new JTextField(20);
    private final JPasswordField passwordField = new JPasswordField(20);
    private final JLabel errorLabel = new JLabel(" ");

    /**
     * The Login View constructor
     * @param loginViewModel the Login View Model for the Login View
     */

    public LoginView(LoginViewModel loginViewModel) {
        this.loginViewModel = loginViewModel;
        loginViewModel.addPropertyChangeListener(this);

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

        final JLabel subtitle = new JLabel("Log in to your boards");
        subtitle.setFont(Theme.getBodyFont(Font.PLAIN, 14f));
        subtitle.setForeground(Theme.MUTED);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        errorLabel.setFont(Theme.getBodyFont(Font.PLAIN, 12f));
        errorLabel.setForeground(Theme.ERROR);
        errorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        final JButton loginButton = new JButton(LoginViewModel.LOGIN_BUTTON_LABEL);
        loginButton.setFont(Theme.getBodyFont(Font.BOLD, 14f));
        loginButton.setBackground(Theme.TEXT);
        loginButton.setForeground(Color.WHITE);
        loginButton.setOpaque(true);
        loginButton.setBorderPainted(false);
        loginButton.setFocusPainted(false);
        loginButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginButton.addActionListener(e -> {
            loginController.execute(
                    usernameField.getText(),
                    new String(passwordField.getPassword()));
        });

        final JButton signupLink = new JButton("No account? Sign up");
        signupLink.setFont(Theme.getBodyFont(Font.PLAIN, 13f));
        signupLink.setForeground(Theme.MUTED);
        signupLink.setBorderPainted(false);
        signupLink.setContentAreaFilled(false);
        signupLink.setFocusPainted(false);
        signupLink.setAlignmentX(Component.LEFT_ALIGNMENT);
        signupLink.addActionListener(e -> goToSignup.run());

        card.add(title);
        card.add(subtitle);
        card.add(Box.createVerticalStrut(24));
        card.add(Theme.labeled(LoginViewModel.USERNAME_LABEL, usernameField));
        card.add(Box.createVerticalStrut(12));
        card.add(Theme.labeled(LoginViewModel.PASSWORD_LABEL, passwordField));
        card.add(Box.createVerticalStrut(8));
        card.add(errorLabel);
        card.add(Box.createVerticalStrut(12));
        card.add(loginButton);
        card.add(Box.createVerticalStrut(8));
        card.add(signupLink);
        return card;
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        final LoginState state = loginViewModel.getState();
        if (!usernameField.getText().equals(state.getUsername())) {
            usernameField.setText(state.getUsername());
        }

        final String error = state.getError();
        final boolean hasError = error != null && !error.isEmpty();
        errorLabel.setText(error == null ? " " : error);
        if (hasError) {
            passwordField.setText("");
        }
    }

    public String getViewName() {
        return LoginViewModel.VIEW_NAME;
    }

    public void setLoginController(LoginController loginController) {
        this.loginController = loginController;
    }

    public void setGoToSignup(Runnable goToSignup) {
        this.goToSignup = goToSignup;
    }
}
