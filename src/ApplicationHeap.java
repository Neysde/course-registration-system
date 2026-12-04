/**
 * a binary heap of applications that also supports removing any element.
 * as a max heap the strongest application is on top, as a min heap the weakest one is.
 * every application remembers its own index, so removal does not need a search.
 */
public class ApplicationHeap {

    private Application[] items = new Application[4];
    private int size;
    private final boolean strongestOnTop;

    ApplicationHeap(boolean strongestOnTop) {
        this.strongestOnTop = strongestOnTop;
    }

    int size() {
        return size;
    }

    boolean isEmpty() {
        return size == 0;
    }

    Application peek() {
        return size == 0 ? null : items[0];
    }

    /** true if a should be above b in this heap */
    private boolean above(Application a, Application b) {
        return strongestOnTop ? a.strongerThan(b) : b.strongerThan(a);
    }

    void add(Application app) {
        if (size == items.length) {
            Application[] bigger = new Application[size * 2];
            System.arraycopy(items, 0, bigger, 0, size);
            items = bigger;
        }
        items[size] = app;
        app.heapIndex = size;
        size++;
        siftUp(size - 1);
    }

    /** removes and returns the top application */
    Application poll() {
        if (size == 0) {
            return null;
        }
        Application top = items[0];
        remove(top);
        return top;
    }

    /** removes the given application, it must be inside this heap */
    void remove(Application app) {
        int i = app.heapIndex;
        size--;
        if (i != size) {
            // fill the hole with the last item and fix its place
            place(items[size], i);
            items[size] = null;
            siftDown(i);
            siftUp(i);
        } else {
            items[size] = null;
        }
        app.heapIndex = -1;
    }

    private void place(Application app, int i) {
        items[i] = app;
        app.heapIndex = i;
    }

    private void siftUp(int i) {
        Application app = items[i];
        while (i > 0) {
            int parent = (i - 1) >>> 1;
            if (!above(app, items[parent])) {
                break;
            }
            place(items[parent], i);
            i = parent;
        }
        place(app, i);
    }

    private void siftDown(int i) {
        Application app = items[i];
        while (true) {
            int child = 2 * i + 1;
            if (child >= size) {
                break;
            }
            if (child + 1 < size && above(items[child + 1], items[child])) {
                child++;
            }
            if (!above(items[child], app)) {
                break;
            }
            place(items[child], i);
            i = child;
        }
        place(app, i);
    }

    /** returns a copy of the items sorted from the strongest to the weakest */
    Application[] sortedStrongestFirst() {
        Application[] copy = new Application[size];
        System.arraycopy(items, 0, copy, 0, size);
        MergeSort.sort(copy, (a, b) -> a.strongerThan(b));
        return copy;
    }
}
