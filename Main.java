public class Main {
    public static void main(String[] args) {
        Graph g = new Graph();
        g.addRoad("Mecidiyeköy", "Şişli", 2, 5, true);
        g.addRoad("Mecidiyeköy", "Kağıthane", 4, 15, true);
        g.addRoad("Şişli", "Kağıthane", 1, 4, true);
        g.addRoad("Şişli", "Kadıköy", 16, 85, true);
        g.addRoad("Kağıthane", "Kadıköy", 14, 60, true);
        g.shortestPath("Mecidiyeköy", "Kadıköy", Mode.SHORTEST);
    }
}