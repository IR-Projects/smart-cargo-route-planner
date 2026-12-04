# Complexity Analysis: MinHeap and Dispatch Queue

n = number of elements in the heap.

| Operation | Time | Space |
|-----------|------|-------|
| insert | O(log n) | O(1) extra |
| extractMin | O(log n) | O(1) extra |
| peek | O(1) | O(1) |
| isEmpty / size | O(1) | O(1) |
| snapshot (CLI view) | O(n log n) | O(n) |

The heap is a complete binary tree stored in an ArrayList. Its height is
floor(log2 n), and siftUp / siftDown move an element at most one level per
step, so insert and extractMin cost O(log n) in the worst case.
The ArrayList grows by amortized O(1) per append, so it does not change the
O(log n) bound of insert.

Dispatching k packages one by one costs O(k log n). Keeping a sorted list
instead would cost O(n) per insert, so the heap is the better choice here.

Total memory used by the queue is O(n).