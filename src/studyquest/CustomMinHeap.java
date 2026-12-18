package studyquest;

import java.util.Comparator;

// Min heap (priority queue) made with an array.
// The smallest item (nearest deadline) is always at index 0.
public class CustomMinHeap<T> {

    private Object[] items = new Object[12];
    private int size = 0;
    private Comparator<T> comparator;

    public CustomMinHeap(Comparator<T> comparator) {
        this.comparator = comparator;
    }

    // insert a new item at the end and move it up
    public void add(T value) {
        if (size == items.length) {
            makeBigger();
        }
        items[size] = value;
        moveUp(size);
        size++;
    }

    @SuppressWarnings("unchecked")
    public T peek() {
        if (size == 0) {
            return null;
        }
        return (T) items[0];
    }

    // take out the smallest item
    @SuppressWarnings("unchecked")
    public T removeMin() {
        if (size == 0) {
            return null;
        }
        T smallest = (T) items[0];
        size--;
        items[0] = items[size];
        items[size] = null;
        if (size > 0) {
            moveDown(0);
        }
        return smallest;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    // swap with the parent while we are smaller than the parent
    private void moveUp(int i) {
        while (i > 0) {
            int parent = (i - 1) / 2;
            if (compare(i, parent) >= 0) {
                break;
            }
            swap(i, parent);
            i = parent;
        }
    }

    // swap with the smaller child while a child is smaller than us
    private void moveDown(int i) {
        while (true) {
            int left = 2 * i + 1;
            int right = left + 1;
            int smallest = i;
            if (left < size && compare(left, smallest) < 0) {
                smallest = left;
            }
            if (right < size && compare(right, smallest) < 0) {
                smallest = right;
            }
            if (smallest == i) {
                break;
            }
            swap(i, smallest);
            i = smallest;
        }
    }

    @SuppressWarnings("unchecked")
    private int compare(int i, int j) {
        return comparator.compare((T) items[i], (T) items[j]);
    }

    private void swap(int i, int j) {
        Object temp = items[i];
        items[i] = items[j];
        items[j] = temp;
    }

    private void makeBigger() {
        Object[] bigger = new Object[items.length * 2];
        for (int i = 0; i < size; i++) {
            bigger[i] = items[i];
        }
        items = bigger;
    }
}
