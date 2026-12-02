package interface_adapter.dashboard;

import interface_adapter.ViewModel;

/**
 * ViewModel for the Dashboard view.
 */
public class DashboardViewModel extends ViewModel<DashboardState> {
    public static final String VIEW_NAME = "Dashboard";

    /**
     * Constructs a DashboardViewModel with its designated view name
     * and initializes it.
     */
    public DashboardViewModel() {
        super(VIEW_NAME);
        setState(new DashboardState());
    }

}
