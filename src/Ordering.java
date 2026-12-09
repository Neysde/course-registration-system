// our own replacement for a comparator
public interface Ordering<T> {

    // true if a must come strictly before b
    boolean before(T a, T b);
}
