import static java.util.stream.Collectors.toMap;

import com.github.pareronia.aoc.CharGrid;
import com.github.pareronia.aoc.Grid.Cell;
import com.github.pareronia.aoc.IntegerSequence.Range;
import com.github.pareronia.aoc.StringOps;
import com.github.pareronia.aoc.geometry.Direction;
import com.github.pareronia.aoc.geometry.Turn;
import com.github.pareronia.aoc.graph.BFS;
import com.github.pareronia.aoc.itertools.IterTools;
import com.github.pareronia.aoc.itertools.Pair;
import com.github.pareronia.aoc.solution.Sample;
import com.github.pareronia.aoc.solution.Samples;
import com.github.pareronia.aoc.solution.SolutionBase;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Set;

@SuppressWarnings({"PMD.ClassNamingConventions", "PMD.NoPackage"})
public final class AoC2026_12 extends SolutionBase<Map<String, AoC2026_12.Room>, Long, String> {

    private AoC2026_12(final boolean debug) {
        super(debug);
    }

    public static AoC2026_12 create() {
        return new AoC2026_12(false);
    }

    public static AoC2026_12 createDebug() {
        return new AoC2026_12(true);
    }

    @Override
    protected Map<String, Room> parseInput(final List<String> inputs) {
        final List<List<String>> blocks = StringOps.toBlocks(inputs);
        return Range.rangeClosed(0, blocks.size(), 4).stream()
                .collect(
                        toMap(
                                i -> blocks.get(i).get(0).substring(6, 7),
                                i -> Room.fromInput(blocks.get(i + 1), blocks.get(i + 2))));
    }

    @Override
    public Long solvePart1(final Map<String, Room> rooms) {
        return this.find(rooms, "T", 9, Direction.LEFT, Direction.RIGHT);
    }

    private final Map<String, Long> cache = new HashMap<>();

    private record Node(Cell cell, Direction direction) {}

    private record State(long cost, Node node) implements Comparable<State> {

        @Override
        public int compareTo(final State other) {
            return Long.compare(this.cost, other.cost);
        }
    }

    @SuppressWarnings({"PMD.OnlyOneReturn", "PMD.CognitiveComplexity", "PMD.CyclomaticComplexity"})
    private Long find(
            final Map<String, Room> rooms,
            final String room,
            final int level,
            final Direction start,
            final Direction end) {
        final String key = "%s/%d/%s/%s".formatted(room, level, start, end);
        if (this.cache.containsKey(key)) {
            return this.cache.get(key);
        }
        if (level == 0) {
            final Long ans = rooms.get(room).costs().get(Pair.of(start, end));
            this.cache.put(key, ans);
            return ans;
        } else {
            final Queue<State> q = new PriorityQueue<>();
            final int h = rooms.get(room).recursive().getWidth();
            final Set<Node> ends = new HashSet<>();
            for (int i = 0; i < rooms.get(room).recursive().getHeight(); i++) {
                final Cell startCell =
                        switch (start) {
                            case Direction.LEFT -> Cell.at(i, 0);
                            case Direction.RIGHT -> Cell.at(i, h - 1);
                            case Direction.UP -> Cell.at(0, i);
                            case Direction.DOWN -> Cell.at(h - 1, i);
                            default ->
                                    throw new IllegalArgumentException(
                                            "Unexpected value: " + start);
                        };
                q.add(new State(0, new Node(startCell, start)));
                final Cell endCell =
                        switch (end) {
                            case Direction.LEFT -> Cell.at(i, 0);
                            case Direction.RIGHT -> Cell.at(i, h - 1);
                            case Direction.UP -> Cell.at(0, i);
                            case Direction.DOWN -> Cell.at(h - 1, i);
                            default ->
                                    throw new IllegalArgumentException("Unexpected value: " + end);
                        };
                ends.add(new Node(endCell, end));
            }
            final Set<Node> seen = new HashSet<>();
            while (!q.isEmpty()) {
                final State state = q.poll();
                final Cell cell = state.node().cell;
                if (!rooms.get(room).recursive().isInBounds(cell)) {
                    continue;
                }
                if (seen.contains(state.node)) {
                    continue;
                }
                seen.add(state.node);
                if (ends.contains(state.node)) {
                    final long ans = state.cost;
                    this.cache.put(key, ans);
                    return ans;
                }
                final Direction direction = state.node().direction();
                for (final Direction d : Direction.CAPITAL) {
                    if (d == direction) {
                        continue;
                    }
                    final Character name = rooms.get(room).recursive().getValue(cell);
                    final Long cost = find(rooms, name.toString(), level - 1, direction, d);
                    if (cost != null) {
                        q.add(new State(state.cost + cost, new Node(cell, d)));
                    }
                }
                final Cell nxt = cell.at(direction);
                q.add(new State(state.cost + 1, new Node(nxt, direction.turn(Turn.AROUND))));
            }
        }
        this.cache.put(key, null);
        return null;
    }

    @Override
    public String solvePart2(final Map<String, Room> rooms) {
        return "🎄";
    }

    @Samples({
        @Sample(method = "part1", input = TEST, expected = "19472200"),
    })
    public static void main(final String[] args) throws Exception {
        create().run();
    }

    private static final String TEST =
            """
            Room "T":

            92tt9
            2929t
            TTt2T
            ttt29
            99t9t

            ##.##
            ##..#
            ..#..
            #...#
            ##.##


            Room "t":

            t9tt9
            9t2tt
            t9t9t
            tt22t
            9tt29

            ##.##
            ##..#
            ..#..
            #..##
            ##.##


            Room "9":

            92229
            ttt9t
            t2ttt
            t9t29
            9tt9t

            ##.##
            ###.#
            ..#..
            #.###
            ##.##


            Room "2":

            92299
            222t2
            222t2
            9t222
            29229

            ##.##
            #..##
            ..#..
            ##..#
            ##.##
            """;

    record Room(CharGrid recursive, Map<Direction, Cell> doors, Map<Pair<Direction>, Long> costs) {

        public static Room fromInput(final List<String> block1, final List<String> block2) {

            final CharGrid mundane = CharGrid.from(block2);
            final int h = mundane.getHeight();
            final int w = mundane.getWidth();
            final Map<Direction, Cell> doors =
                    Map.of(
                            Direction.LEFT, Cell.at(h / 2, 0),
                            Direction.UP, Cell.at(0, w / 2),
                            Direction.RIGHT, Cell.at(h / 2, w - 1),
                            Direction.DOWN, Cell.at(h - 1, w / 2));
            final Map<Pair<Direction>, Long> costs = new HashMap<>();
            final List<Direction> capital = new ArrayList<>(Direction.CAPITAL);
            for (final int[] c : IterTools.combinations(capital.size(), 2).iterable()) {
                final Direction start = capital.get(c[0]);
                final Direction end = capital.get(c[1]);
                final long cost;
                try {
                    cost =
                            BFS.execute(
                                    doors.get(start),
                                    node -> node.equals(doors.get(end)),
                                    node ->
                                            mundane.getCapitalNeighbours(node)
                                                    .filter(nxt -> mundane.getValue(nxt) == '.'));
                    costs.put(Pair.of(start, end), cost);
                    costs.put(Pair.of(end, start), cost);
                } catch (final IllegalStateException e) {
                    continue;
                }
            }
            return new Room(CharGrid.from(block1), doors, costs);
        }
    }
}
