package benchmark;

import model.Fault;

public class LinkedFaultStore implements FaultStore {
    private static class Node {
        final Fault fault;
        final Node next;
        Node(Fault fault, Node next) { this.fault = fault; this.next = next; }
    }

    private Node head;
    private int size;

    public void store(Fault fault) {   // insert at head: O(1)
        head = new Node(fault, head);
        size++;
    }

    public Fault retrieve(int id) {
        for (Node n = head; n != null; n = n.next)
            if (n.fault.getId() == id) return n.fault;
        return null;
    }

    public int size() { return size; }
    public String name() { return "Linked list"; }
}
