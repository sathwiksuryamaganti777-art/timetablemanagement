package tt.utility;

import java.io.PrintWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;

public class ExporterUtil {

    private static final String[] DAYS = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday"};

    // ============================================================
    // EXPORT ONE SECTION'S TIMETABLE
    // ============================================================
    public static void exportTimetable(TimetableEntry[][] grid, String filename) throws IOException {

        try (PrintWriter pw = new PrintWriter(new FileWriter(filename))) {

            pw.println("Day,Slot,Course,Section,Faculty,Room");

            for (int day = 0; day < grid.length; day++) {
                for (int slot = 0; slot < grid[day].length; slot++) {

                    TimetableEntry e = grid[day][slot];

                    if (e == null) {
                        pw.println(DAYS[day] + "," + slot + ",FREE,-,-,-");
                    } else {
                        pw.println(
                                DAYS[day] + "," +
                                slot + "," +
                                e.getCourse().getId() + "," +
                                e.getSection().getId() + "," +
                                e.getFaculty().getName() + "," +
                                e.getRoom().getId()
                        );
                    }
                }
            }
        }
    }

    // ============================================================
    // EXPORT ALL CLASHES TO CSV
    // ============================================================
    public static void exportClashes(List<String[]> clashes, String filename) throws IOException {

        try (PrintWriter pw = new PrintWriter(new FileWriter(filename))) {

            pw.println("Type,Day,Slot,Section1,Section2,Faculty,Room,Course1,Course2");

            for (String[] row : clashes) {
                pw.println(String.join(",", row));
            }
        }
    }

    // ============================================================
    // EXPORT FULL COMBINED TIMETABLE (ALL SECTIONS IN ONE FILE)
    // ============================================================
    public static void exportFullCombined(
            Map<String, TimetableEntry[][]> stored,
            String filename
    ) throws IOException {

        List<String[]> rows = new ArrayList<>();

        rows.add(new String[]{
                "Day", "Slot", "Section", "Course", "Faculty", "Room"
        });

        for (String sec : stored.keySet()) {

            TimetableEntry[][] grid = stored.get(sec);

            for (int day = 0; day < grid.length; day++) {
                for (int slot = 0; slot < grid[day].length; slot++) {

                    TimetableEntry e = grid[day][slot];

                    if (e != null) {
                        rows.add(new String[]{
                                DAYS[day],
                                slot + "",
                                sec,
                                e.getCourse().getId(),
                                e.getFaculty().getName(),
                                e.getRoom().getId()
                        });
                    }
                }
            }
        }

        // Write to CSV
        try (PrintWriter pw = new PrintWriter(new FileWriter(filename))) {
            for (String[] r : rows) {
                pw.println(String.join(",", r));
            }
        }
    }
}
