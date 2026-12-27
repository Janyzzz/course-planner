package planner.model;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

// File format:   COURSE;code;name   and   PREREQ;before;after
public class CurriculumFile {

    public static Curriculum load(String fileName) throws IOException {
        Curriculum curriculum = new Curriculum();
        try (BufferedReader reader = Files.newBufferedReader(Path.of(fileName), StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            ArrayList<String[]> prerequisites = new ArrayList<>();
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;

                String[] parts = line.split(";");
                if (parts.length != 3) {
                    throw new IOException("Wrong format at line " + lineNumber);
                }
                if (parts[0].equals("COURSE")) {
                    curriculum.addCourse(parts[1], parts[2]);
                } else if (parts[0].equals("PREREQ")) {
                    prerequisites.add(parts);
                } else {
                    throw new IOException("Unknown record at line " + lineNumber);
                }
            }
            // add edges at the end, so the order of lines does not matter
            for (String[] p : prerequisites) {
                curriculum.addPrerequisite(p[1], p[2]);
            }
        }
        return curriculum;
    }
}
