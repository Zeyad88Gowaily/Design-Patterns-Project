package nonprofit.service;

import java.util.List;
import nonprofit.model.LookupItem;

// Subject interface shared by LookupService and AdminLookupProxy.
public interface LookupOperations {
    List<LookupItem> getByCategory(String category);
    LookupItem add(String name, String category);
    boolean update(int id, String newName);
    boolean delete(int id);
}
