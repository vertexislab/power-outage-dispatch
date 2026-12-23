package model;

public class Crew {
    private final int id;
    private final String name;
    private final String baseLocation;
    private boolean available = true;

    public Crew(int id, String name, String baseLocation) {
        if (name == null || name.isBlank() || baseLocation == null || baseLocation.isBlank())
            throw new IllegalArgumentException("Crew name and base location are required");
        this.id = id;
        this.name = name;
        this.baseLocation = baseLocation;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getBaseLocation() { return baseLocation; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }

    @Override
    public String toString() {
        return name + " (base: " + baseLocation + ", " + (available ? "available" : "busy") + ")";
    }
}
