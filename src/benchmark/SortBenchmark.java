package benchmark;

import java.util.Arrays;
import java.util.Random;

public class SortBenchmark {

    interface Sorter { void sort(int[] a); }

    // O(n^2) comparison sort
    static void insertionSort(int[] a) {
        for (int i = 1; i < a.length; i++) {
            int key = a[i];
            int j = i - 1;
            while (j >= 0 && a[j] > key) {
                a[j + 1] = a[j];
                j--;
            }
            a[j + 1] = key;
        }
    }

    // O(n log n) divide and conquer sort
    static void mergeSort(int[] a) {
        if (a.length < 2) return;
        mergeSort(a, new int[a.length], 0, a.length - 1);
    }

    private static void mergeSort(int[] a, int[] tmp, int lo, int hi) {
        if (lo >= hi) return;
        int mid = (lo + hi) >>> 1;
        mergeSort(a, tmp, lo, mid);
        mergeSort(a, tmp, mid + 1, hi);
        int i = lo, j = mid + 1, k = lo;
        while (i <= mid && j <= hi) tmp[k++] = (a[i] <= a[j]) ? a[i++] : a[j++];
        while (i <= mid) tmp[k++] = a[i++];
        while (j <= hi) tmp[k++] = a[j++];
        System.arraycopy(tmp, lo, a, lo, hi - lo + 1);
    }

    private static boolean isSorted(int[] a) {
        for (int i = 1; i < a.length; i++) if (a[i - 1] > a[i]) return false;
        return true;
    }

    // Median of several runs, in milliseconds, on a fresh copy each time
    private static double medianMillis(Sorter sorter, int[] base, int runs) {
        double[] times = new double[runs];
        for (int r = 0; r < runs; r++) {
            int[] copy = base.clone();
            long start = System.nanoTime();
            sorter.sort(copy);
            times[r] = (System.nanoTime() - start) / 1_000_000.0;
            if (!isSorted(copy)) throw new IllegalStateException("Sort produced wrong order");
        }
        Arrays.sort(times);
        return times[runs / 2];
    }

    // Customers affected per fault: random values 0..4999 (seeded so runs are repeatable)
    private static int[] generate(int n) {
        Random rnd = new Random(42);
        int[] data = new int[n];
        for (int i = 0; i < n; i++) data[i] = rnd.nextInt(5000);
        return data;
    }

    public static void main(String[] args) {
        // warm-up so the JVM has compiled both methods before measuring
        int[] warm = generate(2000);
        for (int i = 0; i < 20; i++) {
            medianMillis(SortBenchmark::insertionSort, warm, 3);
            medianMillis(SortBenchmark::mergeSort, warm, 3);
        }

        int[] sizes = {1000, 10000, 50000, 100000};
        int runs = 5;
        System.out.printf("%-12s %-22s %-22s%n", "Records", "Insertion sort (ms)", "Merge sort (ms)");
        for (int n : sizes) {
            int[] data = generate(n);
            double ins = medianMillis(SortBenchmark::insertionSort, data, runs);
            double mrg = medianMillis(SortBenchmark::mergeSort, data, runs);
            System.out.printf("%-12d %-22.3f %-22.3f%n", n, ins, mrg);
        }
        System.out.println("(median of " + runs + " runs per cell, all outputs verified sorted)");
    }
}

