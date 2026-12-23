package model;

public class Fault implements Comparable<Fault> {
    private final int id;
    private final String location;
    private final int priority;          // 1 = highest (hospital/water pumping), 3 = lowest (homes)
    private final int customersAffected;

    public Fault(int id, String location, int priority, int customersAffected) {
        if (location == null || location.isBlank())
            throw new IllegalArgumentException("Location cannot be empty");
        if (priority < 1 || priority > 3)
            throw new IllegalArgumentException("Priority must be 1, 2 or 3");
        if (customersAffected < 0)
            throw new IllegalArgumentException("Customers affected cannot be negative");
        this.id = id;
        this.location = location;
        this.priority = priority;
        this.customersAffected = customersAffected;
    }

    public int getId() { return id; }
    public String getLocation() { return location; }
    public int getPriority() { return priority; }
    public int getCustomersAffected() { return customersAffected; }

    // Lower priority number first; ties broken by earlier report (lower id)
    @Override
    public int compareTo(Fault other) {
        int c = Integer.compare(this.priority, other.priority);
        return c != 0 ? c : Integer.compare(this.id, other.id);
    }

    @Override
    public String toString() {
        return "Fault#" + id + " [" + location + ", priority " + priority
                + ", customers " + customersAffected + "]";
    }
}
