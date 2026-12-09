// a stable merge sort
public class MergeSort {

    // sorts the whole array with the given order
    public static <T> void sort(T[] array, Ordering<T> order) {
        if (array.length < 2) {
            return; // nothing to sort
        }
        // extra space used while merging, it starts empty since sortRange copies each range into it before merging
        // new T[n] is not allowed in java, so we make an Object array and use it as a T array
        @SuppressWarnings("unchecked")
        T[] buffer = (T[]) new Object[array.length];
        sortRange(array, buffer, 0, array.length, order);
    }

    // sorts array[lo, hi) using buffer as extra space
    private static <T> void sortRange(T[] array, T[] buffer, int lo, int hi, Ordering<T> order) {
        if (hi - lo <= 16) { // if array is small, insertion sort is faster
            insertionSort(array, lo, hi, order);
            return;
        }
        int mid = lo + ((hi - lo) / 2); // prevents overflow
        sortRange(array, buffer, lo, mid, order);
        sortRange(array, buffer, mid, hi, order);
        // both halves are already in order no need to merge (right array's biggest item is smaller than the left array's smaller item)
        if (!order.before(array[mid], array[mid - 1])) {
            return;
        }
        for (int i = lo; i < hi; i++) { // copy the range into the buffer, then merge it back into array
            buffer[i] = array[i];
        }
        merge(buffer, lo, mid, buffer, mid, hi, array, lo, order);
    }

    // insertion sort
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


    //merges a[aLo, aHi) and b[bLo, bHi) into out starting at outPos. on ties the item from a comes first so the sort stays stable.
    public static <T> void merge(T[] a, int aLo, int aHi, T[] b, int bLo, int bHi, T[] out, int outPos, Ordering<T> order) {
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
