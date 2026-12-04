public class Edge {
    final int to;
    final double distance;
    final double cost;

    Edge(int to, double distance, double cost) {
        this.to = to;
        this.distance = distance;
        this.cost = cost;
    }

    double weight(Mode mode) {
        return mode == Mode.SHORTEST ? distance : cost;
    }
}