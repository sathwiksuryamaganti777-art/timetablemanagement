package tt.utility;

import java.util.*;
import tt.exceptions.CapacityExceededException;

public class TimetableGenerator {

    private static final int DAYS = 5;     // Monday–Friday
    private static final int SLOTS = 6;    // 6 slots per day

    /**
     * Generates a timetable for each section.
     * Returns: Map<sectionId, TimetableEntry[][]>
     */
    public Map<String, TimetableEntry[][]> generateForSections(
            List<Course> courses,
            List<Room> rooms,
            List<Faculty> faculties,
            List<Section> sections
    ) throws CapacityExceededException {

        if (courses == null || courses.isEmpty())
            throw new RuntimeException("No courses loaded");
        if (rooms == null || rooms.isEmpty())
            throw new RuntimeException("No rooms loaded");
        if (faculties == null || faculties.isEmpty())
            throw new RuntimeException("No faculties loaded");
        if (sections == null || sections.isEmpty())
            throw new RuntimeException("No sections loaded");

        Random rand = new Random();

        // STEP 1 → Assign courses to each section
        Map<String, List<Course>> sectionCourses = new HashMap<>();

        for (Section sec : sections) {

            List<Course> list = new ArrayList<>();

            for (Course c : courses) {
                if (c.getId().equals(sec.getCourseId())) {
                    list.add(c);
                }
            }

            if (list.isEmpty()) {
                throw new RuntimeException("Section " + sec.getId() + " has no courses assigned!");
            }

            sectionCourses.put(sec.getId(), list);
        }

        // STEP 2 → Build timetable for each section
        Map<String, TimetableEntry[][]> sectionTimetables = new HashMap<>();

        for (Section sec : sections) {

            List<Course> secCourses = sectionCourses.get(sec.getId());
            TimetableEntry[][] grid = new TimetableEntry[DAYS][SLOTS];
            int courseIndex = 0;

            // Ensure minimum 3 classes/day
            for (int day = 0; day < DAYS; day++) {

                int assigned = 0;

                while (assigned < 3) {

                    Course course = secCourses.get(courseIndex % secCourses.size());
                    courseIndex++;

                    // Pick faculty for this course
                    List<String> facIds = course.getFacultyIds();
                    String facId = facIds.get(rand.nextInt(facIds.size()));
                    Faculty faculty = findFacultyById(faculties, facId);

                    // Random room
                    Room room = rooms.get(rand.nextInt(rooms.size()));

                    // Find free slot
                    int slot;
                    int attempts = 0;
                    do {
                        slot = rand.nextInt(SLOTS);
                        attempts++;

                        if (attempts > 50) {
                            throw new CapacityExceededException(
                                "No available slot for section " + sec.getId() +
                                " on day " + day + " after trying many times."
                            );
                        }

                    } while (grid[day][slot] != null);

                    // Place entry
                    grid[day][slot] = new TimetableEntry(
                            course,
                            sec,
                            faculty,
                            room,
                            new Slot(day, slot)
                    );

                    assigned++;
                }
            }

            sectionTimetables.put(sec.getId(), grid);
        }

        return sectionTimetables;
    }

    // Helper to find faculty
    private Faculty findFacultyById(List<Faculty> list, String id) {
        for (Faculty f : list) {
            if (f.getId().equals(id))
                return f;
        }
        return null;
    }
}
