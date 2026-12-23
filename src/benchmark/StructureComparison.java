package benchmark;

import model.Fault;
import java.util.Random;
import java.util.function.Supplier;

public class StructureComparison {

        private static long usedMemory() {
        com.sun.management.ThreadMXBean bean = (com.sun.management.ThreadMXBean)
                java.lang.management.ManagementFactory.getThreadMXBean();
        return bean.getThreadAllocatedBytes(Thread.currentThread().getId());
    }

    private static void measure(Supplier<FaultStore> maker, Fault[] faults, int[] queries) {
        long before = usedMemory();
        FaultStore store = maker.get();

        long t0 = System.nanoTime();
        for (Fault f : faults) store.store(f);
        double storeMs = (System.nanoTime() - t0) / 1_000_000.0;

        long after = usedMemory();   // store is still referenced below, so it is not collected

        long t1 = System.nanoTime();
        for (int id : queries) {
            if (store.retrieve(id) == null)
                throw new IllegalStateException("Fault " + id + " not found in " + store.name());
        }
        double retrieveMs = (System.nanoTime() - t1) / 1_000_000.0;

        System.out.printf("%-12s %-9d %-14.3f %-18.3f %-12d%n",
                store.name(), store.size(), storeMs, retrieveMs, (after - before) / 1024);
    }

    public static void main(String[] args) {
        int[] sizes = {1000, 10000, 50000};
        int lookups = 500;

        // warm-up
        Fault[] w = build(1000);
        int[] wq = queries(1000, 100);
        measure(ArrayFaultStore::new, w, wq);
        measure(LinkedFaultStore::new, w, wq);
        measure(StackFaultStore::new, w, wq);
        System.out.println("---- measured runs ----");

        System.out.printf("%-12s %-9s %-14s %-18s %-12s%n",
                "Structure", "Records", "Store (ms)", lookups + " lookups (ms)", "Memory (KB)");
        for (int n : sizes) {
            Fault[] faults = build(n);
            int[] q = queries(n, lookups);
            measure(ArrayFaultStore::new, faults, q);
            measure(LinkedFaultStore::new, faults, q);
            measure(StackFaultStore::new, faults, q);
            System.out.println();
        }
        System.out.println("Memory figures are approximate (JVM garbage collection is not exact).");
    }

    private static Fault[] build(int n) {
        Fault[] faults = new Fault[n];
        for (int i = 0; i < n; i++)
            faults[i] = new Fault(i + 1, "Nugegoda", 1 + (i % 3), 100);
        return faults;
    }

    private static int[] queries(int n, int count) {
        return new Random(7).ints(count, 1, n + 1).toArray();
    }
}

