import java.util.ArrayList;
import java.util.List;

public class Route {
    public List<String> path;
    public double totalDistance;
    public double totalCost;

    public Route() {
        this.path = new ArrayList<>();
    }

    public Route(List<String> path, double totalDistance, double totalCost) {
        this.path = path;
        this.totalDistance = totalDistance;
        this.totalCost = totalCost;
    }

    /** An empty route: no path was found. */
    public static Route none() {
        return new Route();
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
}
