package nonprofit.service;

import java.util.List;
import nonprofit.model.LookupItem;

// Protection Proxy allowing reads for all users and writes for admins only.
public final class AdminLookupProxy implements LookupOperations {
    private final LookupOperations delegate;
    private final boolean admin;

    public AdminLookupProxy(LookupOperations delegate, boolean admin) {
        this.delegate = delegate;
        this.admin = admin;
    }

    // Block non-admin accounts from modifying lookup tables.
    private void requireAdmin() {
        if (!admin) throw new SecurityException("Only admins can change lookup tables.");
    }

    @Override
    public List<LookupItem> getByCategory(String category) {
        return delegate.getByCategory(category);
    }

    @Override
    public LookupItem add(String name, String category) {
        requireAdmin();
        return delegate.add(name, category);
    }

    @Override
    public boolean update(int id, String newName) {
        requireAdmin();
        return delegate.update(id, newName);
    }

    @Override
    public boolean delete(int id) {
        requireAdmin();
        return delegate.delete(id);
    }
}
