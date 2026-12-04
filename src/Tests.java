import java.util.Arrays;
import java.util.Random;

/** Simple self-checking tests. Run with: java Tests */
public class Tests {
    static int passed = 0, failed = 0;

    static void check(String name, boolean ok) {
        if (ok) { passed++; System.out.println("PASS  " + name); }
        else    { failed++; System.out.println("FAIL  " + name); }
    }

    static boolean near(double a, double b) {
        return Math.abs(a - b) < 1e-9;
    }

    static Graph sample() {
        Graph g = new Graph();
        g.addRoad("Mecidiyeköy", "Şişli", 2, 5, true);
        g.addRoad("Mecidiyeköy", "Kağıthane", 4, 15, true);
        g.addRoad("Şişli", "Kağıthane", 1, 4, true);
        g.addRoad("Şişli", "Kadıköy", 16, 85, true);
        g.addRoad("Kağıthane", "Kadıköy", 14, 100, true);
        return g;
    }

    public static void main(String[] args) {
        // 1. Shortest and cheapest can differ
        Graph g = sample();
        Route sh = g.shortestPath("Mecidiyeköy", "Kadıköy", Mode.SHORTEST);
        Route ch = g.shortestPath("Mecidiyeköy", "Kadıköy", Mode.CHEAPEST);
        check("shortest path is Mecidiyeköy-Şişli-Kağıthane-Kadıköy",
              sh.path.equals(Arrays.asList("Mecidiyeköy", "Şişli", "Kağıthane", "Kadıköy")));
        check("shortest totals are 17 km and cost 109", near(sh.totalDistance, 17) && near(sh.totalCost, 109));
        check("cheapest path is Mecidiyeköy-Şişli-Kadıköy",
              ch.path.equals(Arrays.asList("Mecidiyeköy", "Şişli", "Kadıköy")));
        check("cheapest totals are 18 km and cost 90", near(ch.totalDistance, 18) && near(ch.totalCost, 90));

        // 2. Same start and end
        Route self = g.shortestPath("Şişli", "Şişli", Mode.SHORTEST);
        check("route to itself is just that location with zero totals",
              self.path.equals(Arrays.asList("Şişli")) && near(self.totalDistance, 0) && near(self.totalCost, 0));

        // 3. Disconnected
        g.addCity("Bağcılar");
        check("disconnected location gives an empty route",
              g.shortestPath("Mecidiyeköy", "Bağcılar", Mode.SHORTEST).isEmpty());

        // 4. Unknown location
        boolean threw = false;
        try { g.shortestPath("Atlantis", "Şişli", Mode.SHORTEST); }
        catch (IllegalArgumentException e) { threw = true; }
        check("unknown location throws IllegalArgumentException", threw);

        // 5. One-way road
        Graph oneWay = new Graph();
        oneWay.addRoad("A", "B", 3, 3, false);
        check("one-way road works forward", !oneWay.shortestPath("A", "B", Mode.SHORTEST).isEmpty());
        check("one-way road is blocked backward", oneWay.shortestPath("B", "A", Mode.SHORTEST).isEmpty());

        // 6. Removing a road changes the route
        Graph closed = sample();
        closed.removeRoadBothWays("Şişli", "Kadıköy");
        Route detour = closed.shortestPath("Mecidiyeköy", "Kadıköy", Mode.CHEAPEST);
        check("after closing Şişli-Kadıköy the cheapest route goes via Kağıthane",
              detour.path.equals(Arrays.asList("Mecidiyeköy", "Şişli", "Kağıthane", "Kadıköy"))
              && near(detour.totalCost, 109));
        check("removeRoad returns false for a road that does not exist", !closed.removeRoad("Şişli", "Kadıköy"));

        // 7. Equal-length paths: the total must still be the optimum
        Graph tie = new Graph();
        tie.addRoad("S", "X", 5, 1, true);
        tie.addRoad("S", "Y", 5, 1, true);
        tie.addRoad("X", "T", 5, 1, true);
        tie.addRoad("Y", "T", 5, 1, true);
        check("tie: total distance is 10", near(tie.shortestPath("S", "T", Mode.SHORTEST).totalDistance, 10));

        // 8. Negative weights are rejected
        boolean negThrew = false;
        try { new Graph().addRoad("A", "B", -1, 5, true); }
        catch (IllegalArgumentException e) { negThrew = true; }
        check("negative distance is rejected", negThrew);

        // 9. Parallel roads: the better one is used
        Graph par = new Graph();
        par.addRoad("A", "B", 10, 1, false);
        par.addRoad("A", "B", 4, 9, false);
        check("parallel roads: shortest uses the 4 km road", near(par.shortestPath("A", "B", Mode.SHORTEST).totalDistance, 4));
        check("parallel roads: cheapest uses the cost-1 road", near(par.shortestPath("A", "B", Mode.CHEAPEST).totalCost, 1));

        // 10. Single location graph
        Graph one = new Graph();
        one.addCity("Only");
        check("single-location graph: route to itself", one.shortestPath("Only", "Only", Mode.SHORTEST).path.size() == 1);

        // 11. Bonus: compare against Floyd-Warshall on 200 random graphs
        check("200 random graphs match Floyd-Warshall in both modes", randomCheck());

        System.out.println();
        System.out.println(passed + " passed, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }

    static boolean randomCheck() {
        Random rnd = new Random(42);
        final double INF = Double.POSITIVE_INFINITY;
        int n = 8;
        for (int round = 0; round < 200; round++) {
            Graph g = new Graph();
            for (int i = 0; i < n; i++) g.addCity("N" + i);
            double[][] fd = new double[n][n];
            double[][] fc = new double[n][n];
            for (int i = 0; i < n; i++) {
                Arrays.fill(fd[i], INF);
                Arrays.fill(fc[i], INF);
                fd[i][i] = 0;
                fc[i][i] = 0;
            }
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
                    if (i == j || rnd.nextDouble() >= 0.3) continue;
                    int d = 1 + rnd.nextInt(20), c = 1 + rnd.nextInt(20);
                    boolean both = rnd.nextBoolean();
                    g.addRoad("N" + i, "N" + j, d, c, both);
                    fd[i][j] = Math.min(fd[i][j], d);
                    fc[i][j] = Math.min(fc[i][j], c);
                    if (both) {
                        fd[j][i] = Math.min(fd[j][i], d);
                        fc[j][i] = Math.min(fc[j][i], c);
                    }
                }
            }
            for (int k = 0; k < n; k++)
                for (int i = 0; i < n; i++)
                    for (int j = 0; j < n; j++) {
                        fd[i][j] = Math.min(fd[i][j], fd[i][k] + fd[k][j]);
                        fc[i][j] = Math.min(fc[i][j], fc[i][k] + fc[k][j]);
                    }
            for (int s = 0; s < n; s++) {
                for (int t = 0; t < n; t++) {
                    Route a = g.shortestPath("N" + s, "N" + t, Mode.SHORTEST);
                    Route b = g.shortestPath("N" + s, "N" + t, Mode.CHEAPEST);
                    if (fd[s][t] == INF) {
                        if (!a.isEmpty() || !b.isEmpty()) return false;
                    } else {
                        if (a.isEmpty() || b.isEmpty()) return false;
                        if (!near(a.totalDistance, fd[s][t])) return false;
                        if (!near(b.totalCost, fc[s][t])) return false;
                    }
                }
            }
        }
        return true;
    }
}