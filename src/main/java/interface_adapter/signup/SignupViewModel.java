package interface_adapter.signup;

import interface_adapter.ViewModel;

import java.util.ArrayList;
import java.util.List;

public class SignupViewModel extends ViewModel<SignupState> {

    public SignupViewModel() {
        super(VIEW_NAME);
        setState(new SignupState());
    }

    public static final String TITLE_LABEL = "Signup Page";
    public static final String USERNAME_LABEL = "Choose a username";
    public static final String PASSWORD_LABEL = "Choose a password";
    public static final String REPEAT_PASSWORD_LABEL = "Re-enter your password";

    public static final String SIGNUP_BUTTON_LABEL = "Signup";
    public static final String CANCEL_BUTTON_LABEL = "Cancel";

    public static final String LOGIN_BUTTON_LABEL = "Login";

    private final List<SignupViewModelListener> listeners = new ArrayList<>();

    public static final String VIEW_NAME = "signup";

    private SignupState state = new SignupState();

    public SignupState getState() {
        return this.state;
    }

    public void setState(SignupState state) {
        this.state = state;
    }

    public void addListener(SignupViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyStateChanged() {
        for (SignupViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}

