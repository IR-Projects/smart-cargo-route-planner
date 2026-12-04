import java.util.Comparator;

public class DispatchQueue {
    private final MinHeap<Package> heap;

    public DispatchQueue() {
        Comparator<Package> order = Comparator
                .comparing(Package::getPriority)
                .thenComparingLong(Package::getTimestamp);
        this.heap = new MinHeap<>(order);
    }

    public void add(Package p) {
        heap.insert(p);
    }

    public Package dispatchNext() {
        return heap.extractMin();
    }

    public Package peekNext() {
        return heap.peek();
    }

    public boolean isEmpty() {
        return heap.isEmpty();
    }

    public int size() {
        return heap.size();
    }

     public java.util.List<Package> snapshot() {
        java.util.List<Package> items = heap.toList();
        items.sort(Comparator
                .comparing(Package::getPriority)
                .thenComparingLong(Package::getTimestamp));
        return items;
    }
}