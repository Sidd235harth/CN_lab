import java.util.Scanner; // Used to read user input from the console

public class ford {
    // Stores shortest distance from the source vertex to each vertex (1-based index: 1..num_ver)
    private int[] D;

    // Total number of vertices in the graph
    private int num_ver;

    // Represents "infinity" (no direct edge or unreachable vertex yet)
    public static final int MAX_VALUE = 999;

    // Constructor: sets vertex count and allocates the distance array
    public ford(int num_ver) {
        this.num_ver = num_ver;
        D = new int[num_ver + 1]; // +1 allows indexing vertices from 1 to num_ver directly
    }

    // Runs the Bellman-Ford shortest path algorithm from 'source' using adjacency matrix 'A'
    public void BellmanFordEvaluation(int source, int[][] A) {
        // Step 1: Initialize all shortest distances to MAX_VALUE ("infinity")
        for (int node = 1; node <= num_ver; node++) {
            D[node] = MAX_VALUE;
        }
        // Distance from the source vertex to itself is always 0
        D[source] = 0;

        // Step 2: Relax all edges (num_ver - 1) times.
        // A simple shortest path in a graph with V vertices has at most (V - 1) edges.
        for (int node = 1; node <= num_ver - 1; node++) {
            // 'sn' = source node (start vertex of edge u -> v)
            for (int sn = 1; sn <= num_ver; sn++) {
                // 'dn' = destination node (end vertex of edge u -> v)
                for (int dn = 1; dn <= num_ver; dn++) {
                    // Check if a direct edge exists from sn to dn
                    if (A[sn][dn] != MAX_VALUE) {
                        // Relaxation check: is going through 'sn' shorter than current distance to 'dn'?
                        if (D[dn] > D[sn] + A[sn][dn]) {
                            D[dn] = D[sn] + A[sn][dn];
                        }
                    }
                }
            }
        }

        // Step 3: Check for negative-weight cycles.
        // If another pass can still shorten any distance after (V - 1) iterations,
        // a negative-weight cycle is present.
        boolean hasNegativeCycle = false;
        for (int sn = 1; sn <= num_ver; sn++) {
            for (int dn = 1; dn <= num_ver; dn++) {
                if (A[sn][dn] != MAX_VALUE) {
                    if (D[dn] > D[sn] + A[sn][dn]) {
                        System.out.println("The Graph contains negative edge cycle");
                        hasNegativeCycle = true;
                    }
                }
            }
        }

        // Print final shortest distances from 'source' to every vertex (if no cycle was flagged)
        if (!hasNegativeCycle) {
            for (int vertex = 1; vertex <= num_ver; vertex++) {
                System.out.println("distance of source " + source + " to " + vertex + " is " + D[vertex]);
            }
        }
    }

    public static void main(String[] args) {
        int num_ver = 0;
        int source;
        Scanner scanner = new Scanner(System.in);

        // Read total number of vertices
        System.out.println("Enter the number of vertices");
        num_ver = scanner.nextInt();

        // Adjacency matrix A[sn][dn] stores weight of directed edge sn -> dn
        int[][] A = new int[num_ver + 1][num_ver + 1];
        System.out.println("Enter the adjacency matrix");

        for (int sn = 1; sn <= num_ver; sn++) {
            for (int dn = 1; dn <= num_ver; dn++) {
                A[sn][dn] = scanner.nextInt();

                // Distance from a vertex to itself is 0
                if (sn == dn) {
                    A[sn][dn] = 0;
                    continue;
                }

                // Treat 0 input for non-diagonal entries as "no direct edge" (MAX_VALUE)
                if (A[sn][dn] == 0) {
                    A[sn][dn] = MAX_VALUE;
                }
            }
        }

        // Read starting/source vertex
        System.out.println("Enter the source vertex");
        source = scanner.nextInt();

        // Create object, run Bellman-Ford, and close Scanner
        ford b = new ford(num_ver);
        b.BellmanFordEvaluation(source, A);
        scanner.close();
    }
}
