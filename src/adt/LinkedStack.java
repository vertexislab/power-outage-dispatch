package adt;

public class LinkedStack<T> {
    private static class Node<T> {
        T data;
        Node<T> next;
        Node(T data, Node<T> next) { this.data = data; this.next = next; }
    }

    private Node<T> top;
    private int size;

    // push. Pre: item != null. Post: item is on top, size + 1
    public void push(T item) {
        if (item == null) throw new IllegalArgumentException("Cannot push null");
        top = new Node<>(item, top);
        size++;
    }

    // pop. Pre: stack not empty. Post: top removed and returned, size - 1
    public T pop() {
        if (isEmpty()) throw new IllegalStateException("Stack is empty");
        T value = top.data;
        top = top.next;
        size--;
        return value;
    }

    // peek. Pre: stack not empty. Post: stack unchanged
    public T peek() {
        if (isEmpty()) throw new IllegalStateException("Stack is empty");
        return top.data;
    }

    public boolean isEmpty() { return size == 0; }
    public int size() { return size; }
}
