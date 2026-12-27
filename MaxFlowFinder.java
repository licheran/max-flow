import java.io.*;
import java.util.*;

public class MaxFlowFinder {
	
	
	/* 
	given s, where s is any node.
	given t, where t is any node with flow from s.
	given f, where f is the flow(or residual flow) from s to t.
	
	network[index(s)][[t1, f1], [t2, f2]...]
	*/
	static int[][][] network;
	static int nodesCount;
	static int source = 0;
	static int sink;
	static int maxFlow = 0;
	static String filename;
	static double tts;
	
	static boolean[] visited;
	static int[] parent; // Parent node for each visited node
    static int[] parentEdgeIndex; // Which edge was used to reach this node from parent
	
	static ArrayDeque<Integer> queue;
	static boolean printResults = true;
	static String printStr;
	
	public static void main(String[] args){
		
		if (args.length != 1) {
            System.err.println("Usage: java MaxFlowFinder <filename>");
            return;
        }

        filename = args[0];

        try {
            parseFileToNetwork(filename);
			
			visited = new boolean[nodesCount];
			parent = new int[nodesCount];
			parentEdgeIndex = new int[nodesCount];
			queue = new ArrayDeque<>(nodesCount);

            // For now, just show a confirmation
            System.out.println("Network loaded successfully with " + network.length + " nodes.");

			long start;
			long end;
			
            if (printResults) {
				start = System.nanoTime();
				findMaxFlowWResults();
				end = System.nanoTime();
			} else {
				start = System.nanoTime();
				findMaxFlow();
				end = System.nanoTime();
			}
			
			tts = (end - start) / 1_000_000_000.0;

            System.out.println("Max flow is: " + maxFlow);
            System.out.printf("Time to solve: %.6f seconds\n", tts);
			
			saveResults();

        } catch (IOException e) {
            System.err.println("Error reading file: " + e.getMessage());
        }
	}
	
    public static void parseFileToNetwork(String filename) throws IOException {
        BufferedReader reader = new BufferedReader(new FileReader("file/" + filename));
        String line;

        // First line: number of nodes
        line = reader.readLine();
        nodesCount = Integer.parseInt(line.trim());
		sink = nodesCount - 1;

		List<int[]>[] file = new ArrayList[nodesCount];
		for (int i = 0; i < nodesCount; i++) {
			file[i] = new ArrayList<>();
		}

		// 2. Read connections
		while ((line = reader.readLine()) != null) {
			String[] parts = line.trim().split("\\s+");
			int from = Integer.parseInt(parts[0]);
			int to = Integer.parseInt(parts[1]);
			int flow = Integer.parseInt(parts[2]);
			file[from].add(new int[]{to, flow});
		}
		
        // Initialize empty network
        network = new int[nodesCount][][];
		for (int i = 0; i < nodesCount; i++) {
			List<int[]> connections = file[i];
			network[i] = connections.toArray(new int[connections.size()][]);
		}

		file = null;
        reader.close();
    }
	
	public static boolean bfs() {
		Arrays.fill(visited, false);
        Arrays.fill(parent, -1);
		queue.clear();
		
        queue.addLast(source);
        visited[source] = true;

        while (!queue.isEmpty()) {
            int current = queue.removeFirst();
            for (int i = 0; i < network[current].length; i++) {
                int[] edge = network[current][i];
                int next = edge[0];
                int capacity = edge[1];

                if (!visited[next] && capacity > 0) {
                    visited[next] = true;
                    parent[next] = current;
                    parentEdgeIndex[next] = i;
                    queue.addLast(next);

                    if (next == sink) {
                        return true; // Found path to sink
                    }
                }
            }
        }

        return false; // No path to sink
    }

    public static void findMaxFlow() {
        while (bfs()) {
            // Find bottleneck capacity along the path
            int pathFlow = Integer.MAX_VALUE;
            int v = sink;
            while (v != source) {
                int u = parent[v];
                int edgeIdx = parentEdgeIndex[v];
                pathFlow = Math.min(pathFlow, network[u][edgeIdx][1]); // Capacity
                v = u;
            }
			

            // Update capacities (subtract flow along path)
            v = sink;
            while (v != source) {
                int u = parent[v];
                int edgeIdx = parentEdgeIndex[v];
                network[u][edgeIdx][1] -= pathFlow; // Subtract flow

                v = u;
            }
			

            maxFlow += pathFlow;
        }
    }
	
	public static void findMaxFlowWResults() {
        while (bfs()) {
            // Find bottleneck capacity along the path
            int pathFlow = Integer.MAX_VALUE;
            int v = sink;
            while (v != source) {
                int u = parent[v];
                int edgeIdx = parentEdgeIndex[v];
                pathFlow = Math.min(pathFlow, network[u][edgeIdx][1]); // Capacity
                v = u;
            }
			
			printStr = "Flow: " + pathFlow + " |  Path: ";

            // Update capacities (subtract flow along path)
            v = sink;
            while (v != source) {
				printStr += v + " <- ";
                int u = parent[v];
                int edgeIdx = parentEdgeIndex[v];
                network[u][edgeIdx][1] -= pathFlow; // Subtract flow

                v = u;
            }
			
			System.out.println(printStr + "0");

            maxFlow += pathFlow;
        }
    }
	
	public static void saveResults() {
		
		try {
			// Ensure results folder exists
			File resultsFolder = new File("results");
			if (!resultsFolder.exists()) {
				resultsFolder.mkdirs();
			}

			// Build the output filename
			String outputFileName = "results/" + new File(filename).getName().replace(".txt", "") + "_results.txt";

			BufferedWriter writer = new BufferedWriter(new FileWriter(outputFileName));

			writer.write("Input File: " + filename);
			writer.newLine();
			writer.write("Number of Nodes: " + nodesCount);
			writer.newLine();
			writer.write("Maximum Flow: " + maxFlow);
			writer.newLine();
			writer.write(String.format("Time to Solve: %.8f seconds", tts));
			writer.newLine();

			writer.flush();
			writer.close();

			System.out.println("Results saved successfully to " + outputFileName);

		} catch (IOException e) {
			System.err.println("Error saving results: " + e.getMessage());
		}
	}
}