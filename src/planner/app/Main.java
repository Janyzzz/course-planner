package planner.app;

import edu.princeton.cs.algs4.DirectedCycle;
import edu.princeton.cs.algs4.Digraph;
import edu.princeton.cs.algs4.Topological;
import planner.algorithm.KahnSort;
import planner.model.Course;
import planner.model.Curriculum;
import planner.model.CurriculumFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;

public class Main {
    private static final Scanner input = new Scanner(System.in);
    private static Curriculum curriculum = new Curriculum();

    public static void main(String[] args) {
        load(args.length > 0 ? args[0] : "data/courses.txt");

        while (true) {
            printMenu();
            String choice = ask("Choice");
            if (choice.equals("0")) break;
            try {
                handle(choice);
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
        System.out.println("Goodbye.");
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("=== University Course Planner ===");
        System.out.println(" 1) List courses");
        System.out.println(" 2) Add course");
        System.out.println(" 3) Remove course");
        System.out.println(" 4) Add prerequisite");
        System.out.println(" 5) Remove prerequisite");
        System.out.println(" 6) Show prerequisites of a course");
        System.out.println(" 7) Show course order (DFS and Kahn)");
        System.out.println(" 8) Eligible courses");
        System.out.println(" 9) Show all dependencies");
        System.out.println("10) Load a file");
        System.out.println(" 0) Exit");
    }

    private static String ask(String question) {
        System.out.print(question + ": ");
        // end of input is treated as exit
        if (!input.hasNextLine()) return "0";
        return input.nextLine().trim();
    }

    private static void handle(String choice) {
        switch (choice) {
            case "1":
                for (String code : curriculum.getCodes()) {
                    System.out.println(curriculum.getCourse(code));
                }
                System.out.println(curriculum.size() + " courses, "
                        + curriculum.prerequisiteCount() + " prerequisite relationships.");
                break;
            case "2":
                curriculum.addCourse(ask("Course code"), ask("Course name"));
                System.out.println("Course added.");
                break;
            case "3":
                curriculum.removeCourse(ask("Course code"));
                System.out.println("Course removed.");
                break;
            case "4":
                curriculum.addPrerequisite(ask("Course to take first"), ask("Course that needs it"));
                System.out.println("Prerequisite added.");
                if (new DirectedCycle(curriculum.buildDigraph()).hasCycle()) {
                    System.out.println("Warning: the prerequisites now contain a cycle!");
                }
                break;
            case "5":
                curriculum.removePrerequisite(ask("Course to take first"), ask("Course that needs it"));
                System.out.println("Prerequisite removed.");
                break;
            case "6":
                showPrerequisites(ask("Course code"));
                break;
            case "7":
                showOrder();
                break;
            case "8":
                showEligible(ask("Completed course codes (comma separated, empty if none)"));
                break;
            case "9":
                showDependencies();
                break;
            case "10":
                load(ask("File name"));
                break;
            default:
                System.out.println("Invalid choice.");
        }
    }

    private static void load(String fileName) {
        try {
            curriculum = CurriculumFile.load(fileName);
            System.out.println("Loaded " + curriculum.size() + " courses from " + fileName);
        } catch (IOException | IllegalArgumentException e) {
            System.out.println("Could not load " + fileName + " (" + e.getMessage() + ")");
        }
    }

    private static void showPrerequisites(String code) {
        Course course = curriculum.getCourse(code);
        System.out.println("Prerequisites of " + course + ":");
        if (course.getPrerequisites().isEmpty()) System.out.println("  none");
        for (String before : course.getPrerequisites()) {
            System.out.println("  " + curriculum.getCourse(before));
        }
    }

    private static void showOrder() {
        if (curriculum.size() == 0) {
            System.out.println("There are no courses.");
            return;
        }
        Digraph graph = curriculum.buildDigraph();
        ArrayList<String> codes = curriculum.getCodes();

        DirectedCycle finder = new DirectedCycle(graph);
        if (finder.hasCycle()) {
            StringBuilder cycle = new StringBuilder();
            for (int v : finder.cycle()) {
                if (cycle.length() > 0) cycle.append(" -> ");
                cycle.append(codes.get(v));
            }
            System.out.println("No valid order. Circular prerequisites: " + cycle);
            System.out.println("Kahn's algorithm also finds a cycle: " + !new KahnSort(graph).hasOrder());
            return;
        }

        System.out.println("DFS based order (algs4 Topological):");
        int step = 1;
        for (int v : new Topological(graph).order()) {
            System.out.println("  " + step++ + ". " + curriculum.getCourse(codes.get(v)));
        }
        System.out.println("Queue based order (my Kahn's algorithm):");
        step = 1;
        for (int v : new KahnSort(graph).order()) {
            System.out.println("  " + step++ + ". " + curriculum.getCourse(codes.get(v)));
        }
    }

    private static void showEligible(String line) {
        ArrayList<String> completed = new ArrayList<>();
        for (String part : line.split(",")) {
            // "0" comes from end of input, not a course
            if (!part.trim().isEmpty() && !part.trim().equals("0")) completed.add(part.trim());
        }
        ArrayList<String> eligible = curriculum.eligibleCourses(completed);
        System.out.println("You can take:");
        if (eligible.isEmpty()) System.out.println("  nothing");
        for (String code : eligible) {
            System.out.println("  " + curriculum.getCourse(code));
        }
    }

    // adjacency list: course -> courses that depend on it
    private static void showDependencies() {
        Digraph graph = curriculum.buildDigraph();
        ArrayList<String> codes = curriculum.getCodes();
        for (int v = 0; v < graph.V(); v++) {
            StringBuilder line = new StringBuilder(codes.get(v) + " ->");
            for (int w : graph.adj(v)) {
                line.append(" ").append(codes.get(w));
            }
            System.out.println(line);
        }
    }
}
