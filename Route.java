import java.util.ArrayList;
import java.util.List;
import java.util.Arrays;
import java.util.comparator;
import java.util.PriorityQueue;

public class Route {
    public final List<String> path;
    public final double totalDistance;
    public final double totalCost;

    public Route(List<String> path, double totalDistance, double totalCost) {
        this.path = path;
        this.totalDistance = totalDistance;
        this.totalCost = totalCost;
    }

    public static Route none() {
        return new Route(new ArrayList<>(), 0, 0);
    }

    public boolean isEmpty() {
        return path.isEmpty();
    }

    @Override
    public String toString() {
        if (isEmpty()) return "No route found";
        return String.join(" -> ", path)
                + String.format("  (distance %.1f km, cost %.1f)", totalDistance, totalCost);
    }

    public Route shortestPath(String src, String dst, Mode mode) {
        Integer s = index.get(src);
        Integer t = index.get(dst);
        if (s == null) throw new IllegalArgumentException("Unknown location: " + src);
        if (t == null) throw new IllegalArgumentException("Unknown location: " + dst);

        int n = names.size();
        double[] best = new double[n];
        int[] prev = new int[n];
        boolean[] done = new boolean[n];
        Arrays.fill(best, Double.POSITIVE_INFINITY);
        Arrays.fill(prev, -1);
        best[s] = 0;

        PriorityQueue<double[]> heap = new PriorityQueue<>(Comparator.comparingDouble(x -> x[1]));
        heap.add(new double[]{s, 0});

        while (!heap.isEmpty()) {
            double[] top = heap.poll();
            int u = (int) top[0];
            if (done[u]) continue;
            done[u] = true;
            if (u == t) break;

            for (Edge e : adj.get(u)) {
                if (done[e.to]) continue;
                double newDist = best[u] + e.weight(mode);
                if (newDist < best[e.to]) {
                best[e.to] = newDist;
                prev[e.to] = u;
                heap.add(new double[]{e.to, newDist});
        }
    }
}

        return Route.none(); // temporary, so the file compiles
    }


}
