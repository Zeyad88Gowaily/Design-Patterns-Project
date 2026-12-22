package nonprofit.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import nonprofit.model.LookupItem;

class AdminLookupProxyTest {
    private final List<String> writes = new ArrayList<>();
    private final LookupOperations delegate = new LookupOperations() {
        public LookupItem add(String name, String category) {
            writes.add("add");
            return new LookupItem(name, category);
        }

        public boolean update(int id, String name) { return writes.add("update"); }
        public boolean delete(int id) { return writes.add("delete"); }
        public List<LookupItem> getByCategory(String category) {
            return List.of(new LookupItem("Cooking", category));
        }
    };

    @Test
    void staffCanReadButNoWriteReachesTheDelegate() {
        LookupOperations staff = new AdminLookupProxy(delegate, false);
        assertEquals("Cooking", staff.getByCategory("SKILL").get(0).getName());
        assertThrows(SecurityException.class, () -> staff.add("Driving", "SKILL"));
        assertThrows(SecurityException.class, () -> staff.update(1, "Teaching"));
        assertThrows(SecurityException.class, () -> staff.delete(1));
        assertTrue(writes.isEmpty());
    }

    @Test
    void adminWritesAreDelegatedOnce() {
        LookupOperations admin = new AdminLookupProxy(delegate, true);
        assertEquals("Driving", admin.add("Driving", "SKILL").getName());
        assertTrue(admin.update(1, "Teaching"));
        assertTrue(admin.delete(1));
        assertEquals(List.of("add", "update", "delete"), writes);
    }
}
