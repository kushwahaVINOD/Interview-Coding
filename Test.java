// ============================================================================
// COMPLETE WEIGHTED GRAPH IMPLEMENTATION - JAVA
// Ready to copy-paste for LeetCode/interviews
// ============================================================================

import java.util.*;

public class WeightedGraphComplete {

    // ========================================================================
    // 1. EDGE CLASS
    // ========================================================================

    static class Edge implements Comparable<Edge> {
        int u, v, weight;

        Edge(int u, int v, int weight) {
            this.u = u;
            this.v = v;
            this.weight = weight;
        }

        @Override
        public int compareTo(Edge other) {
            return Integer.compare(this.weight, other.weight);
        }

        @Override
        public String toString() {
            return String.format("(%d->%d, w=%d)", u, v, weight);
        }
    }

    // ========================================================================
    // 2. GRAPH CLASS - ADJACENCY LIST REPRESENTATION
    // ========================================================================

    static class WeightedGraph {
        int n;
        List<List<int[]>> adj; // adj[u] = [[v1, w1], [v2, w2], ...]

        WeightedGraph(int n) {
            this.n = n;
            this.adj = new ArrayList<>();
            for (int i = 0; i < n; i++) {
                adj.add(new ArrayList<>());
            }
        }

        // Add directed edge
        void addEdge(int u, int v, int weight) {
            adj.get(u).add(new int[]{v, weight});
        }

