package studyquest;

// Queue (first in, first out) made with a circular array.
// We use it to process the deadline reminders one by one.
public class CustomQueue<T> {

    private Object[] items = new Object[8];
    private int front = 0;
    private int size = 0;

    public void enqueue(T value) {
        if (size == items.length) {
            makeBigger();
        }
        int position = (front + size) % items.length;
        items[position] = value;
        size++;
    }

    // remove and return the first item (null if the queue is empty)
    @SuppressWarnings("unchecked")
    public T dequeue() {
        if (size == 0) {
            return null;
        }
        T value = (T) items[front];
        items[front] = null;
        front = (front + 1) % items.length;
        size--;
        return value;
    }

    @SuppressWarnings("unchecked")
    public T peek() {
        if (size == 0) {
            return null;
        }
        return (T) items[front];
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    private void makeBigger() {
        Object[] bigger = new Object[items.length * 2];
        for (int i = 0; i < size; i++) {
            bigger[i] = items[(front + i) % items.length];
        }
        items = bigger;
        front = 0;
    }
}
