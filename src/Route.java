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
}