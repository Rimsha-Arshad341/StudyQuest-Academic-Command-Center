package studyquest;

// Hash map with separate chaining (every bucket is a small linked list).
// We use it to count the records of each subject.
public class CustomHashMap<K, V> {

    private static class Entry<K, V> {
        K key;
        V value;
        Entry<K, V> next;

        Entry(K key, V value) {
            this.key = key;
            this.value = value;
        }
    }

    private Entry<K, V>[] buckets;
    private int size;

    @SuppressWarnings("unchecked")
    public CustomHashMap() {
        buckets = (Entry<K, V>[]) new Entry[17];
    }

    private int indexOf(K key) {
        if (key == null) {
            return 0;
        }
        return (key.hashCode() & 0x7fffffff) % buckets.length;
    }

    public void put(K key, V value) {
        int index = indexOf(key);
        // if the key is already there, just change its value
        for (Entry<K, V> e = buckets[index]; e != null; e = e.next) {
            if (java.util.Objects.equals(e.key, key)) {
                e.value = value;
                return;
            }
        }
        Entry<K, V> newEntry = new Entry<>(key, value);
        newEntry.next = buckets[index];
        buckets[index] = newEntry;
        size++;
        if (size > buckets.length * 2) {
            resize();
        }
    }

    public V get(K key) {
        for (Entry<K, V> e = buckets[indexOf(key)]; e != null; e = e.next) {
            if (java.util.Objects.equals(e.key, key)) {
                return e.value;
            }
        }
        return null;
    }

    public boolean containsKey(K key) {
        for (Entry<K, V> e = buckets[indexOf(key)]; e != null; e = e.next) {
            if (java.util.Objects.equals(e.key, key)) {
                return true;
            }
        }
        return false;
    }

    public int size() {
        return size;
    }

    // make the table bigger and put every entry again
    @SuppressWarnings("unchecked")
    private void resize() {
        Entry<K, V>[] oldBuckets = buckets;
        buckets = (Entry<K, V>[]) new Entry[oldBuckets.length * 2 + 1];
        size = 0;
        for (int i = 0; i < oldBuckets.length; i++) {
            for (Entry<K, V> e = oldBuckets[i]; e != null; e = e.next) {
                put(e.key, e.value);
            }
        }
    }
}
