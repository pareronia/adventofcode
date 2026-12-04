import com.github.pareronia.aoc.CharGrid;
import com.github.pareronia.aoc.Grid.Cell;
import com.github.pareronia.aoc.solution.Sample;
import com.github.pareronia.aoc.solution.Samples;
import com.github.pareronia.aoc.solution.SolutionBase;

import java.util.List;
import java.util.stream.Stream;

@SuppressWarnings({"PMD.ClassNamingConventions", "PMD.NoPackage"})
public final class AoC2026_03 extends SolutionBase<AoC2026_03.Forest, Long, Long> {

    private static final char TREE = '#';

    private AoC2026_03(final boolean debug) {
        super(debug);
    }

    public static AoC2026_03 create() {
        return new AoC2026_03(false);
    }

    public static AoC2026_03 createDebug() {
        return new AoC2026_03(true);
    }

    @Override
    protected Forest parseInput(final List<String> inputs) {
        return new Forest(inputs);
    }

    @Override
    public Long solvePart1(final Forest forest) {
        return forest.trees().mapToLong(forest::countAxisAlignedSquares).sum();
    }

    @Override
    public Long solvePart2(final Forest forest) {
        return forest.trees()
                .mapToLong(
                        tree ->
                                forest.countAxisAlignedSquares(tree)
                                        + forest.countRotatedSquares(tree))
                .sum();
    }

    @SuppressWarnings("PMD.AvoidDuplicateLiterals")
    @Samples({
        @Sample(method = "part1", input = TEST1, expected = "2"),
        @Sample(method = "part1", input = TEST2, expected = "2"),
        @Sample(method = "part1", input = TEST3, expected = "2"),
        @Sample(method = "part1", input = TEST4, expected = "2"),
        @Sample(method = "part1", input = TEST5, expected = "5"),
        @Sample(method = "part1", input = TEST6, expected = "30"),
        @Sample(method = "part2", input = TEST7, expected = "1"),
        @Sample(method = "part2", input = TEST8, expected = "1"),
        @Sample(method = "part2", input = TEST9, expected = "1"),
        @Sample(method = "part2", input = TEST10, expected = "1"),
        @Sample(method = "part2", input = TEST11, expected = "6"),
        @Sample(method = "part2", input = TEST12, expected = "6"),
        @Sample(method = "part2", input = TEST13, expected = "5"),
        @Sample(method = "part2", input = TEST14, expected = "196"),
    })
    public static void main(final String[] args) throws Exception {
        create().run();
    }

    private static final String TEST1 =
            """
            #..#
            .##.
            .##.
            #..#
            """;
    private static final String TEST2 =
            """
            #...#
            .....
            ..#.#
            .....
            #.#.#
            """;
    private static final String TEST3 =
            """
            #...#..
            .......
            ..#...#
            .......
            #...#..
            .......
            ..#...#
            """;
    private static final String TEST4 =
            """
            .##..
            .##.#
            .....
            #.##.
            ..##.
            """;
    private static final String TEST5 =
            """
            #.#.#
            .....
            #.#.#
            .....
            #.#.#
            """;
    private static final String TEST6 =
            """
            #####
            #####
            #####
            #####
            #####
            """;
    private static final String TEST7 =
            """
            #...#
            .....
            .....
            .....
            #...#
            """;
    private static final String TEST8 =
            """
            .#...
            ....#
            .....
            #....
            ...#.
            """;
    private static final String TEST9 =
            """
            ..#..
            .....
            #...#
            .....
            ..#..
            """;
    private static final String TEST10 =
            """
            ....#..
            .......
            #......
            .......
            ......#
            .......
            ..#....
            """;
    private static final String TEST11 =
            """
            #..#..#
            .......
            .......
            #..#..#
            .......
            .......
            #..#..#
            """;
    private static final String TEST12 =
            """
            ..#....
            ....#..
            .#....#
            ...#...
            #....#.
            ..#....
            ....#..
            """;
    private static final String TEST13 =
            """
            #.###
            .##.#
            ##.##
            .#.#.
            .##.#
            """;
    private static final String TEST14 =
            """
            #######
            #######
            #######
            #######
            #######
            #######
            #######
            """;

    record Forest(List<String> forest) {

        public Stream<Cell> trees() {
            return new CharGrid(forest).getAllEqualTo(TREE);
        }

        public long countAxisAlignedSquares(final Cell tree) {
            final int sz = this.forest.size();
            final int r = tree.getRow();
            final int c = tree.getCol();
            long ans = 0L;
            for (int cc = 1; cc < sz - c; cc++) {
                if (r + cc < sz
                        && c + cc < sz
                        && this.forest.get(r).charAt(c + cc) == TREE
                        && this.forest.get(r + cc).charAt(c) == TREE
                        && this.forest.get(r + cc).charAt(c + cc) == TREE) {
                    ans++;
                }
            }
            return ans;
        }

        public long countRotatedSquares(final Cell tree) {
            final int sz = this.forest.size();
            final int r = tree.getRow();
            final int c = tree.getCol();
            long ans = 0L;
            for (int cc = 1; cc < sz - c; cc++) {
                for (int rr = 1; rr < sz - r; rr++) {
                    final int rr1 = r + rr;
                    final int cc1 = c + cc;
                    final int rr2 = rr1 + cc;
                    final int cc2 = cc1 - rr;
                    final int rr3 = rr2 - rr;
                    final int cc3 = cc2 - cc;
                    if (rr1 < sz
                            && cc1 < sz
                            && rr2 < sz
                            && cc2 >= 0
                            && rr3 >= 0
                            && cc3 >= 0
                            && forest.get(rr1).charAt(cc1) == TREE
                            && forest.get(rr2).charAt(cc2) == TREE
                            && forest.get(rr3).charAt(cc3) == TREE) {
                        ans++;
                    }
                }
            }
            return ans;
        }
    }
}
