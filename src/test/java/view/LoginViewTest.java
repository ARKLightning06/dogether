package view;

import interface_adapter.login.LoginController;
import interface_adapter.login.LoginViewModel;
import org.junit.jupiter.api.Test;
import use_case.login.LoginInputBoundary;
import use_case.login.LoginInputData;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoginViewTest {

    private boolean wentToSignup;
    private String executedUsername;
    private String executedPassword;

    private LoginView buildView(LoginViewModel viewModel) {
        final LoginInputBoundary fakeInteractor = new LoginInputBoundary() {
            @Override
            public void execute(LoginInputData loginInputData) {
                executedUsername = loginInputData.getUsername();
                executedPassword = loginInputData.getPassword();
            }
        };
        final LoginView view = new LoginView(viewModel);
        view.setLoginController(new LoginController(fakeInteractor));
        view.setGoToSignup(() -> wentToSignup = true);
        return view;
    }

    private <T extends Component> List<T> findAll(Container root, Class<T> type) {
        final List<T> found = new ArrayList<>();
        for (Component child : root.getComponents()) {
            if (type.isInstance(child)) {
                found.add(type.cast(child));
            }
            if (child instanceof Container) {
                found.addAll(findAll((Container) child, type));
            }
        }
        return found;
    }

    @Test
    void viewNameIsLogin() {
        assertEquals(LoginViewModel.VIEW_NAME, buildView(new LoginViewModel()).getViewName());
    }

    @Test
    void clickingSignupLinkRunsTheCallback() {
        final LoginView view = buildView(new LoginViewModel());
        for (JButton button : findAll(view, JButton.class)) {
            if (button.getText().startsWith("No account")) {
                button.doClick();
            }
        }
        assertTrue(wentToSignup);
    }

    @Test
    void clickingLoginSendsTheTypedUsernameAndPassword() {
        final LoginView view = buildView(new LoginViewModel());
        for (JTextField field : findAll(view, JTextField.class)) {
            if (!(field instanceof JPasswordField)) {
                field.setText("ehinomen");
            }
        }
        for (JPasswordField field : findAll(view, JPasswordField.class)) {
            field.setText("12345");
        }
        for (JButton button : findAll(view, JButton.class)) {
            if ("Log in".equals(button.getText())) {
                button.doClick();
            }
        }
        assertEquals("ehinomen", executedUsername);
        assertEquals("12345", executedPassword);
    }

    @Test
    void errorShowsWhenStateChanges() {
        final LoginViewModel viewModel = new LoginViewModel();
        final LoginView view = buildView(viewModel);

        viewModel.getState().setError("Incorrect password.");
        viewModel.firePropertyChanged();

        boolean shown = false;
        for (JLabel label : findAll(view, JLabel.class)) {
            if ("Incorrect password.".equals(label.getText())) {
                shown = true;
            }
        }
        assertTrue(shown);
    }

    @Test
    void usernameBoxFillsFromState() {
        final LoginViewModel viewModel = new LoginViewModel();
        final LoginView view = buildView(viewModel);

        viewModel.getState().setUsername("ehinomen");
        viewModel.firePropertyChanged();

        String shown = "";
        for (JTextField field : findAll(view, JTextField.class)) {
            if (!(field instanceof JPasswordField)) {
                shown = field.getText();
            }
        }
        assertEquals("ehinomen", shown);
    }
}
