package interface_adapter;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

/**
 * Manages the currently active view in the application.
 * Uses {@link PropertyChangeSupport} to notify listeners (such as the main ViewManager)
 * whenever the active view changes.
 */
public class ViewManagerModel {
    // Name/identifier of the view currently displayed to the user
    private String activeViewName;

    // Helper object to manage and notify registered property change listeners
    private final PropertyChangeSupport support = new PropertyChangeSupport(this);

    /**
     * Gets the name of the currently active view.
     *
     * @return The active view's identifier name.
     */
    public String getActiveViewName() {
        return activeViewName;
    }

    /**
     * Sets the name of the active view.
     * Note: {@link #firePropertyChanged()} must be called afterward to notify listeners of the change.
     *
     * @param activeViewName The identifier name of the view to switch to.
     */
    public void setActiveViewName(String activeViewName) {
        this.activeViewName = activeViewName;
    }

    /**
     * Notifies all registered listeners that the active view has changed.
     */
    public void firePropertyChanged() {
        support.firePropertyChange("view", null, this.activeViewName);
    }

    /**
     * Registers a listener to be notified when the active view changes.
     *
     * @param listener The PropertyChangeListener to add.
     */
    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }
}