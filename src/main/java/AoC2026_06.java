import static java.util.stream.Collectors.toMap;

import com.github.pareronia.aoc.Grid;
import com.github.pareronia.aoc.Grid.Cell;
import com.github.pareronia.aoc.GridBuilder;
import com.github.pareronia.aoc.IntGrid;
import com.github.pareronia.aoc.IntegerSequence.Range;
import com.github.pareronia.aoc.StringOps;
import com.github.pareronia.aoc.StringOps.StringSplit;
import com.github.pareronia.aoc.solution.Sample;
import com.github.pareronia.aoc.solution.Samples;
import com.github.pareronia.aoc.solution.SolutionBase;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

@SuppressWarnings({"PMD.ClassNamingConventions", "PMD.NoPackage"})
public final class AoC2026_06 extends SolutionBase<IntGrid, Long, String> {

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
    protected IntGrid parseInput(final List<String> inputs) {
        final Map<Integer, Set<Integer>> edges = new HashMap<>();
        for (final String line : inputs) {
            final StringSplit split = StringOps.splitOnce(line, "-");
            final int node = Integer.parseInt(split.left());
            for (final String n : split.right().split(",")) {
                final int nxt = Integer.parseInt(n);
                edges.computeIfAbsent(node, k -> new HashSet<>()).add(nxt);
                edges.computeIfAbsent(nxt, k -> new HashSet<>()).add(node);
            }
        }
        return GridBuilder.build(edges);
    }

    @Override
    public Long solvePart1(final IntGrid grid) {
        return (long) grid.getValue(Cell.at(grid.getMaxRowIndex() / 2, grid.getMaxColIndex() / 2));
    }

    @Override
    public String solvePart2(final IntGrid grid) {
        final Map<Integer, Cell> given =
                Map.of(1, Cell.at(47, 30), 2, Cell.at(29, 59), 3, Cell.at(56, 35));
        return this.part2(grid, given, 2026);
    }

    private String part2(final IntGrid grid, final Map<Integer, Cell> given, final int target) {
        final Cell d12 = getDistance(given, 1, 2);
        final Cell d13 = getDistance(given, 1, 3);
        final Iterator<Grid<Integer>> permutations = grid.getPermutations();
        while (permutations.hasNext()) {
            final IntGrid grid2 = (IntGrid) permutations.next();
            final Map<Integer, Cell> points =
                    Range.between(1, 3).stream()
                            .collect(toMap(i -> i, i -> grid2.getAllEqualTo(i).findFirst().get()));
            final Cell test12 = getDistance(points, 1, 2);
            final Cell test13 = getDistance(points, 1, 3);
            if (d12.equals(test12) && d13.equals(test13)) {
                final Cell ans = grid2.findAllMatching(v -> v == target).findFirst().get();
                return "%d,%d"
                        .formatted(
                                given.get(1).getRow() + ans.getRow() - points.get(1).getRow(),
                                given.get(1).getCol() + ans.getCol() - points.get(1).getCol());
            }
        }
        throw new IllegalStateException("Unsolvable");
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
        final IntGrid inputs = test.parseInput(StringOps.splitLines(TEST));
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
