package planner.model;

import java.util.ArrayList;

public class Course {
    private final String code;
    private final String name;
    // codes of the courses that must be completed before this one
    private final ArrayList<String> prerequisites = new ArrayList<>();

    public Course(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public ArrayList<String> getPrerequisites() {
        return prerequisites;
    }

    public String toString() {
        return code + " - " + name;
    }
}
