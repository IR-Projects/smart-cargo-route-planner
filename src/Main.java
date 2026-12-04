import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        DispatchQueue queue = new DispatchQueue();
        RoutePlanner planner = GraphRoutePlanner.fromFile("map.csv");
        Mode mode = Mode.SHORTEST;
        Scanner in = new Scanner(System.in);
        boolean running = true;

        while (running) {
            printMenu(mode);
            String choice = in.nextLine().trim();
            switch (choice) {
                case "1":
                    addPackage(in, queue);
                    break;
                case "2":
                    viewQueue(queue);
                    break;
                case "3":
                    dispatchNext(queue, planner, mode);
                    break;
                case "4":
                    mode = chooseMode(in, mode);
                    break;
                case "5":
                    showNextRoute(queue, planner, mode);
                    break;
                case "0":
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice");
            }
        }
        System.out.println("Goodbye");
    }

    private static void printMenu(Mode mode) {
        System.out.println();
        System.out.println("=== Smart Cargo Planner (mode: " + mode + ") ===");
        System.out.println("1) Add package");
        System.out.println("2) View queue");
        System.out.println("3) Dispatch next");
        System.out.println("4) Choose mode");
        System.out.println("5) Show route of next package");
        System.out.println("0) Exit");
        System.out.print("> ");
    }

    private static String readNonEmpty(Scanner in, String label) {
        while (true) {
            System.out.print(label + ": ");
            String value = in.nextLine().trim();
            if (!value.isEmpty()) {
                return value;
            }
            System.out.println("Value cannot be empty");
        }
    }

    private static void addPackage(Scanner in, DispatchQueue queue) {
        String id = readNonEmpty(in, "Package ID");
        String origin = readNonEmpty(in, "Origin city");
        String destination = readNonEmpty(in, "Destination city");
        Priority priority = null;
        while (priority == null) {
            System.out.print("Priority (u = urgent, s = standard): ");
            String p = in.nextLine().trim().toLowerCase();
            if (p.equals("u")) {
                priority = Priority.URGENT;
            } else if (p.equals("s")) {
                priority = Priority.STANDARD;
            } else {
                System.out.println("Enter u or s");
            }
        }
        queue.add(new Package(id, origin, destination, priority));
        System.out.println("Added: " + id);
    }

    private static void viewQueue(DispatchQueue queue) {
        if (queue.isEmpty()) {
            System.out.println("Queue is empty");
            return;
        }
        List<Package> items = queue.snapshot();
        int n = 1;
        for (Package p : items) {
            System.out.println(n + ". " + p);
            n++;
        }
    }

    private static void dispatchNext(DispatchQueue queue, RoutePlanner planner, Mode mode) {
        if (queue.isEmpty()) {
            System.out.println("Queue is empty");
            return;
        }
        Package p = queue.dispatchNext();
        System.out.println("Dispatched: " + p);
        printRoute(planner, p, mode);
    }

    private static void showNextRoute(DispatchQueue queue, RoutePlanner planner, Mode mode) {
        if (queue.isEmpty()) {
            System.out.println("Queue is empty");
            return;
        }
        Package p = queue.peekNext();
        System.out.println("Next: " + p);
        printRoute(planner, p, mode);
    }

    private static void printRoute(RoutePlanner planner, Package p, Mode mode) {
        Route r = planner.shortestPath(p.getOrigin(), p.getDestination(), mode);
        if (r.path.isEmpty()) {
            System.out.println("No route found");
            return;
        }
        System.out.println("Route: " + String.join(" -> ", r.path));
        System.out.println("Distance: " + r.totalDistance + "  Cost: " + r.totalCost);
    }

    private static Mode chooseMode(Scanner in, Mode current) {
        System.out.print("1) SHORTEST  2) CHEAPEST > ");
        String c = in.nextLine().trim();
        if (c.equals("1")) {
            return Mode.SHORTEST;
        }
        if (c.equals("2")) {
            return Mode.CHEAPEST;
        }
        System.out.println("Invalid choice, mode unchanged");
        return current;
    }
}