import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Loads a map from a CSV file. Each line: from,to,distance,cost[,bidirectional]
 * Lines starting with # and the header line (starts with "from") are skipped.
 * If the last column is missing, the road is two-way.
 */
public class MapLoader {
    public static Graph load(String file) throws IOException {
        Graph g = new Graph();
        try (BufferedReader br = Files.newBufferedReader(Path.of(file))) {
            String line;
            int lineNo = 0;
            while ((line = br.readLine()) != null) {
                lineNo++;
                if (lineNo == 1 && line.startsWith("﻿")) {
                    line = line.substring(1);            // remove the invisible Excel marker
                }
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#") || line.toLowerCase().startsWith("from,")) {
                    continue;
                }
                String[] p = line.split(",");
                if (p.length < 4) {
                    throw new IOException("Line " + lineNo + ": expected from,to,distance,cost[,bidirectional]");
                }
                try {
                    boolean both = p.length < 5 || Boolean.parseBoolean(p[4].trim());
                    g.addRoad(p[0].trim(), p[1].trim(),
                              Double.parseDouble(p[2].trim()),
                              Double.parseDouble(p[3].trim()), both);
                } catch (NumberFormatException ex) {
                    throw new IOException("Line " + lineNo + ": distance and cost must be numbers");
                }
            }
        }
        return g;
    }
}