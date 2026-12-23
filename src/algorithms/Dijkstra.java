package algorithms;

import graph.RoadNetwork;
import java.util.Arrays;

public class Dijkstra {

    // Array-based Dijkstra, O(V^2). Simple to trace by hand. Set trace=true to print the table.
    public static PathResult run(RoadNetwork net, String source, boolean trace) {
        int n = net.size();
        int s = net.indexOf(source);
        int[] dist = new int[n];
        int[] prev = new int[n];
        boolean[] done = new boolean[n];
        Arrays.fill(dist, PathResult.INF);
        Arrays.fill(prev, -1);
        dist[s] = 0;

        if (trace) {
            PathResult.printHeader(net, "Dijkstra trace from " + source);
            PathResult.printRow("Start", net, dist);
        }

        for (int step = 1; step <= n; step++) {
            int u = -1;
            for (int i = 0; i < n; i++)
                if (!done[i] && dist[i] != PathResult.INF && (u == -1 || dist[i] < dist[u])) u = i;
            if (u == -1) break; // remaining nodes unreachable

            done[u] = true;
            for (int[] edge : net.neighbours(u)) {
                int v = edge[0];
                int alt = dist[u] + edge[1];
                if (!done[v] && alt < dist[v]) {
                    dist[v] = alt;
                    prev[v] = u;
                }
            }
            if (trace) PathResult.printRow("Visit " + net.nameOf(u), net, dist);
        }
        return new PathResult(net, dist, prev);
    }
}
