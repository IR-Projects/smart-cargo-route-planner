import java.util.Comparator;
import java.util.NoSuchElementException;

public class MinHeapTest {
    private static int failures = 0;

    public static void main(String[] args) {
        testSortedOrder();
        testPeekDoesNotRemove();
        testCustomComparator();
        testEmptyThrows();
        testSingleElement();
        if (failures == 0) {
            System.out.println("All MinHeap tests passed");
        } else {
            System.out.println(failures + " MinHeap test(s) failed");
            System.exit(1);
        }
    }

    private static void check(boolean condition, String name) {
        if (!condition) {
            failures++;
            System.out.println("FAILED: " + name);
        }
    }

    private static void testSortedOrder() {
        MinHeap<Integer> h = new MinHeap<Integer>(Comparator.<Integer>naturalOrder());
        int[] values = {5, 3, 9, 1, 7, 2, 8, 2};
        for (int v : values) {
            h.insert(v);
        }
        int[] expected = {1, 2, 2, 3, 5, 7, 8, 9};
        boolean ok = true;
        for (int e : expected) {
            if (h.extractMin() != e) {
                ok = false;
            }
        }
        check(ok && h.isEmpty(), "sorted order");
    }

    private static void testPeekDoesNotRemove() {
        MinHeap<Integer> h = new MinHeap<Integer>(Comparator.<Integer>naturalOrder());
        h.insert(4);
        h.insert(2);
        check(h.peek() == 2 && h.size() == 2, "peek keeps size");
    }

    private static void testCustomComparator() {
        MinHeap<Integer> h = new MinHeap<Integer>(Comparator.<Integer>reverseOrder());
        h.insert(1);
        h.insert(9);
        h.insert(5);
        check(h.extractMin() == 9, "reverse comparator");
    }

    private static void testEmptyThrows() {
        MinHeap<Integer> h = new MinHeap<Integer>(Comparator.<Integer>naturalOrder());
        boolean peekThrew = false;
        boolean extractThrew = false;
        try {
            h.peek();
        } catch (NoSuchElementException e) {
            peekThrew = true;
        }
        try {
            h.extractMin();
        } catch (NoSuchElementException e) {
            extractThrew = true;
        }
        check(peekThrew && extractThrew, "empty heap throws");
    }

    private static void testSingleElement() {
        MinHeap<Integer> h = new MinHeap<Integer>(Comparator.<Integer>naturalOrder());
        h.insert(7);
        check(h.extractMin() == 7 && h.isEmpty(), "single element");
    }
}