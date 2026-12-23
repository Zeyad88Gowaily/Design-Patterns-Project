package nonprofit.controller;

import java.util.List;
import java.util.Map;

import nonprofit.facade.DashboardFacade;
import nonprofit.model.Donation;
import nonprofit.model.Event;

// Controller linking the Dashboard tab to DashboardFacade.
public class DashboardPanelController {
    private final DashboardFacade facade;

    public DashboardPanelController(DashboardFacade facade) {
        this.facade = facade;
    }

    public Map<String, String> getStats() {
        return facade.getStats();
    }

    public List<Donation> getRecentDonations(int limit) {
        return facade.getRecentDonations(limit);
    }

    public List<Event> getEvents() {
        return facade.getEvents();
    }
}
