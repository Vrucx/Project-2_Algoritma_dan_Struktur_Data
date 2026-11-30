public class HashTable<V> {

    private static class Entry<V> {
        final String key;
        V value;
        Entry<V> next;

        Entry(String key, V value, Entry<V> next) {
            this.key = key;
            this.value = value;
            this.next = next;
        }
    }

    private Entry<V>[] buckets;
    private int size;

    @SuppressWarnings("unchecked")
    public HashTable() {
        buckets = (Entry<V>[]) new Entry[16];
        size = 0;
    }

    private int hash(String key, int capacity) {
        long h = 7;
        for (int i = 0; i < key.length(); i++) {
            h = (h * 31 + key.charAt(i)) % 1_000_000_007L;
        }
        return (int) (h % capacity);
    }

    public void put(String key, V value) {
        int idx = hash(key, buckets.length);
        for (Entry<V> e = buckets[idx]; e != null; e = e.next) {
            if (e.key.equals(key)) {
                e.value = value;
                return;
            }
        }
        buckets[idx] = new Entry<>(key, value, buckets[idx]);
        size++;
        if (size > buckets.length * 3 / 4) {
            rehash();
        }
    }

    public V get(String key) {
        int idx = hash(key, buckets.length);
        for (Entry<V> e = buckets[idx]; e != null; e = e.next) {
            if (e.key.equals(key)) {
                return e.value;
            }
        }
        return null;
    }

    public boolean contains(String key) {
        int idx = hash(key, buckets.length);
        for (Entry<V> e = buckets[idx]; e != null; e = e.next) {
            if (e.key.equals(key)) {
                return true;
            }
        }
        return false;
    }

    public int size() {
        return size;
    }

    @SuppressWarnings("unchecked")
    private void rehash() {
        Entry<V>[] old = buckets;
        Entry<V>[] fresh = (Entry<V>[]) new Entry[old.length * 2];
        for (int i = 0; i < old.length; i++) {
            Entry<V> e = old[i];
            while (e != null) {
                Entry<V> next = e.next;
                int idx = hash(e.key, fresh.length);
                e.next = fresh[idx];
                fresh[idx] = e;
                e = next;
            }
        }
        buckets = fresh;
    }
}
