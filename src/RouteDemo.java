import java.io.IOException;

/** Small demo of the routing engine alone. The real program is Main (the menu). */
public class RouteDemo {
    public static void main(String[] args) {
        Graph g;
        try {
            g = MapLoader.load("map.csv");
        } catch (IOException e) {
            System.out.println("Could not load map.csv: " + e.getMessage());
            return;
        }
        System.out.println(g.cityCount() + " locations loaded: " + g.cities());
        System.out.println();

        show(g, "Kağıthane", "Kadıköy");
        show(g, "Bağcılar", "Maltepe");
        show(g, "Sarıyer", "Bakırköy");
        show(g, "Beyoğlu", "Kağıthane");   // one-way road effect
        show(g, "Kağıthane", "Beyoğlu");
    }

    static void show(Graph g, String from, String to) {
        System.out.println(from + " to " + to);
        System.out.println("  shortest: " + g.shortestPath(from, to, Mode.SHORTEST));
        System.out.println("  cheapest: " + g.shortestPath(from, to, Mode.CHEAPEST));
        System.out.println();
    }
}
