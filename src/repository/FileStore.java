package repository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public final class FileStore {

    private FileStore() {
    }

    public static Path base() {
        String dir = System.getProperty("pharmacy.data.dir", "data");
        return Paths.get(dir).toAbsolutePath();
    }

    public static Path file(String name) {
        return base().resolve(name);
    }

    public static void ensureBase() {
        try {
            Files.createDirectories(base());
        } catch (IOException e) {
            throw new IllegalStateException("Cannot create data folder " + base(), e);
        }
    }

    public static List<String[]> read(String name) {
        ensureBase();
        Path path = file(name);
        List<String[]> rows = new ArrayList<>();
        if (!Files.exists(path)) {
            return rows;
        }
        try {
            List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
            for (String line : lines) {
                if (line == null || line.trim().isEmpty()) {
                    continue;
                }
                rows.add(split(line));
            }
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read " + path, e);
        }
        return rows;
    }

    public static void write(String name, List<String[]> rows) {
        ensureBase();
        List<String> lines = new ArrayList<>();
        for (String[] row : rows) {
            lines.add(join(row));
        }
        try {
            Files.write(file(name), lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot write " + file(name), e);
        }
    }

    public static String text(String[] row, int index) {
        if (row == null || index >= row.length || row[index] == null) {
            return "";
        }
        return row[index];
    }

    public static int integer(String[] row, int index) {
        try {
            return Integer.parseInt(text(row, index).trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    public static double number(String[] row, int index) {
        try {
            return Double.parseDouble(text(row, index).trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private static String[] split(String line) {
        List<String> cells = new ArrayList<>();
        StringBuilder cell = new StringBuilder();
        boolean escaped = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (escaped) {
                cell.append(c);
                escaped = false;
            } else if (c == '\\') {
                escaped = true;
            } else if (c == '|') {
                cells.add(cell.toString());
                cell.setLength(0);
            } else {
                cell.append(c);
            }
        }
        cells.add(cell.toString());
        return cells.toArray(new String[0]);
    }

    private static String join(String[] row) {
        StringBuilder line = new StringBuilder();
        for (int i = 0; i < row.length; i++) {
            if (i > 0) {
                line.append('|');
            }
            String value = row[i] == null ? "" : row[i];
            for (int j = 0; j < value.length(); j++) {
                char c = value.charAt(j);
                if (c == '\\' || c == '|') {
                    line.append('\\');
                }
                line.append(c);
            }
        }
        return line.toString();
    }
}
