import java.util.ArrayList;

// the campus map as an undirected weighted graph. walking times are found with dijkstra
// and the results of some sources are cached because the same buildings are asked about again
public class CampusGraph {

    static final int INF = Integer.MAX_VALUE; // marker of unreachable

    private static final int MAX_CACHED_SOURCES = 256; // how many results are saved

    private final HashTable<Integer> nodeIds = new HashTable<>(); // name, id table we work with ids of that names.
    private int nodeCount;

    // one path of the map. its two end nodes and its walking time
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

    // edges collected while reading. every path is stored once
    private ArrayList<Edge> edges = new ArrayList<>();

    // adjacency in compressed form. the neighbours of node v are at adjStart[v] .. adjStart[v + 1] - 1
    private int[] adjStart; // keeps the index of where node v's adjacent vertices and that adjacent's walking time begins.
    private int[] adjTo;
    private int[] adjW;

    private int[][] cache; // cache[v] holds the distances from v or null
    private int cachedSources;

    // reused for every dijkstra run so that each run does not allocate again
    private DistanceHeap queue; // the unknown nodes that were reached, closest on top
    private boolean[] known; // known[v] is true once the shortest distance to v is final
    private int[] tempDist;

    // returns the id of the node or -1 if it is not on the map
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
        for (int e = 0; e < edgeCount; e++) { // we shift by 1 since we want first node's adjacency index starting in 0
            Edge edge = edges.get(e);
            adjStart[edge.a + 1]++;
            adjStart[edge.b + 1]++;
        }
        for (int v = 0; v < nodeCount; v++) { // each entry becomes its own count plus everything before it
            adjStart[v + 1] += adjStart[v];
        }
        adjTo = new int[2 * edgeCount]; // every path stored twice since graph is undirected
        adjW = new int[2 * edgeCount];
        int[] next = new int[nodeCount]; // next free slot in the block of each node (we need to keep this since node's neighbors come in the input in mixed with other node's neighbors)
        for (int v = 0; v < nodeCount; v++) {
            next[v] = adjStart[v];
        }
        for (int e = 0; e < edgeCount; e++) {
            Edge edge = edges.get(e);
            // store the path at both ends since graph is undirected

            adjTo[next[edge.a]] = edge.b;  // put the neighbor of the node into empty index of a's adjacency list
            adjW[next[edge.a]++] = edge.minutes; // put the minute similar to a's adjacency weight list (then increase a's next since we filled that index)

            // similar to b since graph is undirected
            adjTo[next[edge.b]] = edge.a;
            adjW[next[edge.b]++] = edge.minutes;
        }

        cache = new int[nodeCount][];
        queue = new DistanceHeap(nodeCount);
        known = new boolean[nodeCount];
        tempDist = new int[nodeCount];
    }

    // walking time between two node ids. INF if one of them is missing or they are not connected
    int distance(int a, int b) {
        if (a < 0 || b < 0) { // at least one node of them not exists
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
            int[] dist = new int[nodeCount]; // dist array stores the shortest walking time of nodes from the source
            dijkstra(a, -1, dist); // we used the dijkstra to fill the dist array for all nodes' shortest walking time to source
            cache[a] = dist; // we cached this source a's shortest walking distance for all nodes
            cachedSources++; // we cached a source so increase it by 1
            return dist[b]; // return the dist[b] (this gives the b's shortest walking distance from a) from the latest created dist array we put in cache[a]
        }
        // if the cache is full run a search that stops as soon as b is settled
        return dijkstra(a, b, tempDist);
    }

    //fills dist with the shortest walking times from source. if target is not -1 the search stops when target is settled and its distance is returned.
    private int dijkstra(int source, int target, int[] dist) {
        for (int v = 0; v < nodeCount; v++) { // every node starts unknown distance at inf
            dist[v] = INF;
            known[v] = false;
        }
        dist[source] = 0; // source is at distance 0
        queue.start(dist);
        queue.insertOrDecrease(source); // puts the source into the queue
        while (!queue.isEmpty()) {
            int v = queue.deleteMin(); // the unknown node with the smallest distance
            known[v] = true; // its distance is final now
            if (v == target) { // we reached the target
                return dist[v];
            }
            for (int k = adjStart[v]; k < adjStart[v + 1]; k++) { // neighbors of v
                int w = adjTo[k];
                // relax the path v - w if it gives w a shorter distance
                if (!known[w] && dist[v] + adjW[k] < dist[w]) { // is walking from v to w better than the best distance found for w so far?
                    dist[w] = dist[v] + adjW[k]; // if thats the case set dist[w] to walking from v
                    queue.insertOrDecrease(w); // decrease key or insert if w was not reached before
                }
            }
        }
        return target < 0 ? 0 : dist[target]; // if target is -1 we do not have a proper target we used the dijkstra to fill the dist array for all nodes' shortest walking time to source
    }
}
