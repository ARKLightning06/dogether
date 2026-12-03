package view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import interface_adapter.ViewManagerModel;
import javax.swing.JPanel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests that ViewManager shows the screen ViewManagerModel switches to.
 */
class ViewManagerTest {
    private ViewManagerModel model;
    private ViewManager manager;
    private JPanel login;
    private JPanel board;

    @BeforeEach
    void setUp() {
        model = new ViewManagerModel();
        manager = new ViewManager(model);
        login = new JPanel();
        board = new JPanel();
        manager.addView(login, "login");
        manager.addView(board, "board");
    }

    @Test
    void firstScreenAddedShowsAtTheStart() {
        assertEquals("login", manager.getCurrentViewName());
        assertTrue(login.isVisible());
        assertFalse(board.isVisible());
    }

    @Test
    void switchingTheModelShowsThatScreen() {
        model.setActiveViewName("board");
        model.firePropertyChanged();

        assertEquals("board", manager.getCurrentViewName());
        assertTrue(board.isVisible());
        assertFalse(login.isVisible());
    }

    @Test
    void unknownViewNameKeepsTheCurrentScreen() {
        model.setActiveViewName("nope");
        model.firePropertyChanged();

        assertEquals("login", manager.getCurrentViewName());
        assertTrue(login.isVisible());
    }

    @Test
    void nullViewNameKeepsTheCurrentScreen() {
        model.setActiveViewName(null);
        model.firePropertyChanged();

        assertEquals("login", manager.getCurrentViewName());
    }

    @Test
    void noScreensMeansNoCurrentView() {
        assertNull(new ViewManager(new ViewManagerModel()).getCurrentViewName());
    }

    @Test
    void allScreensGoInTheSamePanel() {
        assertEquals(2, manager.getViews().getComponentCount());
    }
}
