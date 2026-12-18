package studyquest;

// Stack (last in, first out) made with an array.
// We use it for the "undo last completion" button.
public class CustomStack<T> {

    private Object[] items = new Object[8];
    private int top = -1;   // index of the top item, -1 means empty

    public void push(T value) {
        if (top + 1 == items.length) {
            makeBigger();
        }
        top++;
        items[top] = value;
    }

    // remove and return the top item (null if the stack is empty)
    @SuppressWarnings("unchecked")
    public T pop() {
        if (top < 0) {
            return null;
        }
        T value = (T) items[top];
        items[top] = null;
        top--;
        return value;
    }

    @SuppressWarnings("unchecked")
    public T peek() {
        if (top < 0) {
            return null;
        }
        return (T) items[top];
    }

    public boolean isEmpty() {
        return top < 0;
    }

    public int size() {
        return top + 1;
    }

    private void makeBigger() {
        Object[] bigger = new Object[items.length * 2];
        for (int i = 0; i < items.length; i++) {
            bigger[i] = items[i];
        }
        items = bigger;
    }
}
