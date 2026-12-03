package view;

import interface_adapter.ViewManagerModel;
import java.awt.CardLayout;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.HashSet;
import java.util.Set;
import javax.swing.JComponent;
import javax.swing.JPanel;

/**
 * Switches which screen is showing. Every screen is added to one panel with a CardLayout,
 * and when a presenter sets a new view name on the ViewManagerModel, this shows that screen.
 */
public class ViewManager implements PropertyChangeListener {
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel views = new JPanel(cardLayout);
    private final Set<String> viewNames = new HashSet<>();
    private String currentViewName;

    /**
     * Creates the view manager and starts listening for screen changes.
     *
     * @param viewManagerModel the model presenters use to pick the active screen
     */
    public ViewManager(ViewManagerModel viewManagerModel) {
        viewManagerModel.addPropertyChangeListener(this);
    }

    /**
     * Adds a screen. The first screen added is the one showing at the start.
     *
     * @param view the screen
     * @param viewName the name presenters use to switch to it
     */
    public void addView(JComponent view, String viewName) {
        views.add(view, viewName);
        viewNames.add(viewName);
        if (currentViewName == null) {
            currentViewName = viewName;
        }
    }

    /**
     * Returns the panel that holds every screen, to put in the window.
     *
     * @return the panel with all the screens
     */
    public JPanel getViews() {
        return views;
    }

    /**
     * Returns the name of the screen that is showing.
     *
     * @return the current view name, or null if no screen was added yet
     */
    public String getCurrentViewName() {
        return currentViewName;
    }

    /**
     * Shows the screen the ViewManagerModel switched to. A null or unknown name is
     * ignored, so a typo in a presenter leaves the current screen up instead of crashing.
     *
     * @param evt the change event, whose new value is the view name
     */
    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        if (!"view".equals(evt.getPropertyName())) {
            return;
        }
        final Object newValue = evt.getNewValue();
        if (newValue instanceof String && viewNames.contains(newValue)) {
            currentViewName = (String) newValue;
            cardLayout.show(views, currentViewName);
        }
    }
}
