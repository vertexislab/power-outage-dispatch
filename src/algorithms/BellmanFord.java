package algorithms;

import graph.RoadNetwork;
import java.util.Arrays;

public class BellmanFord {

    public static PathResult run(RoadNetwork net, String source, boolean trace) {
        int n = net.size();
        int s = net.indexOf(source);
        int[] dist = new int[n];
        int[] prev = new int[n];
        Arrays.fill(dist, PathResult.INF);
        Arrays.fill(prev, -1);
        dist[s] = 0;

        if (trace) {
            PathResult.printHeader(net, "Bellman-Ford trace from " + source);
            PathResult.printRow("Start", net, dist);
        }

        for (int pass = 1; pass <= n - 1; pass++) {
            boolean changed = false;
            for (RoadNetwork.Road r : net.getRoads()) {
                if (r.closed) continue; // flooded road cannot be used
                if (relax(r.from, r.to, r.minutes, dist, prev)) changed = true;
                if (relax(r.to, r.from, r.minutes, dist, prev)) changed = true; // roads are two-way
            }
            if (trace) PathResult.printRow("Pass " + pass, net, dist);
            if (!changed) break; // early stop: nothing improved
        }

        // Negative-cycle check (cannot happen with positive minutes, included for completeness)
        for (RoadNetwork.Road r : net.getRoads()) {
            if (r.closed) continue;
            if (dist[r.from] != PathResult.INF && dist[r.from] + r.minutes < dist[r.to])
                throw new IllegalStateException("Negative cycle detected");
        }
        return new PathResult(net, dist, prev);
    }

    private static boolean relax(int u, int v, int w, int[] dist, int[] prev) {
        if (dist[u] != PathResult.INF && dist[u] + w < dist[v]) {
            dist[v] = dist[u] + w;
            prev[v] = u;
            return true;
        }
        return false;
    }
}
