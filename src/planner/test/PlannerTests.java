package planner.test;

import edu.princeton.cs.algs4.Digraph;
import edu.princeton.cs.algs4.DirectedCycle;
import edu.princeton.cs.algs4.Topological;
import planner.algorithm.KahnSort;
import planner.model.Curriculum;
import planner.model.CurriculumFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

// Simple tests without any extra library. Run from the project folder.
public class PlannerTests {
    private static int passed = 0;
    private static int failed = 0;

    private static void check(String name, boolean condition) {
        System.out.println((condition ? "PASS  " : "FAIL  ") + name);
        if (condition) passed++;
        else failed++;
    }

    // every edge v->w must have v before w
    private static boolean isValidOrder(Digraph graph, int[] order) {
        if (order.length != graph.V()) return false;
        int[] position = new int[graph.V()];
        for (int i = 0; i < order.length; i++) position[order[i]] = i;
        for (int v = 0; v < graph.V(); v++) {
            for (int w : graph.adj(v)) {
                if (position[v] >= position[w]) return false;
            }
        }
        return true;
    }

    private static boolean rejected(Runnable action) {
        try {
            action.run();
            return false;
        } catch (IllegalArgumentException e) {
            return true;
        }
    }

    public static void main(String[] args) throws IOException {
        Curriculum c = CurriculumFile.load("data/courses.txt");
        Digraph g = c.buildDigraph();
        check("T1 dataset has 30 courses and 46 prerequisites",
                c.size() == 30 && c.prerequisiteCount() == 46);

        int[] dfs = new int[g.V()];
        int i = 0;
        for (int v : new Topological(g).order()) dfs[i++] = v;
        check("T2 DFS based order is valid", isValidOrder(g, dfs));
        check("T3 Kahn order is valid", isValidOrder(g, new KahnSort(g).order()));

        c.addPrerequisite("CE499", "CE101");
        Digraph cyclic = c.buildDigraph();
        check("T4 both methods detect a cycle",
                new DirectedCycle(cyclic).hasCycle() && !new KahnSort(cyclic).hasOrder());
        c.removePrerequisite("CE499", "CE101");

        check("T5 unknown course is rejected", rejected(() -> c.getCourse("XYZ999")));
        check("T6 duplicate course is rejected", rejected(() -> c.addCourse("ce101", "Again")));
        check("T7 empty input is rejected", rejected(() -> c.addCourse("", "")));
        check("T8 self prerequisite is rejected", rejected(() -> c.addPrerequisite("CE101", "CE101")));

        ArrayList<String> done = new ArrayList<>(List.of("CE101"));
        ArrayList<String> eligible = c.eligibleCourses(done);
        check("T9 eligibility after CE101",
                eligible.contains("CE102") && !eligible.contains("CE201") && !eligible.contains("CE101"));

        c.removeCourse("CE201");
        check("T10 removing a course also removes its relationships",
                c.size() == 29 && !c.getCourse("CE202").getPrerequisites().contains("CE201")
                        && c.buildDigraph().V() == 29);

        Curriculum empty = new Curriculum();
        check("T11 empty curriculum works",
                new KahnSort(empty.buildDigraph()).hasOrder()
                        && empty.eligibleCourses(new ArrayList<>()).isEmpty());

        // a course that is not connected to anything must still be in the order
        c.addCourse("ART101", "Art History");
        Digraph g2 = c.buildDigraph();
        check("T12 disconnected course is included", isValidOrder(g2, new KahnSort(g2).order()));

        System.out.println("Passed: " + passed + ", failed: " + failed);
    }
}
