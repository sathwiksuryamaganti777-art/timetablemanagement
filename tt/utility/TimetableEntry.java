package tt.utility;

public class TimetableEntry {

    private Course course;
    private Section section;
    private Faculty faculty;
    private Room room;
    private Slot slot;

    public TimetableEntry(Course course, Section section, Faculty faculty, Room room, Slot slot) {
        this.course = course;
        this.section = section;
        this.faculty = faculty;
        this.room = room;
        this.slot = slot;
    }

    public Course getCourse() { return course; }
    public Section getSection() { return section; }
    public Faculty getFaculty() { return faculty; }
    public Room getRoom() { return room; }
    public Slot getSlot() { return slot; }
}
