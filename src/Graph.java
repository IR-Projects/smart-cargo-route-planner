import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Directed weighted graph stored as an adjacency list.
 * The public API uses location names (Strings); numbers are used internally.
 */
public class Graph {
    private final Map<String, Integer> index = new HashMap<>();   // name -> number
    private final List<String> names = new ArrayList<>();         // number -> name
    private final List<List<Edge>> adj = new ArrayList<>();       // number -> roads leaving it

    /** Adds a location. Does nothing if it already exists. */
    public void addCity(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Location name is empty");
        }
        if (index.containsKey(name)) return;
        index.put(name, names.size());
        names.add(name);
        adj.add(new ArrayList<>());
    }

    /** Adds the road from -> to (and to -> from if bidirectional). Creates missing locations. */
    public void addRoad(String from, String to, double dist, double cost, boolean bidirectional) {
        if (dist < 0 || cost < 0) {
            throw new IllegalArgumentException("Distance and cost must not be negative");
        }
        addCity(from);
        addCity(to);
        int a = index.get(from);
        int b = index.get(to);
        adj.get(a).add(new Edge(b, dist, cost));
        if (bidirectional) {
            adj.get(b).add(new Edge(a, dist, cost));
        }
    }

    /** Removes every one-way road from -> to. Returns true if something was removed. */
    public boolean removeRoad(String from, String to) {
        Integer a = index.get(from);
        Integer b = index.get(to);
        if (a == null || b == null) return false;
        return adj.get(a).removeIf(e -> e.to == b);
    }

    /** Removes the road in both directions (a closed two-way road). */
    public boolean removeRoadBothWays(String a, String b) {
        boolean x = removeRoad(a, b);
        boolean y = removeRoad(b, a);
        return x || y;
    }

    public boolean hasCity(String name) {
        return index.containsKey(name);
    }

    public int cityCount() {
        return names.size();
    }

    public List<String> cities() {
        return Collections.unmodifiableList(names);
    }

    /**
     * Dijkstra's algorithm. Returns the best route from src to dst for the given mode,
     * or an empty Route if dst cannot be reached. Throws IllegalArgumentException for unknown names.
     */
    public Route shortestPath(String src, String dst, Mode mode) {
        Integer s = index.get(src);
        Integer t = index.get(dst);
        if (s == null) throw new IllegalArgumentException("Unknown location: " + src);
        if (t == null) throw new IllegalArgumentException("Unknown location: " + dst);

        int n = names.size();
        double[] best = new double[n];       // best distance found so far
        int[] prev = new int[n];             // who improved me last
        Edge[] prevEdge = new Edge[n];       // which road was used
        boolean[] done = new boolean[n];     // finished locations
        Arrays.fill(best, Double.POSITIVE_INFINITY);
        Arrays.fill(prev, -1);
        best[s] = 0;

        // Each entry is {location, distance when inserted}, ordered by distance.
        MinHeap<double[]> heap = new MinHeap<>(Comparator.comparingDouble(x -> x[1]));
        heap.insert(new double[]{s, 0});

        while (!heap.isEmpty()) {
            double[] top = heap.extractMin();
            int u = (int) top[0];
            if (done[u]) continue;           // stale entry, skip
            done[u] = true;
            if (u == t) break;               // destination finished, stop early

            for (Edge e : adj.get(u)) {
                if (done[e.to]) continue;
                double newDist = best[u] + e.weight(mode);
                if (newDist < best[e.to]) {
                    best[e.to] = newDist;
                    prev[e.to] = u;
                    prevEdge[e.to] = e;
                    heap.insert(new double[]{e.to, newDist});
                }
            }
        }

        if (best[t] == Double.POSITIVE_INFINITY) return Route.none();

        // Walk backward from the destination, adding up both weights on the way.
        List<String> path = new ArrayList<>();
        double totalDistance = 0;
        double totalCost = 0;
        for (int v = t; v != -1; v = prev[v]) {
            path.add(names.get(v));
            if (prevEdge[v] != null) {
                totalDistance += prevEdge[v].distance;
                totalCost += prevEdge[v].cost;
            }
        }
        Collections.reverse(path);
        return new Route(path, totalDistance, totalCost);
    }
}