        // Add undirected edge
        void addUndirectedEdge(int u, int v, int weight) {
            adj.get(u).add(new int[]{v, weight});
            adj.get(v).add(new int[]{u, weight});
        }

        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder();
            for (int u = 0; u < n; u++) {
                sb.append(u).append(" -> ");
                for (int[] edge : adj.get(u)) {
                    sb.append("[").append(edge[0]).append(",").append(edge[1]).append("] ");
                }
                sb.append("\n");
            }
            return sb.toString();
        }
    }

    // ========================================================================
    // 3. DIJKSTRA'S ALGORITHM (Single Source Shortest Path)
    // ========================================================================

    static class DijkstraResult {
        int[] dist;
        int[] parent;

        DijkstraResult(int[] dist, int[] parent) {
            this.dist = dist;
            this.parent = parent;
        }

        // Reconstruct path from source to target
        List<Integer> getPath(int target) {
            List<Integer> path = new ArrayList<>();
            int current = target;
            while (current != -1) {
                path.add(0, current);
                current = parent[current];
            }
            return path;
        }

        @Override
        public String toString() {
            return "Distances: " + Arrays.toString(dist);
        }
    }

    // PITFALL: Skip stale entries in heap (check if d > dist[u])
    static DijkstraResult dijkstra(WeightedGraph graph, int start) {
        int n = graph.n;
        int[] dist = new int[n];
        int[] parent = new int[n];
        Arrays.fill(dist, Integer.MAX_VALUE);
        Arrays.fill(parent, -1);
        dist[start] = 0;

        // PriorityQueue: [distance, node]
        PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> Integer.compare(a[0], b[0]));
        pq.offer(new int[]{0, start});

        while (!pq.isEmpty()) {
            int[] top = pq.poll();
            int d = top[0], u = top[1];

            // PITFALL FIX: Skip stale entries
            if (d > dist[u]) {
                continue;
            }

            // Relax edges
            for (int[] edge : graph.adj.get(u)) {
                int v = edge[0], w = edge[1];

                if (dist[u] != Integer.MAX_VALUE && dist[u] + w < dist[v]) {
                    dist[v] = dist[u] + w;
                    parent[v] = u;
                    pq.offer(new int[]{dist[v], v});
                }
            }
        }

        return new DijkstraResult(dist, parent);
    }

    // Dijkstra with HashMap (for sparse graphs with unknown nodes)
    static int[] dijkstraMap(Map<Integer, List<int[]>> adj, int start, int maxNode) {
        int[] dist = new int[maxNode + 1];
        Arrays.fill(dist, Integer.MAX_VALUE);
        dist[start] = 0;

        PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> Integer.compare(a[0], b[0]));
        pq.offer(new int[]{0, start});

        while (!pq.isEmpty()) {
            int[] top = pq.poll();
            int d = top[0], u = top[1];

            if (d > dist[u]) continue;

            for (int[] edge : adj.getOrDefault(u, new ArrayList<>())) {
                int v = edge[0], w = edge[1];

                if (dist[u] != Integer.MAX_VALUE && dist[u] + w < dist[v]) {
                    dist[v] = dist[u] + w;
                    pq.offer(new int[]{dist[v], v});
                }
            }
        }

        return dist;
    }

    // ========================================================================
    // 4. BELLMAN-FORD ALGORITHM (Handles Negative Weights)
    // ========================================================================

    static class BellmanFordResult {
        int[] dist;
        boolean hasNegativeCycle;

        BellmanFordResult(int[] dist, boolean hasNegativeCycle) {
            this.dist = dist;
            this.hasNegativeCycle = hasNegativeCycle;
        }

        @Override
        public String toString() {
            if (hasNegativeCycle) {
                return "Negative cycle detected!";
            }
            return "Distances: " + Arrays.toString(dist);
        }
    }

    static BellmanFordResult bellmanFord(int n, List<Edge> edges, int start) {
        int[] dist = new int[n];
        Arrays.fill(dist, Integer.MAX_VALUE);
        dist[start] = 0;

        // Relax edges V-1 times
        for (int i = 0; i < n - 1; i++) {
            for (Edge e : edges) {
                if (dist[e.u] != Integer.MAX_VALUE && dist[e.u] + e.weight < dist[e.v]) {
                    dist[e.v] = dist[e.u] + e.weight;
                }
            }
        }

        // Check for negative cycle
        boolean hasNegativeCycle = false;
        for (Edge e : edges) {
            if (dist[e.u] != Integer.MAX_VALUE && dist[e.u] + e.weight < dist[e.v]) {
                hasNegativeCycle = true;
                break;
            }
        }

        return new BellmanFordResult(dist, hasNegativeCycle);
    }

    // K-stops problem: at most K stops (Bellman-Ford variant)
    // PITFALL: Use snapshot array, NOT recursion
    static int cheapestFlightWithKStops(int n, int[][] flights, int src, int dst, int k) {
        int[] prev = new int[n];
        int[] curr = new int[n];
        Arrays.fill(prev, Integer.MAX_VALUE);
        Arrays.fill(curr, Integer.MAX_VALUE);
        prev[src] = 0;

        for (int stops = 0; stops <= k; stops++) {
            curr = Arrays.copyOf(prev, n);

            for (int[] flight : flights) {
                int u = flight[0], v = flight[1], w = flight[2];
                if (prev[u] != Integer.MAX_VALUE) {
                    curr[v] = Math.min(curr[v], prev[u] + w);
                }
            }

            prev = curr;
        }

        return curr[dst] == Integer.MAX_VALUE ? -1 : curr[dst];
    }

    // ========================================================================
    // 5. FLOYD-WARSHALL (All-Pairs Shortest Path)
    // ========================================================================

    // PITFALL: Loop order MUST be k, i, j (not i, j, k)
    static int[][] floydWarshall(int n, int[][] edges) {
        int[][] dist = new int[n][n];

        // Initialize: distance from i to j
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                dist[i][j] = (i == j) ? 0 : Integer.MAX_VALUE / 2; // avoid overflow
            }
        }

        // Add edges
        for (int[] edge : edges) {
            dist[edge[0]][edge[1]] = edge[2];
        }

        // K is intermediate node (CRITICAL: k is outer loop)
        for (int k = 0; k < n; k++) {
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
                    dist[i][j] = Math.min(dist[i][j], dist[i][k] + dist[k][j]);
                }
            }
        }

        return dist;
    }

    // ========================================================================
    // 6. UNION-FIND (For Cycle Detection and MST)
    // ========================================================================

    static class UnionFind {
        int[] parent;
        int[] rank;

        UnionFind(int n) {
            parent = new int[n];
            rank = new int[n];
            for (int i = 0; i < n; i++) {
                parent[i] = i;
                rank[i] = 0;
            }
        }

        // Path compression
        int find(int x) {
            if (parent[x] != x) {
                parent[x] = find(parent[x]);
            }
            return parent[x];
        }

        // Union by rank
        boolean union(int x, int y) {
            int px = find(x);
            int py = find(y);

            if (px == py) {
                return false; // Already in same set
            }

            if (rank[px] < rank[py]) {
                parent[px] = py;
            } else if (rank[px] > rank[py]) {
                parent[py] = px;
            } else {
                parent[py] = px;
                rank[px]++;
            }

            return true; // Successfully merged
        }

        boolean connected(int x, int y) {
            return find(x) == find(y);
        }
    }

    // ========================================================================
    // 7. KRUSKAL'S ALGORITHM (Minimum Spanning Tree)
    // ========================================================================

    static class MST {
        int totalWeight;
        List<Edge> edges;

        MST(int totalWeight, List<Edge> edges) {
            this.totalWeight = totalWeight;
            this.edges = edges;
        }

        @Override
        public String toString() {
            return "MST Weight: " + totalWeight + "\nEdges: " + edges;
        }
    }

    static MST kruskal(int n, int[][] edgeArray) {
        List<Edge> edges = new ArrayList<>();
        for (int[] e : edgeArray) {
            edges.add(new Edge(e[0], e[1], e[2]));
        }

        // Sort edges by weight
        Collections.sort(edges);

        UnionFind uf = new UnionFind(n);
        int totalWeight = 0;
        List<Edge> mstEdges = new ArrayList<>();

        for (Edge e : edges) {
            if (uf.union(e.u, e.v)) {
                totalWeight += e.weight;
                mstEdges.add(e);
                if (mstEdges.size() == n - 1) break; // MST complete
            }
        }

        return new MST(totalWeight, mstEdges);
    }

    // ========================================================================
    // 8. PRIM'S ALGORITHM (Minimum Spanning Tree)
    // ========================================================================

    static MST prim(WeightedGraph graph) {
        int n = graph.n;
        boolean[] visited = new boolean[n];
        PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> Integer.compare(a[0], b[0]));
        // pq: [weight, node]

        visited[0] = true;
        for (int[] edge : graph.adj.get(0)) {
            pq.offer(new int[]{edge[1], edge[0]});
        }

        int totalWeight = 0;
        List<Edge> mstEdges = new ArrayList<>();

        while (!pq.isEmpty() && mstEdges.size() < n - 1) {
            int[] top = pq.poll();
            int w = top[0], v = top[1];

            if (visited[v]) continue; // Skip if already in MST

            visited[v] = true;
            totalWeight += w;

            // Add all edges from v
            for (int[] edge : graph.adj.get(v)) {
                int next = edge[0], weight = edge[1];
                if (!visited[next]) {
                    pq.offer(new int[]{weight, next});
                }
            }
        }

        return new MST(totalWeight, mstEdges);
    }

    // ========================================================================
    // 9. CYCLE DETECTION IN WEIGHTED GRAPH
    // ========================================================================

    static boolean hasCycleDirected(WeightedGraph graph) {
        int[] color = new int[graph.n]; // 0=WHITE, 1=GRAY, 2=BLACK

        for (int i = 0; i < graph.n; i++) {
            if (color[i] == 0) {
                if (hasCycleHelper(graph, i, color)) {
                    return true;
                }
            }
        }
        return false;
    }

    static boolean hasCycleHelper(WeightedGraph graph, int u, int[] color) {
        color[u] = 1; // GRAY - visiting

        for (int[] edge : graph.adj.get(u)) {
            int v = edge[0];

            if (color[v] == 1) {
                return true; // Back edge = cycle
            }
            if (color[v] == 0) {
                if (hasCycleHelper(graph, v, color)) {
                    return true;
                }
            }
        }

        color[u] = 2; // BLACK - done
        return false;
    }

    // ========================================================================
    // 10. TOPOLOGICAL SORT (For DAG)
    // ========================================================================

    static List<Integer> topologicalSort(WeightedGraph graph) {
        int[] indegree = new int[graph.n];

        for (int u = 0; u < graph.n; u++) {
            for (int[] edge : graph.adj.get(u)) {
                int v = edge[0];
                indegree[v]++;
            }
        }

        Queue<Integer> queue = new LinkedList<>();
        for (int i = 0; i < graph.n; i++) {
            if (indegree[i] == 0) {
                queue.add(i);
            }
        }

        List<Integer> order = new ArrayList<>();
        while (!queue.isEmpty()) {
            int u = queue.poll();
            order.add(u);

            for (int[] edge : graph.adj.get(u)) {
                int v = edge[0];
                indegree[v]--;
                if (indegree[v] == 0) {
                    queue.add(v);
                }
            }
        }

        // If order.size() < n, graph has cycle (not DAG)
        return (order.size() == graph.n) ? order : new ArrayList<>();
    }

    // ========================================================================
    // EXAMPLE PROBLEMS
    // ========================================================================

    // Problem 1: Network Delay Time (LeetCode 743)
    static int networkDelayTime(int[][] times, int n, int k) {
        WeightedGraph graph = new WeightedGraph(n + 1);
        for (int[] time : times) {
            graph.addEdge(time[0], time[1], time[2]);
        }

        DijkstraResult result = dijkstra(graph, k);
        int maxDist = 0;

        for (int i = 1; i <= n; i++) {
            if (result.dist[i] == Integer.MAX_VALUE) {
                return -1; // Some node unreachable
            }
            maxDist = Math.max(maxDist, result.dist[i]);
        }

        return maxDist;
    }

    // Problem 2: Cheapest Flights Within K Stops (LeetCode 787)
    static int findCheapestPrice(int n, int[][] flights, int src, int dst, int k) {
        return cheapestFlightWithKStops(n, flights, src, dst, k);
    }

    // Problem 3: Connecting Cities With Minimum Cost (MST)
    static int minimumCost(int n, int[][] connections) {
        MST mst = kruskal(n + 1, connections);
        return mst.totalWeight;
    }

    // ========================================================================
    // MAIN - TEST ALL ALGORITHMS
    // ========================================================================

    public static void main(String[] args) {
        System.out.println("=== WEIGHTED GRAPH ALGORITHMS ===\n");

        // Test 1: Dijkstra's Algorithm
        System.out.println("TEST 1: Dijkstra's Algorithm");
        WeightedGraph g1 = new WeightedGraph(5);
        g1.addEdge(0, 1, 4);
        g1.addEdge(0, 2, 2);
        g1.addEdge(1, 2, 1);
        g1.addEdge(1, 3, 5);
        g1.addEdge(2, 3, 8);
        g1.addEdge(2, 4, 10);
        g1.addEdge(3, 4, 2);

        DijkstraResult dijkResult = dijkstra(g1, 0);
        System.out.println("Graph:\n" + g1);
        System.out.println("Shortest distances from node 0:");
        System.out.println(dijkResult);
        System.out.println("Path to node 4: " + dijkResult.getPath(4));
        System.out.println();

        // Test 2: Network Delay Time
        System.out.println("TEST 2: Network Delay Time");
        int[][] times = {{1, 2, 1}, {2, 3, 2}, {1, 3, 4}};
        int delayTime = networkDelayTime(times, 3, 1);
        System.out.println("Input: times = [[1,2,1],[2,3,2],[1,3,4]], n=3, k=1");
        System.out.println("Output: " + delayTime);
        System.out.println();

        // Test 3: Bellman-Ford
        System.out.println("TEST 3: Bellman-Ford Algorithm");
        List<Edge> edges = Arrays.asList(
                new Edge(0, 1, 4),
                new Edge(0, 2, 2),
                new Edge(1, 2, 1),
                new Edge(1, 3, 5),
                new Edge(2, 3, 8),
                new Edge(2, 4, 10),
                new Edge(3, 4, 2)
        );
        BellmanFordResult bfResult = bellmanFord(5, edges, 0);
        System.out.println("Shortest distances from node 0:");
        System.out.println(bfResult);
        System.out.println();

        // Test 4: Kruskal's MST
        System.out.println("TEST 4: Kruskal's MST");
        int[][] connections = {{1, 2, 5}, {1, 3, 6}, {2, 3, 1}};
        MST mst = kruskal(4, connections);
        System.out.println("Connections: [[1,2,5],[1,3,6],[2,3,1]]");
        System.out.println(mst);
        System.out.println();

        // Test 5: Floyd-Warshall (All-Pairs)
        System.out.println("TEST 5: Floyd-Warshall (All-Pairs Shortest Path)");
        int n = 4;
        int[][] fw_edges = {
                {0, 1, 5},
                {0, 3, 10},
                {1, 2, 3},
                {2, 3, 1}
        };
        int[][] dist = floydWarshall(n, fw_edges);
        System.out.println("All-pairs shortest paths:");
        for (int i = 0; i < n; i++) {
            System.out.println(Arrays.toString(dist[i]));
        }
        System.out.println();

        // Test 6: K-Stops Problem
        System.out.println("TEST 6: Cheapest Flight with K Stops");
        int[][] flights = {{0, 1, 100}, {1, 2, 100}, {0, 2, 500}};
        int price = findCheapestPrice(3, flights, 0, 2, 1);
        System.out.println("Flights: [[0,1,100],[1,2,100],[0,2,500]]");
        System.out.println("Cheapest price from 0 to 2 with 1 stop: " + price);
        System.out.println();

        // Test 7: Cycle Detection
        System.out.println("TEST 7: Cycle Detection");
        WeightedGraph g2 = new WeightedGraph(3);
        g2.addEdge(0, 1, 1);
        g2.addEdge(1, 2, 2);
        // g2.addEdge(2, 0, 3); // uncomment for cycle
        System.out.println("Graph:\n" + g2);
        System.out.println("Has cycle: " + hasCycleDirected(g2));
    }
}