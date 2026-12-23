package adt;

public class LinkedQueue<T> {
    private static class Node<T> {
        T data;
        Node<T> next;
        Node(T data) { this.data = data; }
    }

    private Node<T> head, tail;
    private int size;

    // enqueue: add to the back. Pre: item != null. Post: size increases by 1
    public void enqueue(T item) {
        if (item == null) throw new IllegalArgumentException("Cannot enqueue null");
        Node<T> n = new Node<>(item);
        if (tail == null) head = tail = n;
        else { tail.next = n; tail = n; }
        size++;
    }

    // dequeue: remove from the front. Pre: queue not empty
    public T dequeue() {
        if (isEmpty()) throw new IllegalStateException("Queue is empty");
        T value = head.data;
        head = head.next;
        if (head == null) tail = null;
        size--;
        return value;
    }

    public T peek() {
        if (isEmpty()) throw new IllegalStateException("Queue is empty");
        return head.data;
    }

    public boolean isEmpty() { return size == 0; }
    public int size() { return size; }
}
