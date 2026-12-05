package app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import data_access.InMemoryBoardDataAccessObject;
import data_access.InMemoryUserDataAccessObject;
import entity.UserFactory;
import interface_adapter.login.LoginViewModel;
import java.awt.Component;
import java.awt.Container;
import java.awt.GraphicsEnvironment;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import view.LoginView;

/**
 * Tests the construction and initial navigation of the application.
 *
 * <p>These tests require a graphical environment because AppBuilder
 * constructs Swing windows and dialogs.
 */
class AppBuilderTest {

    private InMemoryBoardDataAccessObject boards;
    private InMemoryUserDataAccessObject users;

    private AppBuilder builder;
    private JFrame frame;

    /**
     * Initializes the application builder before each test.
     */
    @BeforeEach
    void setUp() {
        assumeFalse(GraphicsEnvironment.isHeadless(), "Needs a screen.");
        boards = new InMemoryBoardDataAccessObject();
        users = new InMemoryUserDataAccessObject(boards);
        builder = new AppBuilder(boards, users, query -> List.of());
    }

    /**
     * Disposes the application window after each test.
     */
    @AfterEach
    void tearDown() {
        if (frame != null) {
            frame.dispose();
        }
    }

    /**
     * Tests that adding the board view returns the same builder.
     */
    @Test
    void addBoardViewReturnsBuilder() {
        assertSame(builder, builder.addBoardView());
    }

    /**
     * Tests that adding account views returns the same builder.
     */
    @Test
    void addAccountViewsReturnsBuilder() {
        assertSame(builder, builder.addAccountViews());
    }

    /**
     * Tests that building without registering screens fails.
     */
    @Test
    void buildingWithNoScreensFails() {
        assertThrows(IllegalStateException.class, builder::build);
    }

    /**
     * Tests that building without account views fails.
     */
    @Test
    void buildingWithoutAccountViewsFails() {
        builder.addBoardView();

        assertThrows(IllegalStateException.class, builder::build);
    }

    /**
     * Tests that building without the board view fails.
     */
    @Test
    void buildingWithoutBoardViewFails() {
        builder.addAccountViews();

        assertThrows(IllegalStateException.class, builder::build);
    }

    /**
     * Tests that the builder creates the application window.
     */
    @Test
    void buildsApplicationWindow() {
        frame = builder.addBoardView()
                .addAccountViews()
                .build();

        assertEquals("DoGether", frame.getTitle());
        assertTrue(frame.getContentPane().getComponentCount() > 0);
        assertEquals(JFrame.EXIT_ON_CLOSE,
                frame.getDefaultCloseOperation());
    }

    /**
     * Tests that building the application does not display the window.
     */
    @Test
    void buildingDoesNotShowWindow() {
        frame = builder.addBoardView()
                .addAccountViews()
                .build();

        assertFalse(frame.isVisible());
    }

    /**
     * Tests that the application initially displays the login screen.
     */
    @Test
    void applicationStartsAtLogin() {
        frame = builder.addBoardView()
                .addAccountViews()
                .build();

        boolean loginVisible = false;

        for (Component component : frame.getContentPane().getComponents()) {
            if (component instanceof LoginView && component.isVisible()) {
                loginVisible = true;
            }
        }

        assertTrue(loginVisible);
    }

    /** Verifies login uses the injected account DAO and reaches the dashboard. */
    @Test
    void loginUsesInjectedStorage() throws Exception {
        SwingUtilities.invokeAndWait(this::verifyLogin);
    }

    /** Exercises the login controls on the Swing event-dispatch thread. */
    private void verifyLogin() {
        users.save(new UserFactory().create("testuser", "testpassword"));
        frame = builder.addBoardView().addAccountViews().build();
        final LoginView login = findComponent(frame.getContentPane(), LoginView.class);
        findComponent(login, JTextField.class).setText("testuser");
        findComponent(login, JPasswordField.class).setText("testpassword");
        findLoginButton(login).doClick();
        assertEquals("testuser", users.getCurrentUsername());
        assertFalse(login.isVisible());
    }

    /** Finds the first descendant of the requested component type. */
    private static <T extends Component> T findComponent(Container root, Class<T> type) {
        for (Component child : root.getComponents()) {
            if (type.isInstance(child)
                    && (type != JTextField.class || !(child instanceof JPasswordField))) {
                return type.cast(child);
            }
            if (child instanceof Container) {
                final T found = findComponent((Container) child, type);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    /** Finds the login action rather than the signup navigation button. */
    private static JButton findLoginButton(Container root) {
        for (Component child : root.getComponents()) {
            if (child instanceof JButton
                    && LoginViewModel.LOGIN_BUTTON_LABEL.equals(((JButton) child).getText())) {
                return (JButton) child;
            }
            if (child instanceof Container) {
                final JButton found = findLoginButton((Container) child);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }
}
