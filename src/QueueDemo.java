import adt.*;
import model.*;

public class QueueDemo {
    public static void main(String[] args) {
        LinkedQueue<Fault> intake = new LinkedQueue<>();
        intake.enqueue(new Fault(1, "Nugegoda", 3, 120));
        intake.enqueue(new Fault(2, "Kalubowila", 1, 900));
        intake.enqueue(new Fault(3, "Moratuwa", 2, 300));

        System.out.println("--- FIFO intake order ---");
        HeapPriorityQueue<Fault> byPriority = new HeapPriorityQueue<>();
        while (!intake.isEmpty()) {
            Fault f = intake.dequeue();
            System.out.println("Received: " + f);
            byPriority.insert(f);
        }

        System.out.println("--- Dispatch order by priority ---");
        LinkedStack<Fault> undo = new LinkedStack<>();
        while (!byPriority.isEmpty()) {
            Fault f = byPriority.extractMin();
            System.out.println("Dispatching: " + f);
            undo.push(f);
        }

        System.out.println("--- Undo last dispatch ---");
        System.out.println("Undone: " + undo.pop());

        System.out.println("--- Error handling ---");
        try { intake.dequeue(); }
        catch (IllegalStateException e) { System.out.println("Caught: " + e.getMessage()); }
    }
}

