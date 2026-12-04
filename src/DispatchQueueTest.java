import java.util.NoSuchElementException;

public class DispatchQueueTest {
    private static int failures = 0;

    public static void main(String[] args) {
        testUrgentFirst();
        testTieBreakByTimestamp();
        testMixedOrder();
        testEmptyQueue();
        if (failures == 0) {
            System.out.println("All DispatchQueue tests passed");
        } else {
            System.out.println(failures + " DispatchQueue test(s) failed");
            System.exit(1);
        }
    }

    private static void check(boolean condition, String name) {
        if (!condition) {
            failures++;
            System.out.println("FAILED: " + name);
        }
    }

    private static void testUrgentFirst() {
        DispatchQueue q = new DispatchQueue();
        q.add(new Package("A", "X", "Y", Priority.STANDARD, 1));
        q.add(new Package("B", "X", "Y", Priority.URGENT, 2));
        check(q.dispatchNext().getId().equals("B"), "urgent before standard");
    }

    private static void testTieBreakByTimestamp() {
        DispatchQueue q = new DispatchQueue();
        q.add(new Package("late", "X", "Y", Priority.URGENT, 10));
        q.add(new Package("early", "X", "Y", Priority.URGENT, 3));
        check(q.dispatchNext().getId().equals("early"), "older timestamp first");
    }

    private static void testMixedOrder() {
        DispatchQueue q = new DispatchQueue();
        q.add(new Package("P1", "A", "B", Priority.STANDARD, 1));
        q.add(new Package("P2", "A", "B", Priority.URGENT, 2));
        q.add(new Package("P3", "A", "B", Priority.URGENT, 3));
        q.add(new Package("P4", "A", "B", Priority.STANDARD, 0));
        String[] expected = {"P2", "P3", "P4", "P1"};
        boolean ok = true;
        for (String e : expected) {
            if (!q.dispatchNext().getId().equals(e)) {
                ok = false;
            }
        }
        check(ok && q.isEmpty(), "mixed order");
    }

    private static void testEmptyQueue() {
        DispatchQueue q = new DispatchQueue();
        boolean threw = false;
        try {
            q.dispatchNext();
        } catch (NoSuchElementException e) {
            threw = true;
        }
        check(threw && q.isEmpty(), "empty queue throws");
    }
}