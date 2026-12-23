package benchmark;

import model.Fault;
import java.util.Arrays;

public class ArrayFaultStore implements FaultStore {
    private Fault[] data = new Fault[16];
    private int size;

    public void store(Fault fault) {
        if (size == data.length) data = Arrays.copyOf(data, size * 2);
        data[size++] = fault;
    }

    public Fault retrieve(int id) {
        for (int i = 0; i < size; i++)
            if (data[i].getId() == id) return data[i];
        return null;
    }

    public int size() { return size; }
    public String name() { return "Array"; }
}
