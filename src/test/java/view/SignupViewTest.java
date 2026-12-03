package view;

import interface_adapter.signup.SignupController;
import interface_adapter.signup.SignupViewModel;
import org.junit.jupiter.api.Test;
import use_case.signup.SignupInputBoundary;
import use_case.signup.SignupInputData;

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

class SignupViewTest {

    private boolean switchedToLogin;
    private String executedUsername;

    private SignupView buildView(SignupViewModel viewModel) {
        final SignupInputBoundary fakeInteractor = new SignupInputBoundary() {
            @Override
            public void execute(SignupInputData signupInputData) {
                executedUsername = signupInputData.getUsername();
            }

            @Override
            public void switchToLoginView() {
                switchedToLogin = true;
            }
        };
        final SignupView view = new SignupView(viewModel);
        view.setSignupController(new SignupController(fakeInteractor));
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
    void viewNameIsSignup() {
        assertEquals(SignupViewModel.VIEW_NAME, buildView(new SignupViewModel()).getViewName());
    }

    @Test
    void clickingLoginLinkSwitchesToLoginView() {
        final SignupView view = buildView(new SignupViewModel());
        for (JButton button : findAll(view, JButton.class)) {
            if (button.getText().startsWith("Already have an account")) {
                button.doClick();
            }
        }
        assertTrue(switchedToLogin);
    }

    @Test
    void clickingSignupSendsTheTypedUsername() {
        final SignupView view = buildView(new SignupViewModel());
        for (JTextField field : findAll(view, JTextField.class)) {
            if (!(field instanceof JPasswordField)) {
                field.setText("ehinomen");
            }
        }
        for (JButton button : findAll(view, JButton.class)) {
            if (SignupViewModel.SIGNUP_BUTTON_LABEL.equals(button.getText())) {
                button.doClick();
            }
        }
        assertEquals("ehinomen", executedUsername);
    }

    @Test
    void errorShowsWhenStateChanges() {
        final SignupViewModel viewModel = new SignupViewModel();
        final SignupView view = buildView(viewModel);

        viewModel.getState().setError("Passwords do not match.");
        viewModel.firePropertyChanged();

        boolean shown = false;
        for (JLabel label : findAll(view, JLabel.class)) {
            if ("Passwords do not match.".equals(label.getText())) {
                shown = true;
            }
        }
        assertTrue(shown);
    }
}
