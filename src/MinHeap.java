import java.util.ArrayList;
import java.util.Comparator;
import java.util.NoSuchElementException;

public class MinHeap<T> {
    private final ArrayList<T> data;
    private final Comparator<T> cmp;

    public MinHeap(Comparator<T> cmp) {
        if (cmp == null) {
            throw new IllegalArgumentException("Comparator cannot be null");
        }
        this.data = new ArrayList<>();
        this.cmp = cmp;
    }

    public boolean isEmpty() {
        return data.isEmpty();
    }

    public int size() {
        return data.size();
    }

      public java.util.List<T> toList() {
        return new ArrayList<>(data);
    }

    public T peek() {
        if (isEmpty()) {
            throw new NoSuchElementException("Heap is empty");
        }
        return data.get(0);
    }

    public void insert(T item) {
        if (item == null) {
            throw new IllegalArgumentException("Item cannot be null");
        }
        data.add(item);
        siftUp(data.size() - 1);
    }

    public T extractMin() {
        if (isEmpty()) {
            throw new NoSuchElementException("Heap is empty");
        }
        T min = data.get(0);
        T last = data.remove(data.size() - 1);
        if (!data.isEmpty()) {
            data.set(0, last);
            siftDown(0);
        }
        return min;
    }

    private void siftUp(int i) {
        while (i > 0) {
            int parent = (i - 1) / 2;
            if (cmp.compare(data.get(i), data.get(parent)) >= 0) {
                break;
            }
            swap(i, parent);
            i = parent;
        }
    }

    private void siftDown(int i) {
        int n = data.size();
        while (true) {
            int left = 2 * i + 1;
            if (left >= n) {
                break;
            }
            int smallest = left;
            int right = left + 1;
            if (right < n && cmp.compare(data.get(right), data.get(left)) < 0) {
                smallest = right;
            }
            if (cmp.compare(data.get(smallest), data.get(i)) >= 0) {
                break;
            }
            swap(i, smallest);
            i = smallest;
        }
    }

    private void swap(int a, int b) {
        T tmp = data.get(a);
        data.set(a, data.get(b));
        data.set(b, tmp);
    }
}