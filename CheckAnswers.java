import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Compares MaxFlowFinder with the correct answer on 20,000 small random networks and counts the mistakes.
 *
 * The correct answer comes from the minimum cut: the cheapest set of pipes to remove so that nothing can
 * reach the finish. It always equals the maximum flow, and on small networks it can be found by trying
 * every way of splitting the points into two groups.
 */
public class CheckAnswers {

    public static void main(String[] args) {
        Random random = new Random(1);
        int networks = 20_000;
        int wrong = 0;
        for (int i = 0; i < networks; i++) {
            int nodes = 4 + random.nextInt(7);
            int[][] capacity = new int[nodes][nodes];
            List<List<int[]>> pipes = new ArrayList<>();
            for (int node = 0; node < nodes; node++) {
                pipes.add(new ArrayList<>());
            }
            for (int pipe = 0; pipe < nodes * 2; pipe++) {
                int from = random.nextInt(nodes);
                int to = random.nextInt(nodes);
                int amount = 1 + random.nextInt(9);
                if (from != to) {
                    pipes.get(from).add(new int[] {to, amount});
                    capacity[from][to] += amount;
                }
            }
            int answer = runMaxFlowFinder(pipes);
            int correct = minimumCut(capacity);
            if (answer > correct) {
                throw new AssertionError("Network " + i + ": found " + answer + ", but only " + correct + " fits");
            }
            if (answer < correct) {
                wrong++;
            }
        }
        System.out.println("Wrong on " + wrong + " of " + networks + " random networks.");
    }

    private static int runMaxFlowFinder(List<List<int[]>> pipes) {
        int nodes = pipes.size();
        MaxFlowFinder.network = new int[nodes][][];
        for (int node = 0; node < nodes; node++) {
            MaxFlowFinder.network[node] = pipes.get(node).toArray(new int[0][]);
        }
        MaxFlowFinder.nodesCount = nodes;
        MaxFlowFinder.sink = nodes - 1;
        MaxFlowFinder.maxFlow = 0;
        MaxFlowFinder.visited = new boolean[nodes];
        MaxFlowFinder.parent = new int[nodes];
        MaxFlowFinder.parentEdgeIndex = new int[nodes];
        MaxFlowFinder.queue = new ArrayDeque<>(nodes);
        MaxFlowFinder.findMaxFlow();
        return MaxFlowFinder.maxFlow;
    }

    private static int minimumCut(int[][] capacity) {
        int nodes = capacity.length;
        int best = Integer.MAX_VALUE;
        // Each bit says which group a point is in. The start is always in one, the finish in the other.
        for (int group = 1; group < 1 << (nodes - 1); group += 2) {
            int cut = 0;
            for (int from = 0; from < nodes; from++) {
                for (int to = 0; to < nodes; to++) {
                    if ((group >> from & 1) == 1 && (group >> to & 1) == 0) {
                        cut += capacity[from][to];
                    }
                }
            }
            best = Math.min(best, cut);
        }
        return best;
    }
}
