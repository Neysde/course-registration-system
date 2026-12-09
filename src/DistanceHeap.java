// min heap of node ids for dijkstra, ordered by the distance of each node.
// it works like the binary heap in the lecture: deleteMin gives the closest node and
// decreaseKey moves a node up after its distance got smaller.
public class DistanceHeap {

    private final int[] nodes; // the heap array, it holds node ids
    private final int[] pos; // pos[v] is the index of node v in nodes, or -1 if v is not in the heap
    private int[] dist; // the distances the heap is ordered by
    private int size;

    // every node is in the heap at most once, so nodeCount places are enough
    DistanceHeap(int nodeCount) {
        nodes = new int[nodeCount];
        pos = new int[nodeCount];
        for (int v = 0; v < nodeCount; v++) {
            pos[v] = -1;
        }
    }

    // empties the heap before a new dijkstra run that uses the given distance array
    void start(int[] dist) {
        for (int i = 0; i < size; i++) {
            pos[nodes[i]] = -1; // a run that stopped early can leave nodes behind
        }
        size = 0;
        this.dist = dist;
    }

    boolean isEmpty() {
        return size == 0;
    }

    // adds node v, or moves it up if it is already in the heap and its distance got smaller
    void insertOrDecrease(int v) {
        if (pos[v] == -1) {
            nodes[size] = v;
            pos[v] = size;
            size++;
        }
        percolateUp(pos[v]);
    }

    // removes and returns the node with the smallest distance
    int deleteMin() {
        int min = nodes[0];
        pos[min] = -1;
        size--;
        if (size > 0) {
            place(nodes[size], 0); // the last node fills the root, then it moves down
            percolateDown(0);
        }
        return min;
    }

    // moves the node at index i up while it is closer than its parent
    private void percolateUp(int i) {
        int v = nodes[i];
        while (i > 0) {
            int parent = (i - 1) / 2;
            if (dist[nodes[parent]] <= dist[v]) {
                break;
            }
            place(nodes[parent], i); // the parent moves down into the hole
            i = parent;
        }
        place(v, i);
    }

    // moves the node at index i down while one of its children is closer
    private void percolateDown(int i) {
        int v = nodes[i];
        while (true) {
            int child = 2 * i + 1;
            if (child >= size) {
                break;
            }
            // pick the closer of the two children
            if (child + 1 < size && dist[nodes[child + 1]] < dist[nodes[child]]) {
                child++;
            }
            if (dist[nodes[child]] >= dist[v]) {
                break;
            }
            place(nodes[child], i); // the child moves up into the hole
            i = child;
        }
        place(v, i);
    }

    // puts node v at index i and remembers where it is
    private void place(int v, int i) {
        nodes[i] = v;
        pos[v] = i;
    }
}
