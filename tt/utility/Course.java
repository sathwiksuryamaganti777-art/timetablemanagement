package tt.utility;

import java.util.List;

public class Course {
    private String id;
    private String name;
    private int capacity;
    private List<String> facultyIds; // 3 rotating teachers

    public Course(String id, String name, int capacity, List<String> facultyIds) {
        this.id = id;
        this.name = name;
        this.capacity = capacity;
        this.facultyIds = facultyIds;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public int getCapacity() { return capacity; }
    public List<String> getFacultyIds() { return facultyIds; }
}
