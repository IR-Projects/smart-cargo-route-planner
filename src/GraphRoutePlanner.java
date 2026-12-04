import java.io.IOException;
import java.text.Normalizer;
import java.util.HashMap;
import java.util.Map;

/**
 * Connects the real routing engine (Graph) to the menu program's RoutePlanner interface.
 * Location names are matched ignoring case and Turkish letters, so "kadikoy" finds "Kadıköy".
 */
public class GraphRoutePlanner implements RoutePlanner {
    private final Graph graph;
    private final Map<String, String> lookup = new HashMap<>();   // simplified name -> real name

    public GraphRoutePlanner(Graph graph) {
        this.graph = graph;
        for (String name : graph.cities()) {
            lookup.put(simplify(name), name);
        }
    }

    /** Loads the map from a CSV file and builds the planner. */
    public static GraphRoutePlanner fromFile(String file) {
        try {
            return new GraphRoutePlanner(MapLoader.load(file));
        } catch (IOException e) {
            throw new IllegalStateException("Could not load map file " + file + ": " + e.getMessage(), e);
        }
    }

    public Graph getGraph() {
        return graph;
    }

    @Override
    public Route shortestPath(String src, String dst, Mode mode) {
        String from = lookup.get(simplify(src));
        String to = lookup.get(simplify(dst));
        if (from == null) {
            System.out.println("Unknown location: " + src);
            return Route.none();
        }
        if (to == null) {
            System.out.println("Unknown location: " + dst);
            return Route.none();
        }
        return graph.shortestPath(from, to, mode);
    }

    /** Lower-case, no accents, no dotless i, single spaces. */
    private static String simplify(String s) {
        String t = s.trim().replace('ı', 'i').replace('İ', 'I');
        t = Normalizer.normalize(t, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return t.toLowerCase(java.util.Locale.ROOT).replaceAll("\\s+", " ");
    }
}
