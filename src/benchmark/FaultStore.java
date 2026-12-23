package benchmark;

import model.Fault;

public interface FaultStore {
    void store(Fault fault);
    Fault retrieve(int id);   // null if not found
    int size();
    String name();
}

