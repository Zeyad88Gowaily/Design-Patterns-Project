package nonprofit.service;

import java.util.ArrayList;
import java.util.List;

import nonprofit.model.LookupItem;
import nonprofit.repository.DataStore;

// Service for reading and editing lookup table values.
public class LookupService implements LookupOperations {
    private DataStore db = DataStore.getInstance();

    public LookupItem add(String name, String category) {
        return db.lookups().add(new LookupItem(name, category.toUpperCase()));
    }

    public List<LookupItem> getByCategory(String category) {
        List<LookupItem> result = new ArrayList<LookupItem>();
        for (LookupItem item : db.lookups().getAll()) {
            if (item.getCategory().equalsIgnoreCase(category)) {
                result.add(item);
            }
        }
        return result;
    }

    public List<LookupItem> getAll() { return db.lookups().getAll(); }

    public boolean delete(int id) { return db.lookups().remove(id); }

    public LookupItem getById(int id) { return db.lookups().getById(id); }

    public boolean update(int id, String newName) {
        LookupItem item = db.lookups().getById(id);
        if (item == null) return false;
        item.setName(newName);
        return db.lookups().save(item);
    }

    public boolean exists(String name, String category) {
        for (LookupItem item : getByCategory(category)) {
            if (item.getName().equalsIgnoreCase(name)) return true;
        }
        return false;
    }
}
