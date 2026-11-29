package main.model;

/**
 * One entry of a dropdown (JComboBox): a database ID plus the text shown to the user.
 * An item with id == null means "nothing selected" (used for nullable columns).
 */
public class ComboItem {

    public static final ComboItem NONE = new ComboItem(null, "-- None --");

    private final Integer id;
    private final String label;

    public ComboItem(Integer id, String label) {
        this.id = id;
        this.label = label;
    }

    public Integer getId() {
        return id;
    }

    public String getLabel() {
        return label;
    }

    /** JComboBox shows whatever toString() returns. */
    @Override
    public String toString() {
        return label;
    }
}
