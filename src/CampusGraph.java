import java.util.ArrayList;

// the campus map as an undirected weighted graph. walking times are found with dijkstra
// and the results of some sources are cached because the same buildings are asked about again and again.
public class CampusGraph {

    static final int INF = Integer.MAX_VALUE; // marker of unreachable
    // at most this many distance arrays are kept in memory
    private static final int MAX_CACHED_SOURCES = 256; // how many results are saved

    private final HashTable<Integer> nodeIds = new HashTable<>(); // name, id table we work with ids of that names.
    private int nodeCount;

    // one path of the map: its two end nodes and its walking time
    private static class Edge {
        final int a;
        final int b;
        final int minutes;

        Edge(int a, int b, int minutes) {
            this.a = a;
            this.b = b;
            this.minutes = minutes;
        }
    }

    // edges collected while reading, every path is stored once
    private ArrayList<Edge> edges = new ArrayList<>();

    // adjacency in compressed form. the neighbours of node v are at adjStart[v] .. adjStart[v + 1] - 1
    private int[] adjStart;
    private int[] adjTo;
    private int[] adjW;

    private int[][] cache; // cache[v] holds the distances from v, or null
    private int cachedSources;

    // reused arrays for dijkstra so that each run does not allocate again
    private long[] heap;
    private int[] tempDist;

    // returns the id of the node, or -1 if it is not on the map
    int nodeId(String name) {
        Integer id = nodeIds.get(name);
        return id == null ? -1 : id;
    }

    // returns the id of the node, creating it if it is new
    private int getOrCreate(String name) {
        Integer id = nodeIds.get(name);
        if (id == null) {
            id = nodeCount++;
            nodeIds.put(name, id);
        }
        return id;
    }

    // stores one undirected path
    void addPath(String a, String b, int minutes) {
        edges.add(new Edge(getOrCreate(a), getOrCreate(b), minutes));
    }

    // builds the adjacency arrays, called once after all paths are read
    void build() {
        int edgeCount = edges.size();
        adjStart = new int[nodeCount + 1];
        for (int e = 0; e < edgeCount; e++) {
            Edge edge = edges.get(e);
            adjStart[edge.a + 1]++;
            adjStart[edge.b + 1]++;
        }
        for (int v = 0; v < nodeCount; v++) {
            adjStart[v + 1] += adjStart[v];
        }
        adjTo = new int[2 * edgeCount];
        adjW = new int[2 * edgeCount];
        int[] next = new int[nodeCount]; // next free slot in the block of each node
        for (int v = 0; v < nodeCount; v++) {
            next[v] = adjStart[v];
        }
        for (int e = 0; e < edgeCount; e++) {
            Edge edge = edges.get(e);
            // store the path at both ends, since it can be walked in both directions
            adjTo[next[edge.a]] = edge.b;
            adjW[next[edge.a]++] = edge.minutes;
            adjTo[next[edge.b]] = edge.a;
            adjW[next[edge.b]++] = edge.minutes;
        }
        edges = null; // not needed any more

        cache = new int[nodeCount][];
        heap = new long[2 * edgeCount + 2];
        tempDist = new int[nodeCount];
    }

    /** walking time between two node ids, INF if one of them is missing or they are not connected */
    int distance(int a, int b) {
        if (a < 0 || b < 0) {
            return INF;
        }
        if (a == b) {
            return 0;
        }
        // the graph is undirected, so a cached result from either end can be used
        if (cache[a] != null) {
            return cache[a][b];
        }
        if (cache[b] != null) {
            return cache[b][a];
        }
        if (cachedSources < MAX_CACHED_SOURCES) {
            int[] dist = new int[nodeCount];
            dijkstra(a, -1, dist);
            cache[a] = dist;
            cachedSources++;
            return dist[b];
        }
        // the cache is full, run a search that stops as soon as b is settled
        return dijkstra(a, b, tempDist);
    }

    /**
     * fills dist with the shortest walking times from source.
     * if target is not -1 the search stops when target is settled and its distance is returned.
     * heap entries pack the distance in the high 32 bits and the node in the low 32 bits.
     */
    private int dijkstra(int source, int target, int[] dist) {
        for (int v = 0; v < nodeCount; v++) {
            dist[v] = INF;
        }
        dist[source] = 0;
        int size = 0;
        heap[size++] = ((long) 0 << 32) | source;
        while (size > 0) {
            // pop the smallest entry
            long top = heap[0];
            long last = heap[--size];
            int i = 0;
            while (true) {
                int child = 2 * i + 1;
                if (child >= size) {
                    break;
                }
                if (child + 1 < size && heap[child + 1] < heap[child]) {
                    child++;
                }
                if (heap[child] >= last) {
                    break;
                }
                heap[i] = heap[child];
                i = child;
            }
            heap[i] = last;

            int d = (int) (top >>> 32);
            int v = (int) top;
            if (d > dist[v]) {
                continue; // an old entry, a shorter one was already used
            }
            if (v == target) {
                return d;
            }
            for (int k = adjStart[v]; k < adjStart[v + 1]; k++) {
                int u = adjTo[k];
                int nd = d + adjW[k];
                if (nd < dist[u]) {
                    dist[u] = nd;
                    // push the new entry and move it up
                    long entry = ((long) nd << 32) | u;
                    int j = size++;
                    while (j > 0) {
                        int parent = (j - 1) >>> 1;
                        if (heap[parent] <= entry) {
                            break;
                        }
                        heap[j] = heap[parent];
                        j = parent;
                    }
                    heap[j] = entry;
                }
            }
        }
        return target < 0 ? 0 : dist[target];
    }
}
