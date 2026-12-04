import java.util.ArrayList;
import java.util.List;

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
}


