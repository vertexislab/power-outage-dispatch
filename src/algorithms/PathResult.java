package algorithms;

import graph.RoadNetwork;
import java.util.LinkedList;
import java.util.List;

public class PathResult {
    public static final int INF = Integer.MAX_VALUE;

    private final RoadNetwork network;
    private final int[] dist;
    private final int[] prev;

    public PathResult(RoadNetwork network, int[] dist, int[] prev) {
        this.network = network;
        this.dist = dist;
        this.prev = prev;
    }

    public int distanceTo(String target) {
        return dist[network.indexOf(target)];
    }

    // Returns the route as a list of place names, or an empty list if unreachable
    public List<String> pathTo(String target) {
        int t = network.indexOf(target);
        LinkedList<String> path = new LinkedList<>();
        if (dist[t] == INF) return path;
        for (int v = t; v != -1; v = prev[v]) path.addFirst(network.nameOf(v));
        return path;
    }

    // ---- helpers for printing trace tables (Task 1.4) ----
    public static void printHeader(RoadNetwork net, String title) {
        System.out.println(title);
        StringBuilder sb = new StringBuilder(String.format("%-22s", "Step"));
        for (int i = 0; i < net.size(); i++) {
            String n = net.nameOf(i);
            sb.append(String.format("%6s", n.length() > 4 ? n.substring(0, 4) : n));
        }
        System.out.println(sb);
    }

    public static void printRow(String label, RoadNetwork net, int[] dist) {
        StringBuilder sb = new StringBuilder(String.format("%-22s", label));
        for (int i = 0; i < net.size(); i++)
            sb.append(String.format("%6s", dist[i] == INF ? "INF" : String.valueOf(dist[i])));
        System.out.println(sb);
    }
}
