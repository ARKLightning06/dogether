package view;

import interface_adapter.login.LoginController;
import interface_adapter.login.LoginState;
import interface_adapter.login.LoginViewModel;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;
import java.awt.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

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

    public LoginView(LoginViewModel loginViewModel) {
        this.loginViewModel = loginViewModel;
        loginViewModel.addPropertyChangeListener(this);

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

        final JLabel subtitle = new JLabel("Log in to your boards");
        subtitle.setFont(Theme.getBodyFont(Font.PLAIN, 14f));
        subtitle.setForeground(Theme.MUTED);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        errorLabel.setFont(Theme.getBodyFont(Font.PLAIN, 12f));
        errorLabel.setForeground(Theme.ERROR);
        errorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        final JButton loginButton = new JButton("Log in");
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
        card.add(labeled("Username", usernameField));
        card.add(Box.createVerticalStrut(12));
        card.add(labeled("Password", passwordField));
        card.add(Box.createVerticalStrut(8));
        card.add(errorLabel);
        card.add(Box.createVerticalStrut(12));
        card.add(loginButton);
        card.add(Box.createVerticalStrut(8));
        card.add(signupLink);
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
        final LoginState state = loginViewModel.getState();
        if (!usernameField.getText().equals(state.getUsername())) {
            usernameField.setText(state.getUsername());
        }
        errorLabel.setText(state.getError() == null ? " " : state.getError());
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
