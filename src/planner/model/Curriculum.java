package planner.model;

import edu.princeton.cs.algs4.Digraph;
import edu.princeton.cs.algs4.SeparateChainingHashST;

import java.util.ArrayList;

// Stores all courses and builds the prerequisite digraph from them.
public class Curriculum {
    // hash symbol table: course code -> course
    private final SeparateChainingHashST<String, Course> courses = new SeparateChainingHashST<>();
    // keeps the insertion order, the position is also the vertex number
    private final ArrayList<String> codes = new ArrayList<>();

    // input is not case sensitive
    private String normalize(String code) {
        return code == null ? "" : code.trim().toUpperCase(java.util.Locale.ROOT);
    }

    public boolean contains(String code) {
        String key = normalize(code);
        return !key.isEmpty() && courses.contains(key);
    }

    public Course getCourse(String code) {
        if (!contains(code)) {
            throw new IllegalArgumentException("Unknown course: " + normalize(code));
        }
        return courses.get(normalize(code));
    }

    public ArrayList<String> getCodes() {
        return codes;
    }

    public int size() {
        return codes.size();
    }

    public void addCourse(String code, String name) {
        String key = normalize(code);
        if (key.isEmpty() || name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Course code and name cannot be empty.");
        }
        if (key.contains(" ") || key.contains(";") || key.contains(",")) {
            throw new IllegalArgumentException("Course code cannot contain spaces, ';' or ','.");
        }
        if (courses.contains(key)) {
            throw new IllegalArgumentException("Course already exists: " + key);
        }
        courses.put(key, new Course(key, name.trim()));
        codes.add(key);
    }

    public void removeCourse(String code) {
        String key = getCourse(code).getCode();
        courses.delete(key);
        codes.remove(key);
        // other courses must not keep the removed course as a prerequisite
        for (String other : codes) {
            courses.get(other).getPrerequisites().remove(key);
        }
    }

    // "before" must be completed before "after"
    public void addPrerequisite(String before, String after) {
        Course first = getCourse(before);
        Course second = getCourse(after);
        if (first == second) {
            throw new IllegalArgumentException("A course cannot be its own prerequisite.");
        }
        if (second.getPrerequisites().contains(first.getCode())) {
            throw new IllegalArgumentException("This prerequisite already exists.");
        }
        second.getPrerequisites().add(first.getCode());
    }

    public void removePrerequisite(String before, String after) {
        Course first = getCourse(before);
        Course second = getCourse(after);
        if (!second.getPrerequisites().remove(first.getCode())) {
            throw new IllegalArgumentException("This prerequisite does not exist.");
        }
    }

    public int prerequisiteCount() {
        int total = 0;
        for (String code : codes) {
            total += courses.get(code).getPrerequisites().size();
        }
        return total;
    }

    // Digraph has no method for removing edges, so I build it again when I need it.
    public Digraph buildDigraph() {
        SeparateChainingHashST<String, Integer> index = new SeparateChainingHashST<>();
        for (int i = 0; i < codes.size(); i++) {
            index.put(codes.get(i), i);
        }
        Digraph graph = new Digraph(codes.size());
        for (int v = 0; v < codes.size(); v++) {
            for (String before : courses.get(codes.get(v)).getPrerequisites()) {
                graph.addEdge(index.get(before), v);
            }
        }
        return graph;
    }

    // courses not completed yet whose prerequisites are all completed
    public ArrayList<String> eligibleCourses(ArrayList<String> completed) {
        ArrayList<String> done = new ArrayList<>();
        for (String code : completed) {
            done.add(getCourse(code).getCode());
        }
        ArrayList<String> result = new ArrayList<>();
        for (String code : codes) {
            if (!done.contains(code) && done.containsAll(courses.get(code).getPrerequisites())) {
                result.add(code);
            }
        }
        return result;
    }
}
