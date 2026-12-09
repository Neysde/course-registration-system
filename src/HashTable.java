//  hash table that maps string keys to values.
// it uses open addressing with linear probing and doubles its size when half full
public class HashTable<V> {

    private String[] keys;
    private Object[] values;
    private int size;

    public HashTable() {
        this(16);
    }

    // creates a table that can hold about expected items before the first resize
    public HashTable(int expected) {
        int capacity = 16;
        while (capacity < expected * 2) {
            capacity *= 2;
        }
        keys = new String[capacity];
        values = new Object[capacity];
    }

    public int size() {
        return size;
    }

    // spreads the bits of the string hash so that similar keys land in different slots
    private static int hash(String key) {
        // polynomial hash. for each character, multiply the result by 31 and add the character
        int h = 0;
        for (int i = 0; i < key.length(); i++) {
            h = 31 * h + key.charAt(i);
        }
        // mix the bits, so keys that differ only in the last characters do not land next to each other
        h ^= (h >>> 16);
        h *= 0x85ebca6b; // multiply with large odd constant (must be odd because to prevent pushing bits out that causes lost information) to increase spreading
        h ^= (h >>> 13); // we use 13 to mix low bits with a new set of high bits
        return h;
    }

    // returns the slot of the key or the empty slot where it should be placed
    private int findSlot(String key) {
        int mask = keys.length - 1; // subtracting 1 from power of 2 makes mask contains 1's (16=>10000 15=>01111)
        int i = hash(key) & mask; // so by anding the hash with mask, this makes us to keep lower bits of hash making others 0. so result can only use that lowest bits thus making a valid index.
        while (keys[i] != null && !keys[i].equals(key)) {
            i = (i + 1) & mask; // we still anding the hash with mask to loop in the array
        }
        return i;
    }

    // returns the value of the key, or null if the key is not in the table
    @SuppressWarnings("unchecked")
    public V get(String key) {
        int i = findSlot(key);
        return keys[i] == null ? null : (V) values[i];
    }

    // checks whether that key is in table
    public boolean contains(String key) {
        return keys[findSlot(key)] != null;
    }

    // adds the key or replaces its old value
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

    // moves every entry into a table twice as large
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
