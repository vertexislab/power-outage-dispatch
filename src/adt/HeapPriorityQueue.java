package adt;

import java.util.Arrays;

public class HeapPriorityQueue<T extends Comparable<T>> {
    private Object[] data = new Object[16];
    private int size;

    public void insert(T item) {
        if (item == null) throw new IllegalArgumentException("Cannot insert null");
        if (size == data.length) data = Arrays.copyOf(data, size * 2);
        data[size] = item;
        siftUp(size);
        size++;
    }

    @SuppressWarnings("unchecked")
    public T extractMin() {
        if (size == 0) throw new IllegalStateException("Priority queue is empty");
        T min = (T) data[0];
        size--;
        data[0] = data[size];
        data[size] = null;
        if (size > 0) siftDown(0);
        return min;
    }

    public T peekMin() {
        if (size == 0) throw new IllegalStateException("Priority queue is empty");
        return get(0);
    }

    public boolean isEmpty() { return size == 0; }
    public int size() { return size; }

    @SuppressWarnings("unchecked")
    private T get(int i) { return (T) data[i]; }

    private void swap(int a, int b) {
        Object t = data[a]; data[a] = data[b]; data[b] = t;
    }

    private void siftUp(int i) {
        while (i > 0) {
            int p = (i - 1) / 2;
            if (get(i).compareTo(get(p)) >= 0) break;
            swap(i, p);
            i = p;
        }
    }

    private void siftDown(int i) {
        while (true) {
            int l = 2 * i + 1, r = l + 1, s = i;
            if (l < size && get(l).compareTo(get(s)) < 0) s = l;
            if (r < size && get(r).compareTo(get(s)) < 0) s = r;
            if (s == i) break;
            swap(i, s);
            i = s;
        }
    }
}
