import static java.util.stream.Collectors.toSet;

import com.github.pareronia.aoc.Grid.Cell;
import com.github.pareronia.aoc.IntGrid;
import com.github.pareronia.aoc.StringOps;
import com.github.pareronia.aoc.StringOps.StringSplit;
import com.github.pareronia.aoc.graph.BFS;
import com.github.pareronia.aoc.solution.Sample;
import com.github.pareronia.aoc.solution.Samples;
import com.github.pareronia.aoc.solution.SolutionBase;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

@SuppressWarnings({"PMD.ClassNamingConventions", "PMD.NoPackage"})
public final class AoC2026_06 extends SolutionBase<Map<Integer, Set<Integer>>, Long, String> {

    private AoC2026_06(final boolean debug) {
        super(debug);
    }

    public static AoC2026_06 create() {
        return new AoC2026_06(false);
    }

    public static AoC2026_06 createDebug() {
        return new AoC2026_06(true);
    }

    @Override
    @SuppressWarnings("PMD.AvoidInstantiatingObjectsInLoops")
    protected Map<Integer, Set<Integer>> parseInput(final List<String> inputs) {
        final Map<Integer, Set<Integer>> edges = new HashMap<>();
        for (final String line : inputs) {
            final StringSplit split = StringOps.splitOnce(line, "-");
            for (final String n : split.right().split(",")) {
                edges.computeIfAbsent(Integer.parseInt(split.left()), k -> new HashSet<>())
                        .add(Integer.parseInt(n));
                edges.computeIfAbsent(Integer.parseInt(n), k -> new HashSet<>())
                        .add(Integer.parseInt(split.left()));
            }
        }
        return edges;
    }

    @Override
    @SuppressWarnings("PMD.AvoidLiteralsInIfCondition")
    public Long solvePart1(final Map<Integer, Set<Integer>> edges) {
        final Set<Integer> corners =
                edges.keySet().stream().filter(k -> edges.get(k).size() == 2).collect(toSet());
        for (final int n : edges.keySet()) {
            if (corners.contains(n)) {
                continue;
            }
            final Map<Integer, Integer> dists =
                    BFS.full(n, corners::contains, node -> edges.get(node).stream());
            if (dists.values().stream().distinct().count() == 1) {
                return (long) n;
            }
        }
        throw new IllegalStateException("Unsolvable");
    }

    private String part2(
            final Map<Integer, Set<Integer>> edges,
            final Map<Integer, Cell> given,
            final int target) {
        final Set<Integer> corners =
                edges.keySet().stream().filter(k -> edges.get(k).size() == 2).collect(toSet());
        final int[][] tmp = buildGrid(edges, corners);
        IntGrid grid = new IntGrid(tmp);
        final Cell d12 = getDistance(given, 1, 2);
        final Cell d13 = getDistance(given, 1, 3);
        final Iterator<IntGrid> permutations = grid.getPermutations();
        final Map<Integer, Cell> points = new HashMap<>();
        while (permutations.hasNext()) {
            grid = permutations.next();
            for (int i = 1; i <= 3; i++) {
                points.put(i, grid.getAllEqualTo(i).findFirst().get());
            }
            final Cell test12 = getDistance(points, 1, 2);
            final Cell test13 = getDistance(points, 1, 3);
            final IntGrid grid2 = grid;
            if (d12.equals(test12) && d13.equals(test13)) {
                final Cell ans =
                        grid2.getCells()
                                .filter(c -> grid2.getValues()[c.getRow()][c.getCol()] == target)
                                .findFirst()
                                .get();
                final int dr = ans.getRow() - points.get(1).getRow();
                final int dc = ans.getCol() - points.get(1).getCol();
                return "%d,%d".formatted(given.get(1).getRow() + dr, given.get(1).getCol() + dc);
            }
            points.clear();
        }
        throw new IllegalStateException("Unsolvable");
    }

    @Override
    public String solvePart2(final Map<Integer, Set<Integer>> edges) {
        final Map<Integer, Cell> given =
                Map.of(1, Cell.at(47, 30), 2, Cell.at(29, 59), 3, Cell.at(56, 35));
        return this.part2(edges, given, 2026);
    }

    @SuppressWarnings({"PMD.CognitiveComplexity", "PMD.AvoidInstantiatingObjectsInLoops"})
    private int[][] buildGrid(final Map<Integer, Set<Integer>> edges, final Set<Integer> corners) {
        final List<Integer> firstRow = new ArrayList<>();
        int currentNode = corners.stream().findFirst().get();
        firstRow.add(currentNode);

        int previousNode = currentNode;
        currentNode = edges.get(previousNode).stream().findFirst().get();

        while (edges.get(currentNode).size() > 2) {
            firstRow.add(currentNode);
            for (final int n : edges.get(currentNode)) {
                if (n != previousNode && edges.get(n).size() < 4) {
                    previousNode = currentNode;
                    currentNode = n;
                    break;
                }
            }
        }
        firstRow.add(currentNode);

        final List<List<Integer>> grid = new ArrayList<>();
        grid.add(new ArrayList<>(firstRow));

        final boolean[] visited =
                new boolean
                        [edges.keySet().stream().mapToInt(Integer::intValue).max().getAsInt() + 1];
        final int rowWidth = firstRow.size();
        final int numRows = edges.size() / rowWidth;

        List<Integer> currentRow = firstRow;
        for (int i = 0; i < numRows - 1; i++) {
            for (final int node : currentRow) {
                visited[node] = true;
            }

            final List<Integer> nextRow = new ArrayList<>();
            for (final int node : currentRow) {
                for (final int neighbor : edges.get(node)) {
                    if (!visited[neighbor]) {
                        nextRow.add(neighbor);
                        break;
                    }
                }
            }

            grid.add(new ArrayList<>(nextRow));
            currentRow = nextRow;
        }

        final int[][] result = new int[grid.size()][rowWidth];
        for (int i = 0; i < grid.size(); i++) {
            for (int j = 0; j < rowWidth; j++) {
                result[i][j] = grid.get(i).get(j);
            }
        }

        return result;
    }

    private Cell getDistance(final Map<Integer, Cell> points, final int from, final int to) {
        return Cell.at(
                points.get(from).getRow() - points.get(to).getRow(),
                points.get(from).getCol() - points.get(to).getCol());
    }

    @Samples({
        @Sample(method = "part1", input = TEST, expected = "6"),
    })
    public static void main(final String[] args) throws Exception {
        final AoC2026_06 test = createDebug();
        final Map<Integer, Set<Integer>> inputs = test.parseInput(StringOps.splitLines(TEST));
        final Map<Integer, Cell> given =
                Map.of(1, Cell.at(11, 20), 2, Cell.at(10, 22), 3, Cell.at(12, 20));
        assert "12,22".equals(test.part2(inputs, given, 7));

        create().run();
    }

    private static final String TEST =
            """
            7-8
            6-9,8
            1-4,6
            5-7,6,2
            9-2,4
            3-1
            8-3
            """;
}
