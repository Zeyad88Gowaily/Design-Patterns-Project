package nonprofit.model;

// Base class giving every domain model an integer ID.
public abstract class Entity {
    protected int id;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
}
