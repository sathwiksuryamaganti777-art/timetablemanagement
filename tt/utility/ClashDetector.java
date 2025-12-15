package tt.utility;

import java.util.*;

public class ClashDetector {

    private static final String[] DAYS = {"Mon", "Tue", "Wed", "Thu", "Fri"};

    /**
     * Detect clashes across ALL sections.
     * Returns List<String[]> formatted for CSV export:
     * ["TYPE","DAY","SLOT","SECTION1","SECTION2","FACULTY","ROOM","COURSE1","COURSE2"]
     */
    public static List<String[]> findClashes(Map<String, TimetableEntry[][]> map) {

        List<String[]> result = new ArrayList<>();

        class Node {
            String secId;
            TimetableEntry entry;
            Node(String id, TimetableEntry e) { secId = id; entry = e; }
        }

        List<Node> all = new ArrayList<>();

        // Flatten all section entries
        for (String sec : map.keySet()) {
            TimetableEntry[][] grid = map.get(sec);

            for (int d = 0; d < grid.length; d++) {
                for (int s = 0; s < grid[d].length; s++) {
                    if (grid[d][s] != null) {
                        all.add(new Node(sec, grid[d][s]));
                    }
                }
            }
        }

        // Compare every entry with every other entry
        for (int i = 0; i < all.size(); i++) {
            Node A = all.get(i);

            for (int j = i + 1; j < all.size(); j++) {
                Node B = all.get(j);

                // Check same time
                if (A.entry.getSlot().getDay() == B.entry.getSlot().getDay() &&
                    A.entry.getSlot().getSlot() == B.entry.getSlot().getSlot()) {

                    int day = A.entry.getSlot().getDay();
                    int slot = A.entry.getSlot().getSlot();

                    String dayName = DAYS[day];

                    // =========================
                    // 1️⃣ SECTION CLASH
                    // =========================
                    if (A.secId.equals(B.secId)) {
                        result.add(new String[]{
                                "SECTION",
                                dayName,
                                slot + "",
                                A.secId,
                                B.secId,
                                "-",
                                A.entry.getRoom().getId(),
                                A.entry.getCourse().getId(),
                                B.entry.getCourse().getId()
                        });
                    }

                    // =========================
                    // 2️⃣ FACULTY CLASH
                    // =========================
                    if (A.entry.getFaculty().getId().equals(B.entry.getFaculty().getId())) {

                        result.add(new String[]{
                                "FACULTY",
                                dayName,
                                slot + "",
                                A.secId,
                                B.secId,
                                A.entry.getFaculty().getName(),
                                "-",
                                A.entry.getCourse().getId(),
                                B.entry.getCourse().getId()
                        });
                    }

                    // =========================
                    // 3️⃣ ROOM CLASH
                    // =========================
                    if (A.entry.getRoom().getId().equals(B.entry.getRoom().getId())) {

                        result.add(new String[]{
                                "ROOM",
                                dayName,
                                slot + "",
                                A.secId,
                                B.secId,
                                "-",
                                A.entry.getRoom().getId(),
                                A.entry.getCourse().getId(),
                                B.entry.getCourse().getId()
                        });
                    }
                }
            }
        }

        return result;
    }
}
