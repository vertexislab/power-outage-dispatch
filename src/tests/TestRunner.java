package tests;

import adt.HeapPriorityQueue;
import adt.LinkedQueue;
import adt.LinkedStack;
import algorithms.BellmanFord;
import algorithms.Dijkstra;
import algorithms.PathResult;
import graph.RoadNetwork;
import model.Crew;
import model.Fault;
import service.DispatchService;

import java.util.concurrent.Callable;

public class TestRunner {
    private static int passed = 0;
    private static int total = 0;

    private static void check(String id, String description, String input,
                              String expected, Callable<String> action) {
        String actual;
        try {
            actual = action.call();
        } catch (Exception e) {
            actual = e.getClass().getSimpleName() + ": " + e.getMessage();
        }
        boolean ok = expected.equals(actual);
        total++;
        if (ok) passed++;
        System.out.println(id + " | " + description + " | " + input + " | "
                + expected + " | " + actual + " | " + (ok ? "PASS" : "FAIL"));
    }

    private static DispatchService newService() {
        return new DispatchService(RoadNetwork.createMountLaviniaNetwork());
    }

    public static void main(String[] args) {
        System.out.println("ID | Description | Input | Expected | Actual | Result");

        check("T01", "Register a valid fault", "Fault 1, Nugegoda, priority 3",
                "pending=1", () -> {
                    DispatchService s = newService();
                    s.registerFault(new Fault(1, "Nugegoda", 3, 120));
                    return "pending=" + s.pendingCount();
                });

        check("T02", "Reject fault at unknown location", "Fault at Colombo Fort",
                "IllegalArgumentException: Unknown location: Colombo Fort", () -> {
                    newService().registerFault(new Fault(1, "Colombo Fort", 1, 10));
                    return "no exception";
                });

        check("T03", "Reject invalid priority", "priority 5",
                "IllegalArgumentException: Priority must be 1, 2 or 3", () -> {
                    new Fault(1, "Nugegoda", 5, 10);
                    return "no exception";
                });

        check("T04", "Reject negative customers", "customers -5",
                "IllegalArgumentException: Customers affected cannot be negative", () -> {
                    new Fault(1, "Nugegoda", 1, -5);
                    return "no exception";
                });

        check("T05", "Reject empty location", "location \"\"",
                "IllegalArgumentException: Location cannot be empty", () -> {
                    new Fault(1, "", 1, 10);
                    return "no exception";
                });

        check("T06", "Assign with no pending faults", "assignNext() on empty system",
                "IllegalStateException: No pending faults to dispatch", () -> {
                    newService().assignNext();
                    return "no exception";
                });

        check("T07", "Undo with nothing dispatched", "undoLastDispatch() on empty system",
                "IllegalStateException: Nothing to undo", () -> {
                    newService().undoLastDispatch();
                    return "no exception";
                });

        check("T08", "Highest priority fault is dispatched first",
                "Fault 1 (priority 3), Fault 2 (priority 1)", "2", () -> {
                    DispatchService s = newService();
                    s.registerCrew(new Crew(1, "Crew A", "Mount Lavinia"));
                    s.registerFault(new Fault(1, "Nugegoda", 3, 120));
                    s.registerFault(new Fault(2, "Kalubowila", 1, 900));
                    return String.valueOf(s.assignNext().fault.getId());
                });

        check("T09", "Nearest available crew is chosen",
                "Crew A at Mount Lavinia, Crew B at Dehiwala, fault at Kalubowila",
                "Crew B 7", () -> {
                    DispatchService s = newService();
                    s.registerCrew(new Crew(1, "Crew A", "Mount Lavinia"));
                    s.registerCrew(new Crew(2, "Crew B", "Dehiwala"));
                    s.registerFault(new Fault(1, "Kalubowila", 1, 900));
                    DispatchService.Assignment a = s.assignNext();
                    return a.crew.getName() + " " + a.travelMinutes;
                });

        check("T10", "No crew available keeps the fault", "Fault at Kalubowila, no crews",
                "No available crew can reach Kalubowila | pending=1", () -> {
                    DispatchService s = newService();
                    s.registerFault(new Fault(1, "Kalubowila", 1, 900));
                    try {
                        s.assignNext();
                        return "no exception";
                    } catch (IllegalStateException e) {
                        return e.getMessage() + " | pending=" + s.pendingCount();
                    }
                });

        check("T11", "Undo frees the crew and requeues the fault",
                "Assign then undo", "available=true, pending=1", () -> {
                    DispatchService s = newService();
                    Crew c = new Crew(1, "Crew A", "Mount Lavinia");
                    s.registerCrew(c);
                    s.registerFault(new Fault(1, "Nugegoda", 3, 120));
                    s.assignNext();
                    s.undoLastDispatch();
                    return "available=" + c.isAvailable() + ", pending=" + s.pendingCount();
                });

        check("T12", "Flooded road is avoided", "Dijkstra, Mount Lavinia to Kalubowila",
                "[Mount Lavinia, Dehiwala, Kalubowila] 15", () -> {
                    PathResult r = Dijkstra.run(RoadNetwork.createMountLaviniaNetwork(),
                            "Mount Lavinia", false);
                    return r.pathTo("Kalubowila") + " " + r.distanceTo("Kalubowila");
                });

        check("T13", "Dijkstra and Bellman-Ford agree", "All destinations from Mount Lavinia",
                "All distances match", () -> {
                    RoadNetwork n = RoadNetwork.createMountLaviniaNetwork();
                    PathResult d = Dijkstra.run(n, "Mount Lavinia", false);
                    PathResult b = BellmanFord.run(n, "Mount Lavinia", false);
                    for (int i = 0; i < n.size(); i++) {
                        String name = n.nameOf(i);
                        if (d.distanceTo(name) != b.distanceTo(name)) return "Mismatch at " + name;
                    }
                    return "All distances match";
                });

        check("T14", "Queue is first-in first-out", "enqueue A, B, C then dequeue x3",
                "A,B,C", () -> {
                    LinkedQueue<String> q = new LinkedQueue<>();
                    q.enqueue("A");
                    q.enqueue("B");
                    q.enqueue("C");
                    return q.dequeue() + "," + q.dequeue() + "," + q.dequeue();
                });

        check("T15", "Stack is last-in first-out", "push 1, 2, 3 then pop x3",
                "3,2,1", () -> {
                    LinkedStack<Integer> st = new LinkedStack<>();
                    st.push(1);
                    st.push(2);
                    st.push(3);
                    return st.pop() + "," + st.pop() + "," + st.pop();
                });

        check("T16", "Dequeue from empty queue", "dequeue() on empty queue",
                "IllegalStateException: Queue is empty", () -> {
                    new LinkedQueue<String>().dequeue();
                    return "no exception";
                });

        check("T17", "Reject duplicate crew id", "Two crews with id 1",
                "IllegalArgumentException: Duplicate crew id: 1", () -> {
                    DispatchService s = newService();
                    s.registerCrew(new Crew(1, "Crew A", "Mount Lavinia"));
                    s.registerCrew(new Crew(1, "Crew B", "Dehiwala"));
                    return "no exception";
                });

        check("T18", "Reject crew with unknown base", "Crew base at Galle",
                "IllegalArgumentException: Unknown location: Galle", () -> {
                    newService().registerCrew(new Crew(1, "Crew A", "Galle"));
                    return "no exception";
                });

        check("T19", "Priority queue returns smallest first", "insert 5, 1, 4, 2, 3",
                "1,2,3,4,5", () -> {
                    HeapPriorityQueue<Integer> h = new HeapPriorityQueue<>();
                    for (int v : new int[]{5, 1, 4, 2, 3}) h.insert(v);
                    StringBuilder sb = new StringBuilder();
                    while (!h.isEmpty()) {
                        if (sb.length() > 0) sb.append(",");
                        sb.append(h.extractMin());
                    }
                    return sb.toString();
                });

        check("T20", "Reject duplicate fault id", "Two faults with id 1",
                "IllegalArgumentException: Duplicate fault id: 1", () -> {
                    DispatchService s = newService();
                    s.registerFault(new Fault(1, "Nugegoda", 3, 120));
                    s.registerFault(new Fault(1, "Moratuwa", 2, 300));
                    return "no exception";
                });

        System.out.println();
        System.out.println("Passed " + passed + " of " + total);
    }
}

