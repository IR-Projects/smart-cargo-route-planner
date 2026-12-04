public interface RoutePlanner {
    Route shortestPath(String src, String dst, Mode mode);
}