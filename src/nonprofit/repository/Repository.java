package nonprofit.repository;

import java.util.List;

import nonprofit.model.Entity;

public interface Repository<T extends Entity> {
    T add(T item);

    T getById(int id);

    List<T> getAll();

    boolean remove(int id);

    boolean save(T item);
}
