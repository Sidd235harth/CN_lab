import java.util.Scanner; // Imports Scanner to read input from the keyboard

public class Ford {
    // Stores the shortest known distance from the source vertex to each vertex (index 1..numVer)
    private final int[] dist;

    // Total number of vertices in the graph
    private final int numVer;

    // Large value representing "infinity" (no path yet); kept below Integer.MAX_VALUE to avoid overflow
    public static final int INF = 1_000_000_000;

    // Constructor: sets up the vertex count and allocates the distance array (1-based indexing)
    public Ford(int numVer) {
        this.numVer = numVer;
        this.dist = new int[numVer + 1]; // +1 so we can use vertices 1 to numVer directly
    }

    // Runs Bellman-Ford from 'source' using adjacency matrix 'adj' where adj[u][v] is weight of edge u -> v
    public void bellmanFordEvaluation(int source, int[][] adj) {
        // Step 1: Initialize all distances to INF ("infinity")
        for (int i = 1; i <= numVer; i++) {
            dist[i] = INF;
        }
        // Distance from the source vertex to itself is always 0
        dist[source] = 0;

        // Step 2: Relax all edges (V - 1) times.
        // Why V - 1? A simple shortest path without cycles has at most (V - 1) edges.
        for (int iter = 1; iter <= numVer - 1; iter++) {
            boolean updated = false; // Tracks if any distance changed in this pass

            // Loop over every possible start vertex 'u'
            for (int u = 1; u <= numVer; u++) {
                // If 'u' is still unreachable, we cannot find shorter paths through 'u' yet
                if (dist[u] == INF) continue;

                // Loop over every possible end vertex 'v'
                for (int v = 1; v <= numVer; v++) {
                    // Check if edge u -> v exists AND going u -> v gives a shorter path to 'v'
                    if (adj[u][v] != INF && dist[u] + adj[u][v] < dist[v]) {
                        dist[v] = dist[u] + adj[u][v]; // Update ("relax") shortest distance to 'v'
                        updated = true;
                    }
                }
            }

            // Early exit: if no distance changed in a full pass, shortest paths are already final
            if (!updated) break;
        }

        // Step 3: Negative-weight cycle check.
        // After (V - 1) passes, no distance should shrink further unless a negative cycle is reachable.
        boolean hasNegativeCycle = false;
        for (int u = 1; u <= numVer; u++) {
            if (dist[u] == INF) continue; // Ignore vertices not reachable from source
            for (int v = 1; v <= numVer; v++) {
                // If we can still reduce dist[v], a negative-weight cycle exists
                if (adj[u][v] != INF && dist[u] + adj[u][v] < dist[v]) {
                    hasNegativeCycle = true;
                    break;
                }
            }
            if (hasNegativeCycle) break;
        }

        // If a negative cycle exists, shortest paths are undefined, so report and stop
        if (hasNegativeCycle) {
            System.out.println("The graph contains a negative-weight cycle.");
            return;
        }

        // Print the final shortest distance from 'source' to every vertex
        for (int vertex = 1; vertex <= numVer; vertex++) {
            if (dist[vertex] == INF) {
                System.out.println("Distance from source " + source + " to " + vertex + " is INF (unreachable)");
            } else {
                System.out.println("Distance from source " + source + " to " + vertex + " is " + dist[vertex]);
            }
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // Read number of vertices
        System.out.print("Enter the number of vertices: ");
        int numVer = scanner.nextInt();

        // Create a 2D array to store edge weights between pairs of vertices
        int[][] adj = new int[numVer + 1][numVer + 1];
        System.out.println("Enter the adjacency matrix (use 0 for no direct edge):");

        // Read row by row (u = source of edge, v = destination of edge)
        for (int u = 1; u <= numVer; u++) {
            for (int v = 1; v <= numVer; v++) {
                int weight = scanner.nextInt();

                if (u == v) {
                    adj[u][v] = 0; // Distance from a vertex to itself is 0
                } else if (weight == 0) {
                    adj[u][v] = INF; // Treat 0 input (for u != v) as "no direct edge"
                } else {
                    adj[u][v] = weight; // Store actual edge weight (can be positive or negative)
                }
            }
        }

        // Read starting/source vertex
        System.out.print("Enter the source vertex (1 to " + numVer + "): ");
        int source = scanner.nextInt();

        // Basic validation so array access stays within bounds
        if (source < 1 || source > numVer) {
            System.out.println("Invalid source vertex.");
            scanner.close();
            return;
        }

        // Create a Ford object, run the algorithm, and close the Scanner
        Ford ford = new Ford(numVer);
        ford.bellmanFordEvaluation(source, adj);
        scanner.close();
    }
}
