import algorithms.BellmanFord;
import algorithms.Dijkstra;
import algorithms.PathResult;
import graph.RoadNetwork;
import model.Crew;
import model.Fault;
import service.DispatchService;

public class Main {

    public static void main(String[] args) {
        RoadNetwork net = RoadNetwork.createMountLaviniaNetwork();

        System.out.println("=== Task 1.4: shortest path traces (flooded road excluded) ===");
        PathResult d = Dijkstra.run(net, "Mount Lavinia", true);
        System.out.println("Route: " + d.pathTo("Kalubowila") + " = " + d.distanceTo("Kalubowila") + " min");
        System.out.println();
        PathResult b = BellmanFord.run(net, "Mount Lavinia", true);
        System.out.println("Route: " + b.pathTo("Kalubowila") + " = " + b.distanceTo("Kalubowila") + " min");

        System.out.println();
        System.out.println("=== Task 3.1: dispatch demo ===");
        DispatchService svc = new DispatchService(net);
        svc.registerCrew(new Crew(1, "Crew A", "Mount Lavinia"));
        svc.registerCrew(new Crew(2, "Crew B", "Dehiwala"));
        svc.registerCrew(new Crew(3, "Crew C", "Ratmalana"));

        svc.registerFault(new Fault(1, "Nugegoda", 3, 120));
        svc.registerFault(new Fault(2, "Kalubowila", 1, 900));   // hospital
        svc.registerFault(new Fault(3, "Moratuwa", 2, 300));

        assign(svc);
        assign(svc);
        assign(svc);

        System.out.println("--- New fault arrives, but all crews are busy ---");
        svc.registerFault(new Fault(4, "Wellawatte", 2, 450));   // water pumping station
        assign(svc);

        System.out.println("--- Undo the last dispatch, then assign again ---");
        undo(svc);
        assign(svc);

        System.out.println("--- Error handling ---");
        try {
            svc.registerFault(new Fault(99, "Colombo Fort", 1, 10));
        } catch (IllegalArgumentException e) {
            System.out.println("Rejected: " + e.getMessage());
        }
        DispatchService empty = new DispatchService(net);
        try {
            empty.assignNext();
        } catch (IllegalStateException e) {
            System.out.println("Cannot assign: " + e.getMessage());
        }
        try {
            empty.undoLastDispatch();
        } catch (IllegalStateException e) {
            System.out.println("Cannot undo: " + e.getMessage());
        }
    }

    private static void assign(DispatchService svc) {
        try {
            System.out.println("Assigned: " + svc.assignNext());
        } catch (IllegalStateException e) {
            System.out.println("Cannot assign: " + e.getMessage());
        }
    }

    private static void undo(DispatchService svc) {
        try {
            System.out.println("Undone: " + svc.undoLastDispatch());
        } catch (IllegalStateException e) {
            System.out.println("Cannot undo: " + e.getMessage());
        }
    }
}
