/**
 * a stable merge sort written by hand, used for every sorted output.
 */
public class MergeSort {

    /** sorts the whole array with the given order */
    public static <T> void sort(T[] array, Ordering<T> order) {
        sort(array, array.length, order);
    }

    /** sorts the first n items of the array */
    public static <T> void sort(T[] array, int n, Ordering<T> order) {
        if (n < 2) {
            return;
        }
        T[] buffer = array.clone();
        sortRange(array, buffer, 0, n, order);
    }

    /** sorts array[lo, hi) using buffer as extra space */
    private static <T> void sortRange(T[] array, T[] buffer, int lo, int hi, Ordering<T> order) {
        if (hi - lo <= 16) {
            insertionSort(array, lo, hi, order);
            return;
        }
        int mid = (lo + hi) >>> 1;
        sortRange(array, buffer, lo, mid, order);
        sortRange(array, buffer, mid, hi, order);
        // both halves are already in order, nothing to merge
        if (!order.before(array[mid], array[mid - 1])) {
            return;
        }
        System.arraycopy(array, lo, buffer, lo, hi - lo);
        merge(buffer, lo, mid, buffer, mid, hi, array, lo, order);
    }

    /** small ranges are faster with insertion sort */
    private static <T> void insertionSort(T[] array, int lo, int hi, Ordering<T> order) {
        for (int i = lo + 1; i < hi; i++) {
            T item = array[i];
            int j = i - 1;
            while (j >= lo && order.before(item, array[j])) {
                array[j + 1] = array[j];
                j--;
            }
            array[j + 1] = item;
        }
    }

    /**
     * merges a[aLo, aHi) and b[bLo, bHi) into out starting at outPos.
     * on ties the item from a comes first, so the sort stays stable.
     */
    public static <T> void merge(T[] a, int aLo, int aHi, T[] b, int bLo, int bHi, T[] out, int outPos,
                                 Ordering<T> order) {
        int i = aLo;
        int j = bLo;
        int k = outPos;
        while (i < aHi && j < bHi) {
            if (order.before(b[j], a[i])) {
                out[k++] = b[j++];
            } else {
                out[k++] = a[i++];
            }
        }
        while (i < aHi) {
            out[k++] = a[i++];
        }
        while (j < bHi) {
            out[k++] = b[j++];
        }
    }
}
