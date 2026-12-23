package benchmark;

import adt.LinkedStack;
import model.Fault;

public class StackFaultStore implements FaultStore {
    private final LinkedStack<Fault> stack = new LinkedStack<>();

    public void store(Fault fault) { stack.push(fault); }

    // A stack only exposes its top, so searching means popping items into a
    // temporary stack and then restoring them.
    public Fault retrieve(int id) {
        LinkedStack<Fault> temp = new LinkedStack<>();
        Fault found = null;
        while (!stack.isEmpty()) {
            Fault f = stack.pop();
            temp.push(f);
            if (f.getId() == id) { found = f; break; }
        }
        while (!temp.isEmpty()) stack.push(temp.pop());
        return found;
    }

    public int size() { return stack.size(); }
    public String name() { return "Stack"; }
}

