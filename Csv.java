import java.nio.file.*;
import java.util.*;

public class Csv {
    public static List<Map<String,String>> read(String file) throws Exception {
        List<String> lines = Files.readAllLines(Path.of(file));
        String[] head = split(lines.get(0).replace("\uFEFF", ""));
        List<Map<String,String>> rows = new ArrayList<>();
        for (String line : lines.subList(1, lines.size())) {
            if (line.isBlank()) continue;
            String[] v = split(line);
            Map<String,String> row = new LinkedHashMap<>();
            for (int i = 0; i < head.length; i++)
                row.put(head[i].toLowerCase(), i < v.length ? v[i] : "");
            rows.add(row);
        }
        return rows;
    }
    static String[] split(String line) {
        String[] p = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", -1);
        for (int i = 0; i < p.length; i++) p[i] = p[i].trim().replaceAll("^\"|\"$", "");
        return p;
    }
    public static String get(Map<String,String> row, String... names) {
        for (String n : names) if (row.containsKey(n)) return row.get(n);
        throw new IllegalStateException("Column " + names[0] + " not found. File has " + row.keySet());
    }
}