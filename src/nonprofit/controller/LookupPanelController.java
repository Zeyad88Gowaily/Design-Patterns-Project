package nonprofit.controller;

import java.util.List;

import nonprofit.model.LookupItem;
import nonprofit.service.LookupOperations;

// Controller linking the Lookups tab to LookupOperations (via proxy).
public class LookupPanelController {
    private final LookupOperations service;

    public LookupPanelController(LookupOperations service) {
        this.service = service;
    }

    public LookupItem add(String name, String category) {
        return service.add(name, category);
    }

    public boolean update(int id, String newName) {
        return service.update(id, newName);
    }

    public boolean delete(int id) {
        return service.delete(id);
    }

    public List<LookupItem> getByCategory(String category) {
        return service.getByCategory(category);
    }
}
