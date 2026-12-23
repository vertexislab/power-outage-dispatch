package service;

import adt.HeapPriorityQueue;
import adt.LinkedQueue;
import adt.LinkedStack;
import algorithms.Dijkstra;
import algorithms.PathResult;
import graph.RoadNetwork;
import model.Crew;
import model.Fault;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DispatchService {

    public static class Assignment {
        public final Fault fault;
        public final Crew crew;
        public final int travelMinutes;
        public final List<String> route;

        public Assignment(Fault fault, Crew crew, int travelMinutes, List<String> route) {
            this.fault = fault;
            this.crew = crew;
            this.travelMinutes = travelMinutes;
            this.route = route;
        }

        @Override
        public String toString() {
            return fault + " -> " + crew.getName() + " via " + route + " (" + travelMinutes + " min)";
        }
    }

    private final RoadNetwork network;
    private final LinkedQueue<Fault> intake = new LinkedQueue<>();            // FIFO: reports in order received
    private final HeapPriorityQueue<Fault> pending = new HeapPriorityQueue<>(); // highest priority first
    private final LinkedStack<Assignment> history = new LinkedStack<>();      // LIFO: undo dispatch
    private final Map<Integer, Crew> crews = new HashMap<>();                 // fast lookup by id
    private final Map<Integer, Fault> faults = new HashMap<>();

    public DispatchService(RoadNetwork network) {
        if (network == null) throw new IllegalArgumentException("Network is required");
        this.network = network;
    }

    public void registerCrew(Crew crew) {
        if (crew == null) throw new IllegalArgumentException("Crew is required");
        if (crews.containsKey(crew.getId()))
            throw new IllegalArgumentException("Duplicate crew id: " + crew.getId());
        network.indexOf(crew.getBaseLocation()); // throws if the base is not in the network
        crews.put(crew.getId(), crew);
    }

    public void registerFault(Fault fault) {
        if (fault == null) throw new IllegalArgumentException("Fault is required");
        if (faults.containsKey(fault.getId()))
            throw new IllegalArgumentException("Duplicate fault id: " + fault.getId());
        network.indexOf(fault.getLocation()); // throws "Unknown location: ..."
        faults.put(fault.getId(), fault);
        intake.enqueue(fault);
    }

    // Assign the nearest available crew to the highest-priority pending fault
    public Assignment assignNext() {
        while (!intake.isEmpty()) pending.insert(intake.dequeue());
        if (pending.isEmpty())
            throw new IllegalStateException("No pending faults to dispatch");

        Fault fault = pending.extractMin();
        PathResult fromFault = Dijkstra.run(network, fault.getLocation(), false);

        Crew best = null;
        int bestTime = PathResult.INF;
        for (Crew c : crews.values()) {
            if (!c.isAvailable()) continue;
            int t = fromFault.distanceTo(c.getBaseLocation());
            if (t < bestTime || (t == bestTime && best != null && c.getId() < best.getId())) {
                best = c;
                bestTime = t;
            }
        }

        if (best == null) {
            pending.insert(fault); // put it back, nothing lost
            throw new IllegalStateException("No available crew can reach " + fault.getLocation());
        }

        List<String> route = Dijkstra.run(network, best.getBaseLocation(), false)
                .pathTo(fault.getLocation());
        best.setAvailable(false);
        Assignment a = new Assignment(fault, best, bestTime, route);
        history.push(a);
        return a;
    }

    // Undo the most recent dispatch: free the crew and put the fault back in the queue
    public Assignment undoLastDispatch() {
        if (history.isEmpty())
            throw new IllegalStateException("Nothing to undo");
        Assignment a = history.pop();
        a.crew.setAvailable(true);
        pending.insert(a.fault);
        return a;
    }

    public Fault findFault(int id) {
        Fault f = faults.get(id);
        if (f == null) throw new IllegalArgumentException("No fault with id " + id);
        return f;
    }

    public int pendingCount() {
        return intake.size() + pending.size();
    }
}
