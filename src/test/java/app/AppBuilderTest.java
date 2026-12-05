package app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import java.awt.Component;
import java.awt.GraphicsEnvironment;
import javax.swing.JFrame;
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

    private static final String DATABASE_URL = "https://example.invalid/";

    private AppBuilder builder;
    private JFrame frame;

    /**
     * Initializes the application builder before each test.
     */
    @BeforeEach
    void setUp() {
        assumeFalse(GraphicsEnvironment.isHeadless(), "Needs a screen.");
        builder = new AppBuilder(DATABASE_URL);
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
}