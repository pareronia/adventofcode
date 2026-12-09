import static com.github.pareronia.aoc.geometry.Direction.DOWN;
import static com.github.pareronia.aoc.geometry.Direction.LEFT;
import static com.github.pareronia.aoc.geometry.Direction.RIGHT;
import static com.github.pareronia.aoc.geometry.Direction.UP;

import com.github.pareronia.aoc.CharGrid;
import com.github.pareronia.aoc.Grid.Cell;
import com.github.pareronia.aoc.geometry.Direction;
import com.github.pareronia.aoc.geometry.Turn;
import com.github.pareronia.aoc.solution.Sample;
import com.github.pareronia.aoc.solution.Samples;
import com.github.pareronia.aoc.solution.SolutionBase;

import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;

@SuppressWarnings({"PMD.ClassNamingConventions", "PMD.NoPackage"})
public final class AoC2026_09 extends SolutionBase<List<String>, Long, Long> {

    private static final char VERTICAL = '|';
    private static final char HORIZONTAL = '-';
    private static final char DAMAGED = '.';
    private static final char TOP_LEFT = 'F';
    private static final char TOP_RIGHT = '7';
    private static final char BOTTOM_LEFT = 'L';
    private static final char BOTTOM_RIGHT = 'J';
    private static final Set<Character> OK_RIGHT = Set.of(HORIZONTAL, TOP_RIGHT, BOTTOM_RIGHT);
    private static final Set<Character> OK_LEFT = Set.of(HORIZONTAL, TOP_LEFT, BOTTOM_LEFT);
    private static final Set<Character> OK_DOWN = Set.of(VERTICAL, BOTTOM_RIGHT, BOTTOM_LEFT);
    private static final Set<Character> OK_UP = Set.of(VERTICAL, TOP_RIGHT, TOP_LEFT);
    private static final Map<Direction, Set<Character>> OK =
            Map.of(RIGHT, OK_RIGHT, LEFT, OK_LEFT, UP, OK_UP, DOWN, OK_DOWN);
    private static final Map<Character, Long> COST =
            Map.of(
                    VERTICAL,
                    2L,
                    HORIZONTAL,
                    3L,
                    TOP_LEFT,
                    5L,
                    TOP_RIGHT,
                    7L,
                    BOTTOM_LEFT,
                    11L,
                    BOTTOM_RIGHT,
                    13L);

    private AoC2026_09(final boolean debug) {
        super(debug);
    }

    public static AoC2026_09 create() {
        return new AoC2026_09(false);
    }

    public static AoC2026_09 createDebug() {
        return new AoC2026_09(true);
    }

    @Override
    protected List<String> parseInput(final List<String> inputs) {
        return inputs;
    }

    @Override
    public Long solvePart1(final List<String> inputs) {
        return this.solve(inputs, FixType.PART_1);
    }

    @Override
    public Long solvePart2(final List<String> inputs) {
        return this.solve(inputs, FixType.PART_2);
    }

    private long solve(final List<String> inputs, final FixType fixType) {
        final CharGrid grid = CharGrid.from(inputs);
        log(grid.toString());
        final int traces = (int) grid.countAllEqualTo(DAMAGED);
        for (int round = 0; ; round++) {
            log("== Round %d ==".formatted(round));
            if (this.fix(grid, fixType, traces) == 0) {
                break;
            }
        }
        return grid.getCells()
                .filter(c -> COST.containsKey(grid.getValue(c)))
                .mapToLong(c -> COST.get(grid.getValue(c)) * (1 + c.getRow() + 1_000 * c.getCol()))
                .sum();
    }

    private enum FixType {
        PART_1,
        PART_2;
    }

    static final class Possibles {
        final Map<Direction, Possible> map = new EnumMap<>(Direction.class);

        void put(final Direction dir, final Possible possible) {
            this.map.put(dir, possible);
        }

        boolean possible(final Direction dir) {
            return this.map.get(dir) == Possible.YES;
        }

        boolean notPossible(final Direction dir) {
            return this.map.get(dir) == Possible.NO;
        }
    }

