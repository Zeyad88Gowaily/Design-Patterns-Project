package nonprofit.model;

// Entity for one editable lookup value (skill, type, or need).
public class LookupItem extends Entity {
    private String name;
    private String category;

    public LookupItem(String name, String category) {
        this.name = name;
        this.category = category;
    }

    public String getName()     { return name; }
    public String getCategory() { return category; }
    public void setName(String name) { this.name = name; }

    @Override
    public String toString() { return "#" + id + " " + name + " [" + category + "]"; }
}
