package tt.utility;

public class Section {
    private String id;
    private String courseId;

    public Section(String id, String courseId) {
        this.id = id;
        this.courseId = courseId;
    }

    public String getId() { return id; }
    public String getCourseId() { return courseId; }
}
