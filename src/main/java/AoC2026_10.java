import static com.github.pareronia.aoc.itertools.IterTools.zip;

import static java.util.stream.Collectors.toMap;

import com.github.pareronia.aoc.CharGrid;
import com.github.pareronia.aoc.Grid.Cell;
import com.github.pareronia.aoc.StringOps;
import com.github.pareronia.aoc.geometry.Direction;
import com.github.pareronia.aoc.graph.AStar;
import com.github.pareronia.aoc.graph.BFS;
import com.github.pareronia.aoc.solution.Sample;
import com.github.pareronia.aoc.solution.Samples;
import com.github.pareronia.aoc.solution.SolutionBase;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

@SuppressWarnings({"PMD.ClassNamingConventions", "PMD.NoPackage"})
public final class AoC2026_10 extends SolutionBase<List<AoC2026_10.Region>, Long, Long> {

    private AoC2026_10(final boolean debug) {
        super(debug);
    }

    public static AoC2026_10 create() {
        return new AoC2026_10(false);
    }

    public static AoC2026_10 createDebug() {
        return new AoC2026_10(true);
    }

    @Override
    protected List<Region> parseInput(final List<String> inputs) {
        return StringOps.toBlocks(inputs).stream().map(Region::fromInput).toList();
    }

    @Override
    public Long solvePart1(final List<Region> regions) {
        return regions.stream().map(this::solveRegion1).reduce(1L, (a, b) -> a * b);
    }

    @Override
    public Long solvePart2(final List<Region> regions) {
        return regions.stream().map(this::solveRegion2).reduce(1L, (a, b) -> a * b);
    }

    private long solveRegion1(final Region region) {
        return zip(region.starts, region.ends).stream()
                .mapToLong(
                        zip ->
                                BFS.execute(
                                        zip.first(),
                                        node -> node.equals(zip.second()),
                                        region::moveRobotIndividually))
                .sum();
    }

    private long solveRegion2(final Region region) {
        final Map<Cell, Long> dists = region.getDistances();
        return AStar.distance(
                region.starts,
                node -> node.equals(region.ends),
                region::moveRobotsTogether,
                (node, nxt) -> 1L,
                (node, nxt) -> nxt.stream().mapToLong(dists::get).max().getAsLong());
    }

    @Samples({
        @Sample(method = "part1", input = TEST, expected = "48384"),
        @Sample(method = "part2", input = TEST, expected = "11424"),
    })
    public static void main(final String[] args) throws Exception {
        create().run();
    }

    private static final String TEST =
            """
            ###################
            #@#...#@....#@....#
            #.#.#.#.###.#.#####
            #...#.#.#.#.#.#...#
            #.#####.#.#.#.#.#.#
            #....S#...#S#...#S#
            ###################

            #########################
            #@..#.#@....#@..#.#@....#
            #.###.#.#####.#.#.#####.#
            #.....#.#...#.#.#.#.#...#
            #####.#.#.###.###.#.#.###
            #....S#....S#....S#....S#
            #########################

            #########################
            #@..#...#@....#.#@......#
            #.#.#.#.#.#####.#.#.#####
            #.#...#.#.#.....#.#.....#
            #.#######.#.###.#.#####.#
            #...#...#.#...#.#.#...#.#
            #.#.#.###.###.#.#.###.#.#
            #.#....S#.....#S#...#..S#
            #########################
            """;

    record Region(CharGrid grid, List<Cell> starts, List<Cell> ends) {

        private static final char CRYSTAL = '#';
        private static final char ROBOT = '@';
        private static final char SHELTER = 'S';

        public static Region fromInput(final List<String> strings) {
            final CharGrid grid = CharGrid.from(strings);
            final List<Cell> starts = grid.getAllEqualTo(ROBOT).toList();
            final List<Cell> ends = grid.getAllEqualTo(SHELTER).toList();
            return new Region(grid, starts, ends);
        }

        public Map<Cell, Long> getDistances() {
            final Map<Cell, Long> dists = this.ends.stream().collect(toMap(e -> e, e -> 0L));
            final Deque<Cell> q = new ArrayDeque<>(this.ends);
            while (!q.isEmpty()) {
                final Cell node = q.poll();
                this.grid
                        .getCapitalNeighbours(node)
                        .filter(nxt -> this.grid.getValue(nxt) != CRYSTAL)
                        .filter(nxt -> !dists.containsKey(nxt))
                        .forEach(
                                nxt -> {
                                    dists.put(nxt, dists.get(node) + 1);
                                    q.add(nxt);
                                });
            }
            return dists;
        }

        public Stream<Cell> moveRobotIndividually(final Cell robot) {
            return this.grid
                    .getCapitalNeighbours(robot)
                    .filter(nxt -> this.grid.getValue(nxt) != CRYSTAL);
        }

        public Stream<List<Cell>> moveRobotsTogether(final List<Cell> robots) {
            return Direction.CAPITAL.stream()
                    .map(
                            direction ->
                                    robots.stream()
                                            .map(
                                                    n -> {
                                                        final Cell nxt = n.at(direction);
                                                        if (this.grid.getValue(nxt) == CRYSTAL) {
                                                            return n;
                                                        } else {
                                                            return nxt;
                                                        }
                                                    })
                                            .toList());
        }
    }
}
