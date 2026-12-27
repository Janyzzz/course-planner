package planner.app;

import java.io.IOException;
import java.io.PrintWriter;

// Writes the simulated curriculum to data/courses.txt
public class DataGenerator {
    private static final String[][] COURSES = {
        {"MAT101", "Calculus I"}, {"MAT102", "Calculus II"}, {"MAT201", "Linear Algebra"},
        {"MAT202", "Discrete Mathematics"}, {"MAT301", "Probability and Statistics"},
        {"PHY101", "Physics I"}, {"PHY102", "Physics II"},
        {"CE101", "Introduction to Programming"}, {"CE102", "Object Oriented Programming"},
        {"CE201", "Data Structures"}, {"CE202", "Algorithms"}, {"CE203", "Digital Logic"},
        {"CE204", "Computer Organization"}, {"CE205", "Electrical Circuits"},
        {"CE301", "Operating Systems"}, {"CE302", "Database Systems"}, {"CE303", "Computer Networks"},
        {"CE304", "Software Engineering"}, {"CE305", "Theory of Computation"},
        {"CE306", "Web Programming"}, {"CE307", "Microprocessors"}, {"CE308", "Signals and Systems"},
        {"CE401", "Artificial Intelligence"}, {"CE402", "Machine Learning"},
        {"CE403", "Compiler Design"}, {"CE404", "Distributed Systems"},
        {"CE405", "Computer Security"}, {"CE406", "Embedded Systems"},
        {"CE407", "Mobile Programming"}, {"CE499", "Graduation Project"}
    };

    // {course to take first, course that needs it}
    private static final String[][] PREREQUISITES = {
        {"MAT101", "MAT102"}, {"MAT101", "MAT201"}, {"MAT101", "MAT202"}, {"MAT102", "MAT301"},
        {"MAT101", "PHY101"}, {"PHY101", "PHY102"}, {"MAT102", "PHY102"},
        {"CE101", "CE102"}, {"CE102", "CE201"}, {"MAT202", "CE201"}, {"CE201", "CE202"},
        {"MAT202", "CE202"}, {"MAT202", "CE203"}, {"CE203", "CE204"}, {"CE101", "CE204"},
        {"PHY102", "CE205"}, {"CE201", "CE301"}, {"CE204", "CE301"}, {"CE201", "CE302"},
        {"CE301", "CE303"}, {"MAT301", "CE303"}, {"CE102", "CE304"}, {"CE201", "CE304"},
        {"MAT202", "CE305"}, {"CE202", "CE305"}, {"CE102", "CE306"}, {"CE302", "CE306"},
        {"CE204", "CE307"}, {"CE205", "CE308"}, {"MAT201", "CE308"}, {"CE202", "CE401"},
        {"MAT301", "CE401"}, {"CE401", "CE402"}, {"MAT201", "CE402"}, {"CE305", "CE403"},
        {"CE301", "CE404"}, {"CE303", "CE404"}, {"CE303", "CE405"}, {"CE301", "CE405"},
        {"CE307", "CE406"}, {"CE205", "CE406"}, {"CE102", "CE407"}, {"CE302", "CE407"},
        {"CE304", "CE499"}, {"CE202", "CE499"}, {"CE302", "CE499"}
    };

    public static void main(String[] args) throws IOException {
        try (PrintWriter out = new PrintWriter("data/courses.txt", "UTF-8")) {
            out.println("# Simulated computer engineering curriculum");
            for (String[] c : COURSES) out.println("COURSE;" + c[0] + ";" + c[1]);
            for (String[] p : PREREQUISITES) out.println("PREREQ;" + p[0] + ";" + p[1]);
        }
        System.out.println("Wrote " + COURSES.length + " courses and " + PREREQUISITES.length + " prerequisites.");
    }
}
