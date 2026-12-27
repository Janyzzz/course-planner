package planner.algorithm;

import edu.princeton.cs.algs4.Digraph;
import edu.princeton.cs.algs4.Queue;

// My own implementation of Kahn's algorithm (queue based topological sort).
public class KahnSort {
    private final int[] order;
    private final int count;   // how many vertices could be placed in the order

    public KahnSort(Digraph graph) {
        int vertices = graph.V();
        int[] indegree = new int[vertices];   // number of unfinished prerequisites
        order = new int[vertices];

        for (int v = 0; v < vertices; v++) {
            for (int w : graph.adj(v)) {
                indegree[w]++;
            }
        }

        // start with the courses that have no prerequisites
        Queue<Integer> queue = new Queue<>();
        for (int v = 0; v < vertices; v++) {
            if (indegree[v] == 0) queue.enqueue(v);
        }

        int placed = 0;
        while (!queue.isEmpty()) {
            int v = queue.dequeue();
            order[placed++] = v;
            // v is finished, so the courses after it need one prerequisite less
            for (int w : graph.adj(v)) {
                indegree[w]--;
                if (indegree[w] == 0) queue.enqueue(w);
            }
        }
        count = placed;
    }

    // false means there is a cycle
    public boolean hasOrder() {
        return count == order.length;
    }

    public int[] order() {
        if (!hasOrder()) {
            throw new IllegalStateException("The graph has a cycle, there is no order.");
        }
        return order.clone();
    }
}
