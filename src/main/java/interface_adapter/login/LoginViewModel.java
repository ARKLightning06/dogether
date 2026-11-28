package interface_adapter.login;

import interface_adapter.ViewModel;

import java.util.ArrayList;
import java.util.List;

public class LoginViewModel extends ViewModel<LoginState> {

    public LoginViewModel(){
        super(VIEW_NAME);
        setState(new LoginState());
    }

    private final List<LoginViewModelListener> listeners = new ArrayList<>();

    public static final String VIEW_NAME = "login";

    private LoginState state = new LoginState();

    public LoginState getState() {
        return this.state;
    }

    public void setState(LoginState state) {
        this.state = state;
    }

    public void addListener(LoginViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyStateChanged() {
        for (LoginViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
