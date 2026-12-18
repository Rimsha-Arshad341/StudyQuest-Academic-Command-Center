package studyquest;

import java.io.Serializable;

// A simple singly linked list.
// We use it to store the academic records and the activity history.
public class CustomLinkedList<T> implements Serializable {

    // same id as the old version so old saved files can still be opened
    private static final long serialVersionUID = 5846017310756277155L;

    private static class Node<T> implements Serializable {
        private static final long serialVersionUID = 7023225307434773333L;

        T data;
        Node<T> next;

        Node(T data) {
            this.data = data;
        }
    }

    private Node<T> head;
    private Node<T> tail;
    private int size;

    // add a value at the end of the list
    public void add(T value) {
        Node<T> newNode = new Node<>(value);
        if (head == null) {
            head = newNode;
            tail = newNode;
        } else {
            tail.next = newNode;
            tail = newNode;
        }
        size++;
    }

    // get the value at a position (0 is the first one)
    public T get(int index) {
        checkIndex(index);
        Node<T> current = head;
        for (int i = 0; i < index; i++) {
            current = current.next;
        }
        return current.data;
    }

    // remove the value at a position and give it back
    public T remove(int index) {
        checkIndex(index);
        Node<T> previous = null;
        Node<T> current = head;
        for (int i = 0; i < index; i++) {
            previous = current;
            current = current.next;
        }
        if (previous == null) {
            head = current.next;       // removing the first node
        } else {
            previous.next = current.next;
        }
        if (current == tail) {
            tail = previous;           // removing the last node
        }
        size--;
        return current.data;
    }

    // remove the first node that has this value
    public boolean removeValue(T value) {
        for (int i = 0; i < size; i++) {
            if (java.util.Objects.equals(get(i), value)) {
                remove(i);
                return true;
            }
        }
        return false;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public void clear() {
        head = null;
        tail = null;
        size = 0;
    }

    public Object[] toArray() {
        Object[] result = new Object[size];
        Node<T> current = head;
        for (int i = 0; i < size; i++) {
            result[i] = current.data;
            current = current.next;
        }
        return result;
    }

    private void checkIndex(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index " + index);
        }
    }
}
