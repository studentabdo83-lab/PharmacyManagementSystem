package model;

public enum Role {
    ADMIN("Administrator"),
    PHARMACIST("Pharmacist"),
    INVENTORY("Inventory Officer");

    private final String label;

    Role(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static Role fromLabel(String text) {
        for (Role r : values()) {
            if (r.name().equalsIgnoreCase(text) || r.label.equalsIgnoreCase(text)) {
                return r;
            }
        }
        return PHARMACIST;
    }

    @Override
    public String toString() {
        return label;
    }
}