    private int fix(final CharGrid grid, final FixType fixType, final int sz) {
        final Map<Character, Direction[]> map =
                Map.of(
                        VERTICAL, new Direction[] {UP, DOWN, LEFT, RIGHT},
                        HORIZONTAL, new Direction[] {LEFT, RIGHT, UP, DOWN},
                        TOP_LEFT, new Direction[] {RIGHT, DOWN, UP, LEFT},
                        TOP_RIGHT, new Direction[] {LEFT, DOWN, UP, RIGHT},
                        BOTTOM_LEFT, new Direction[] {RIGHT, UP, DOWN, LEFT},
                        BOTTOM_RIGHT, new Direction[] {LEFT, UP, DOWN, RIGHT});
        final Set<Cell> changed = new HashSet<>();
        final Possibles p = new Possibles();
        final Predicate<Character> filter =
                k ->
                        p.possible(map.get(k)[0]) && p.possible(map.get(k)[1])
                                || p.notPossible(map.get(k)[2]) && p.notPossible(map.get(k)[3]);
        for (final Cell cell : grid.getAllEqualTo(DAMAGED).toList()) {
            Direction.CAPITAL.forEach(dir -> p.put(dir, getPossible(grid, cell, dir)));
            if (fixType == FixType.PART_2) {
                final Predicate<Direction> filter2 =
                        dir ->
                                Direction.CAPITAL.stream()
                                        .filter(d -> d != dir)
                                        .map(d -> p.possible(d) && findLoop(grid, cell, d, dir, sz))
                                        .reduce(Boolean::logicalOr)
                                        .get();
                Direction.CAPITAL.stream().filter(filter2).forEach(dir -> p.put(dir, Possible.NO));
            }
            map.keySet().stream().filter(filter).forEach(k -> grid.setValue(cell, k));
            if (grid.getValue(cell) != DAMAGED) {
                changed.add(cell);
            }
        }
        log("%d: %s".formatted(changed.size(), changed));
        log(grid.toString());
        log("");
        return changed.size();
    }

    private enum Possible {
        YES,
        NO,
        NA;
    }

    private Possible getPossible(final CharGrid grid, final Cell cell, final Direction dir) {
        final Set<Character> ok = OK.get(dir);
        final Function<Character, Possible> mapper =
                v -> v == DAMAGED ? Possible.NA : ok.contains(v) ? Possible.YES : Possible.NO;
        return grid.getCells(cell, dir)
                .findFirst()
                .map(grid::getValue)
                .map(mapper)
                .orElseGet(() -> Possible.NO);
    }

    private boolean findLoop(
            final CharGrid grid,
            final Cell cell,
            final Direction start,
            final Direction end,
            final int expectedsz) {
        Cell curr = cell.at(start);
        Direction dir = start;
        int sz = 2;
        while (true) {
            final Character value = grid.getValue(curr);
            if (curr.equals(cell.at(end)) || value == DAMAGED) {
                break;
            }
            sz++;
            for (final Direction d : Direction.CAPITAL) {
                if (OK.get(d).contains(value) && d != dir) {
                    dir = d.turn(Turn.AROUND);
                    curr = curr.at(dir);
                    break;
                }
            }
        }
        return curr.equals(cell.at(end)) && sz < expectedsz;
    }

    @Samples({
        @Sample(method = "part1", input = TEST1, expected = "290521"),
        @Sample(method = "part1", input = TEST2, expected = "1853455"),
        @Sample(method = "part2", input = TEST1, expected = "662985"),
        @Sample(method = "part2", input = TEST2, expected = "2663193"),
    })
    public static void main(final String[] args) throws Exception {
        create().run();
    }

    private static final String TEST1 =
            """
            ...#..
            ......
            F...F.
            L..7..
            ......
            ...#..
            """;
    private static final String TEST2 =
            """
            ..........
            .|.F..|...
            ..|....-..
            ...L.F-..J
            L...#...-.
            .....-...|
            ..7#L..|..
            |.........
            ..||..-.-.
            ..........
            """;
}
