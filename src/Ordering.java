/**
 * our own replacement for a comparator, since java.util.Comparator is not allowed.
 */
public interface Ordering<T> {

    /** true if a must come strictly before b */
    boolean before(T a, T b);
}
