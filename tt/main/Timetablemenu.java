package tt.main;

import tt.utility.*;
import tt.exceptions.CapacityExceededException;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.FileWriter;
import java.nio.file.*;
import java.util.*;

public class Timetablemenu {

    private static Scanner read = new Scanner(System.in);
    private static final String[] DAYS = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday"};

    // Stores all section timetables after generation
    private static Map<String, TimetableEntry[][]> stored = null;

    public static void main(String[] args) {
        int choice = 0;

        while (choice != 5) {
            printMenu();
            try {
                choice = Integer.parseInt(read.nextLine().trim());
            } catch (Exception e) {
                System.out.println("Invalid input!");
                continue;
            }
            handleChoice(choice);
        }

        System.out.println("Program closed.");
    }

    private static void printMenu() {
        System.out.println("\n======= COURSE TIMETABLE MENU =======");
        System.out.println("1. Generate Timetable");
        System.out.println("2. Validate Timetable");
        System.out.println("3. List Clashes");
        System.out.println("4. Export Full Timetable");
        System.out.println("5. Exit");
        System.out.print("Enter choice: ");
    }

    private static void handleChoice(int choice) {
        switch (choice) {
            case 1 -> generateTimetable();
            case 2 -> validateTimetable();
            case 3 -> listClashes();
            case 4 -> exportSchedule();
            case 5 -> {}
            default -> System.out.println("Invalid choice!");
        }
    }

    // ============================================================
    // 1. GENERATE TIMETABLE
    // ============================================================
    private static void generateTimetable() {
        try {
            System.out.println("\nGenerating timetable...");

            List<Course> courses = FileLoader.loadCourses("courses.csv");
            List<Faculty> faculties = FileLoader.loadFaculties("faculty.csv");
            List<Section> sections = FileLoader.loadSections("sections.csv");
            List<Room> rooms = FileLoader.loadRooms("rooms.csv");

            TimetableGenerator generator = new TimetableGenerator();
            stored = generator.generateForSections(courses, rooms, faculties, sections);

            System.out.println("\nTimetable generated for all sections!");

            // Show one sample timetable (S1) for quick view
            if (stored.containsKey("S1")) {
                printSectionTimetable(stored.get("S1"), "S1");
            }

        } catch (Exception e) {
            System.out.println("ERROR: " + e.getMessage());
        }
    }

    // SECTION TIMETABLE VIEW
    private static void printSectionTimetable(TimetableEntry[][] grid, String secId) {
        System.out.println("\n========= TIMETABLE FOR SECTION " + secId + " =========");

        for (int d = 0; d < grid.length; d++) {
            System.out.println("\n--- " + DAYS[d] + " ---");

            for (int s = 0; s < grid[d].length; s++) {
                TimetableEntry e = grid[d][s];

                if (e == null) {
                    System.out.println("Slot " + s + ": FREE");
                } else {
                    System.out.println(
                        "Slot " + s + ": " +
                        e.getCourse().getId() +
                        " | " + e.getFaculty().getName() +
                        " | Room " + e.getRoom().getId()
                    );
                }
            }
        }
    }

    // ============================================================
    // 2. VALIDATE TIMETABLE
    // ============================================================
    private static void validateTimetable() {

        if (stored == null) {
            System.out.println("Generate timetable first!");
            return;
        }

        System.out.println("\nValidating timetable...");

        List<String[]> clashes = ClashDetector.findClashes(stored);

        if (clashes.isEmpty()) {
            System.out.println("\nNo clashes found!");
            return;
        }

        System.out.println("\nCLASHES FOUND:");
        for (String[] c : clashes)
            System.out.println(Arrays.toString(c));

        // Ask user where to save clashes
        System.out.print("\nEnter filename to save clashes (example: clashes.csv): ");
        String file = read.nextLine().trim();
        if (file.isEmpty()) file = "clashes.csv";

        try {
            ExporterUtil.exportClashes(clashes, file);
            System.out.println("Clashes saved to: " + file);
        } catch (IOException e) {
            System.out.println("Failed to save clashes: " + e.getMessage());
        }
    }

    // ============================================================
    // 3. LIST SAVED CLASHES
    // ============================================================
    private static void listClashes() {
        System.out.print("Enter filename to read clashes from (example: clashes.csv): ");
        String file = read.nextLine().trim();

        if (!Files.exists(Paths.get(file))) {
            System.out.println("File does not exist. Run validation first.");
            return;
        }

        try {
            System.out.println("\n=== STORED CLASHES ===");
            Files.readAllLines(Paths.get(file)).forEach(System.out::println);

        } catch (Exception e) {
            System.out.println("Error reading clashes file!");
        }
    }

    // ============================================================
    // 4. EXPORT ALL TIMETABLES (SECTION + FULL COMBINED)
    // ============================================================
    private static void exportSchedule() {

        if (stored == null) {
            System.out.println("Generate timetable first!");
            return;
        }

        System.out.println("\nExporting section timetables...");

        System.out.print("Enter base filename (example: result.csv OR empty for default): ");
        String base = read.nextLine().trim();
        if (base.isEmpty()) base = "timetable";

        for (String secId : stored.keySet()) {
            TimetableEntry[][] grid = stored.get(secId);

            String fileName = base.replace(".csv", "") + "_" + secId + ".csv";

            try {
                ExporterUtil.exportTimetable(grid, fileName);
                System.out.println("Exported: " + fileName);
            } catch (IOException e) {
                System.out.println("Failed: " + e.getMessage());
            }
        }

        // Export full combined timetable
        try {
            exportFullCombinedTimetable("full_timetable.csv");
            System.out.println("Exported combined timetable: full_timetable.csv");

        } catch (Exception e) {
            System.out.println("Failed to export combined timetable: " + e.getMessage());
        }

        System.out.println("Export completed!");
    }

    // ========== FULL COMBINED TIMETABLE ================
    private static void exportFullCombinedTimetable(String filename) throws IOException {

        List<String> lines = new ArrayList<>();
        lines.add("Day,Slot,Section,Course,Faculty,Room");

        for (String sec : stored.keySet()) {
            TimetableEntry[][] grid = stored.get(sec);

            for (int d = 0; d < grid.length; d++) {
                for (int s = 0; s < grid[d].length; s++) {

                    TimetableEntry e = grid[d][s];
                    if (e == null) continue;

                    lines.add(
                        DAYS[d] + "," +
                        s + "," +
                        sec + "," +
                        e.getCourse().getId() + "," +
                        e.getFaculty().getName() + "," +
                        e.getRoom().getId()
                    );
                }
            }
        }

        try (PrintWriter pw = new PrintWriter(new FileWriter(filename))) {
            for (String l : lines) pw.println(l);
        }
    }
}

