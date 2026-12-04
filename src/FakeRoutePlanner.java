import java.util.ArrayList;
import java.util.List;

public class FakeRoutePlanner implements RoutePlanner {
    @Override
    public Route shortestPath(String src, String dst, Mode mode) {
        if (src.equalsIgnoreCase(dst)) {
            return new Route();
        }
        List<String> path = new ArrayList<>();
        path.add(src);
        path.add(dst);
        double distance = mode == Mode.SHORTEST ? 100 : 140;
        double cost = mode == Mode.CHEAPEST ? 40 : 60;
        return new Route(path, distance, cost);
    }
}