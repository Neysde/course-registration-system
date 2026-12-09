
// a binary heap of applications which also supports removing any element.
// as a max heap the strongest application is on top and as a min heap the weakest one is on top.
// every application remembers its own index so removal does not need a search (O(1)).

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

    // helps us use the implementation for both max and min heap (true => maxHeap)
    private boolean above(Application a, Application b) {
        return strongestOnTop ? a.strongerThan(b) : b.strongerThan(a);
    }


    void add(Application app) {
        if (size == items.length) {
            Application[] bigger = new Application[size * 2];
            for (int i = 0; i < size; i++) {
                bigger[i] = items[i];
            }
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

    // puts the application in the correct slot and sets its index field
    private void place(Application app, int i) {
        items[i] = app;
        app.heapIndex = i;
    }

    // percolate up
    private void siftUp(int i) {
        Application app = items[i];
        while (i > 0) {
            int parent = (i - 1) / 2;
            if (!above(app, items[parent])) { // (for max heap we check whether children is weaker, for min heap we check whether the child is stronger. if these are the case we do not need to move the hole)
                break;
            }
            place(items[parent], i);
            i = parent;
        }
        place(app, i);
    }

    // percolate down
    private void siftDown(int i) {
        Application app = items[i];
        while (true) {
            int child = 2 * i + 1;
            if (child >= size) {
                break;
            }
            if (child + 1 < size && above(items[child + 1], items[child])) { // (for max heap, we select the stronger one, for min heap, we select the weaker one)
                child++;
            }
            if (!above(items[child], app)) { // (max heap, parent is stronger. min heap, parent is weaker. in these cases we exit the loop)
                break;
            }
            place(items[child], i); // put the selected child into parent's hole)
            i = child;
        }
        place(app, i); // put the selected to be percolated down into the hole left
    }

    // returns a copy of the items sorted from the strongest to the weakest
    Application[] sortedStrongestFirst() {
        Application[] copy = new Application[size];
        for (int i = 0; i < size; i++) {
            copy[i] = items[i];
        }
        MergeSort.sort(copy, new Ordering<Application>() {
            @Override
            public boolean before(Application a, Application b) {
                return a.strongerThan(b);
            }
        });
        return copy;
    }
}
