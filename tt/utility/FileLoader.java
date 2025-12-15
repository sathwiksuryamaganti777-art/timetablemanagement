package tt.utility;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.*;

public class FileLoader {

    private static List<String[]> loadCSV(String filename) throws Exception {

        InputStream input = FileLoader.class.getClassLoader().getResourceAsStream(filename);

        if (input == null) {
            throw new RuntimeException("File not found: " + filename);
        }

        BufferedReader br = new BufferedReader(new InputStreamReader(input));
        List<String[]> rows = new ArrayList<>();

        String line;
        boolean skipHeader = true;

        while ((line = br.readLine()) != null) {
            if (skipHeader) { skipHeader = false; continue; }
            rows.add(line.split(","));
        }

        return rows;
    }

    public static List<Course> loadCourses(String filename) throws Exception {
        List<Course> courses = new ArrayList<>();
        for (String[] row : loadCSV(filename)) {
            courses.add(new Course(row[0], row[1], Integer.parseInt(row[2]),
                    Arrays.asList(row[3], row[4], row[5])));
        }
        return courses;
    }

    public static List<Faculty> loadFaculties(String filename) throws Exception {
        List<Faculty> list = new ArrayList<>();
        for (String[] row : loadCSV(filename)) {
            list.add(new Faculty(row[0], row[1], row[2]));
        }
        return list;
    }

    public static List<Section> loadSections(String filename) throws Exception {
        List<Section> list = new ArrayList<>();
        for (String[] row : loadCSV(filename)) {
            list.add(new Section(row[0], row[1]));
        }
        return list;
    }

    public static List<Room> loadRooms(String filename) throws Exception {
        List<Room> list = new ArrayList<>();
        for (String[] row : loadCSV(filename)) {
            list.add(new Room(row[0], Integer.parseInt(row[1])));
        }
        return list;
    }
}
