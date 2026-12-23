package nonprofit.repository;

import java.util.List;

import nonprofit.model.Entity;

// Generic CRUD repository interface for domain entities.
public interface Repository<T extends Entity> {
    T add(T item);

    T getById(int id);

    List<T> getAll();

    boolean remove(int id);

    boolean save(T item);
}
