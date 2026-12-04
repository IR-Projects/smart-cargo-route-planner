import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Graph {
    private final Map<String, Integer> index = new HashMap<>();
    private final List<String> names = new ArrayList<>();
    private final List<List<Edge>> adj = new ArrayList<>();

    public void addCity(String name) {
        if (index.containsKey(name)) return;
        index.put(name, names.size());
        names.add(name);
        adj.add(new ArrayList<>());
    }

    public void addRoad(String from, String to, double dist, double cost, boolean bidirectional) {
        addCity(from);
        addCity(to);
        int a = index.get(from);
        int b = index.get(to);
        adj.get(a).add(new Edge(b, dist, cost));
        if (bidirectional) {
            adj.get(b).add(new Edge(a, dist, cost));
        }
    }
}