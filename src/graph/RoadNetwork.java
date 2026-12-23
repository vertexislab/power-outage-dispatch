package graph;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RoadNetwork {

    public static class Road {
        public final int from;
        public final int to;
        public final int minutes;
        public final boolean closed;

        public Road(int from, int to, int minutes, boolean closed) {
            this.from = from;
            this.to = to;
            this.minutes = minutes;
            this.closed = closed;
        }
    }

    private final List<String> names = new ArrayList<>();
    private final Map<String, Integer> indexByName = new HashMap<>();
    private final List<Road> roads = new ArrayList<>();
    private final List<List<int[]>> adjacency = new ArrayList<>();

    public int addLocation(String name) {
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Location name cannot be empty");
        if (indexByName.containsKey(name))
            throw new IllegalArgumentException("Duplicate location: " + name);
        int idx = names.size();
        names.add(name);
        indexByName.put(name, idx);
        adjacency.add(new ArrayList<>());
        return idx;
    }

    public void addRoad(String a, String b, int minutes, boolean closed) {
        if (minutes <= 0)
            throw new IllegalArgumentException("Travel time must be positive");
        int i = indexOf(a);
        int j = indexOf(b);
        roads.add(new Road(i, j, minutes, closed));
        if (!closed) { // closed (flooded) roads are never traversable
            adjacency.get(i).add(new int[]{j, minutes});
            adjacency.get(j).add(new int[]{i, minutes});
        }
    }

    public int indexOf(String name) {
        Integer i = indexByName.get(name);
        if (i == null) throw new IllegalArgumentException("Unknown location: " + name);
        return i;
    }

    public boolean hasLocation(String name) { return indexByName.containsKey(name); }
    public String nameOf(int index) { return names.get(index); }
    public int size() { return names.size(); }
    public List<int[]> neighbours(int index) { return adjacency.get(index); }
    public List<Road> getRoads() { return roads; }

    // Your personalised network: Mount Lavinia, last ID digit 4 -> ONE closed road
    public static RoadNetwork createMountLaviniaNetwork() {
        RoadNetwork n = new RoadNetwork();
        String[] places = {"Mount Lavinia", "Dehiwala", "Ratmalana", "Kalubowila",
                "Wellawatte", "Nugegoda", "Kohuwala", "Attidiya", "Boralesgamuwa", "Moratuwa"};
        for (String p : places) n.addLocation(p);

        n.addRoad("Mount Lavinia", "Dehiwala", 8, false);
        n.addRoad("Mount Lavinia", "Ratmalana", 10, false);
        n.addRoad("Mount Lavinia", "Kalubowila", 11, true);   // CLOSED: flooded
        n.addRoad("Dehiwala", "Wellawatte", 10, false);
        n.addRoad("Dehiwala", "Kalubowila", 7, false);
        n.addRoad("Kalubowila", "Nugegoda", 12, false);
        n.addRoad("Kalubowila", "Kohuwala", 10, false);
        n.addRoad("Nugegoda", "Kohuwala", 8, false);
        n.addRoad("Nugegoda", "Boralesgamuwa", 14, false);
        n.addRoad("Ratmalana", "Attidiya", 9, false);
        n.addRoad("Ratmalana", "Moratuwa", 14, false);
        n.addRoad("Attidiya", "Boralesgamuwa", 12, false);
        n.addRoad("Moratuwa", "Boralesgamuwa", 18, false);
        n.addRoad("Wellawatte", "Kohuwala", 16, false);
        return n;
    }
}
