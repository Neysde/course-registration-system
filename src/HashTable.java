/**
 * a simple hash table that maps string keys to values.
 * it uses open addressing with linear probing and doubles its size when half full.
 */
public class HashTable<V> {

    private String[] keys;
    private Object[] values;
    private int size;

    public HashTable() {
        this(16);
    }

    /** creates a table that can hold about expected items before the first resize */
    public HashTable(int expected) {
        int capacity = 16;
        while (capacity < expected * 2) {
            capacity <<= 1;
        }
        keys = new String[capacity];
        values = new Object[capacity];
    }

    public int size() {
        return size;
    }

    /** spreads the bits of the string hash so that similar keys land in different slots */
    private static int hash(String key) {
        int h = key.hashCode();
        h ^= (h >>> 16);
        h *= 0x85ebca6b;
        h ^= (h >>> 13);
        return h;
    }

    /** returns the slot of the key, or the empty slot where it should be placed */
    private int findSlot(String key) {
        int mask = keys.length - 1;
        int i = hash(key) & mask;
        while (keys[i] != null && !keys[i].equals(key)) {
            i = (i + 1) & mask;
        }
        return i;
    }

    /** returns the value of the key, or null if the key is not in the table */
    @SuppressWarnings("unchecked")
    public V get(String key) {
        int i = findSlot(key);
        return keys[i] == null ? null : (V) values[i];
    }

    public boolean contains(String key) {
        return keys[findSlot(key)] != null;
    }

    /** adds the key or replaces its old value */
    public void put(String key, V value) {
        int i = findSlot(key);
        if (keys[i] == null) {
            keys[i] = key;
            size++;
        }
        values[i] = value;
        if (size * 2 > keys.length) {
            resize();
        }
    }

    /** moves every entry into a table twice as large */
    private void resize() {
        String[] oldKeys = keys;
        Object[] oldValues = values;
        keys = new String[oldKeys.length * 2];
        values = new Object[oldKeys.length * 2];
        for (int j = 0; j < oldKeys.length; j++) {
            if (oldKeys[j] != null) {
                int i = findSlot(oldKeys[j]);
                keys[i] = oldKeys[j];
                values[i] = oldValues[j];
            }
        }
    }
}
