package planner.test;

import edu.princeton.cs.algs4.Digraph;
import edu.princeton.cs.algs4.Topological;
import planner.algorithm.KahnSort;

import java.util.Random;

// Compares the two topological sorts on random acyclic graphs.
public class Benchmark {
    private static final int WARMUP = 100;
    private static final int RUNS = 100;

    // edges always go from a smaller number to a bigger one, so there is no cycle
    private static Digraph randomGraph(int vertices, Random random) {
        Digraph graph = new Digraph(vertices);
        for (int w = 1; w < vertices; w++) {
            graph.addEdge(random.nextInt(w), w);
            graph.addEdge(random.nextInt(w), w);
        }
        return graph;
    }

    public static void main(String[] args) {
        int[] sizes = {30, 1000, 10000, 100000};
        System.out.println("V        E        DFS (ms)   Kahn (ms)");
        for (int size : sizes) {
            Digraph graph = randomGraph(size, new Random(42));
            // first runs are not measured, Java is slower at the beginning
            for (int r = 0; r < WARMUP; r++) {
                new Topological(graph);
                new KahnSort(graph);
            }
            long dfsTotal = 0;
            long kahnTotal = 0;
            for (int r = 0; r < RUNS; r++) {
                long start = System.nanoTime();
                boolean dfsOk = new Topological(graph).hasOrder();
                long middle = System.nanoTime();
                boolean kahnOk = new KahnSort(graph).hasOrder();
                long end = System.nanoTime();
                if (!dfsOk || !kahnOk) throw new IllegalStateException("Unexpected cycle");
                dfsTotal += middle - start;
                kahnTotal += end - middle;
            }
            System.out.printf("%-8d %-8d %-10.3f %-10.3f%n", graph.V(), graph.E(),
                    dfsTotal / 1e6 / RUNS, kahnTotal / 1e6 / RUNS);
        }
    }
}
