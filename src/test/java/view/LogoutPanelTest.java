package view;

import org.junit.jupiter.api.Test;

import javax.swing.JButton;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LogoutPanelTest {

    private boolean loggedOut;

    @Test
    void clickingTheButtonRunsTheLogoutAction() {
        final LogoutPanel panel = new LogoutPanel(() -> loggedOut = true);
        final JButton button = (JButton) panel.getComponent(0);

        button.doClick();

        assertTrue(loggedOut);
    }

    @Test
    void buttonSaysLogOut() {
        final LogoutPanel panel = new LogoutPanel(() -> { });
        final JButton button = (JButton) panel.getComponent(0);

        assertEquals("Log out", button.getText());
    }
}
