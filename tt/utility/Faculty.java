package tt.utility;

public class Faculty {
    private String id;
    private String name;
    private String courseId;

    public Faculty(String id, String name, String courseId) {
        this.id = id;
        this.name = name;
        this.courseId = courseId;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getCourseId() { return courseId; }
}
