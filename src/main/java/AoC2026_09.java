import com.github.pareronia.aoc.CharGrid;
import com.github.pareronia.aoc.Grid.Cell;
import com.github.pareronia.aoc.solution.Sample;
import com.github.pareronia.aoc.solution.Samples;
import com.github.pareronia.aoc.solution.SolutionBase;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@SuppressWarnings({"PMD.ClassNamingConventions", "PMD.NoPackage"})
public final class AoC2026_09 extends SolutionBase<CharGrid, Long, Long> {

    private static final char OBSTRUCTION = '#';
    private static final char VERTICAL = '|';
    private static final char HORIZONTAL = '-';
    private static final char DAMAGED = '.';
    private static final char TOP_LEFT = 'F';
    private static final char TOP_RIGHT = '7';
    private static final char BOTTOM_LEFT = 'L';
    private static final char BOTTOM_RIGHT = 'J';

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
    protected CharGrid parseInput(final List<String> inputs) {
        return CharGrid.from(inputs);
    }

    @Override
    public Long solvePart1(final CharGrid grid) {
        int max = 1;
        while (max <= 100) {
            log("== Round %d ==".formatted(max));
            final int cnt = this.fix(grid);
            if (cnt == 0) {
                break;
            }
            max++;
        }
        log("DAMAGED: %d".formatted(grid.countAllEqualTo(DAMAGED)));
        return getCost(grid);
    }

    @Override
    public Long solvePart2(final CharGrid grid) {
        return 0L;
    }

    private int fix(final CharGrid grid) {
        final Set<Cell> changed = new HashSet<>();
        for (final Cell cell : grid.getAllEqualTo(DAMAGED).toList()) {
            final Possible up = getUp(grid, cell);
            final Possible down = getDown(grid, cell);
            final Possible left = getLeft(grid, cell);
            final Possible right = getRight(grid, cell);
            if (up == Possible.YES && down == Possible.YES
                    || left == Possible.NO && right == Possible.NO) {
                grid.setValue(cell, VERTICAL);
            }
            if (left == Possible.YES && right == Possible.YES
                    || up == Possible.NO && down == Possible.NO) {
                grid.setValue(cell, HORIZONTAL);
            }
            if (right == Possible.YES && down == Possible.YES
                    || up == Possible.NO && left == Possible.NO) {
                grid.setValue(cell, TOP_LEFT);
            }
            if (left == Possible.YES && down == Possible.YES
                    || up == Possible.NO && right == Possible.NO) {
                grid.setValue(cell, TOP_RIGHT);
            }
            if (right == Possible.YES && up == Possible.YES
                    || down == Possible.NO && left == Possible.NO) {
                grid.setValue(cell, BOTTOM_LEFT);
            }
            if (left == Possible.YES && up == Possible.YES
                    || down == Possible.NO && right == Possible.NO) {
                grid.setValue(cell, BOTTOM_RIGHT);
            }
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

    private Possible getUp(final CharGrid grid, final Cell cell) {
        final Optional<Cell> n = grid.getCellsN(cell).findFirst();
        if (n.isEmpty()) {
            return Possible.NO;
        }
        final char value = grid.getValue(n.get());
        if (Set.of(OBSTRUCTION, HORIZONTAL, BOTTOM_RIGHT, BOTTOM_LEFT).contains(value)) {
            return Possible.NO;
        }
        if (Set.of(VERTICAL, TOP_RIGHT, TOP_LEFT).contains(value)) {
            return Possible.YES;
        }
        return Possible.NA;
    }

    private Possible getDown(final CharGrid grid, final Cell cell) {
        final Optional<Cell> s = grid.getCellsS(cell).findFirst();
        if (s.isEmpty()) {
            return Possible.NO;
        }
        final char value = grid.getValue(s.get());
        if (Set.of(OBSTRUCTION, HORIZONTAL, TOP_RIGHT, TOP_LEFT).contains(value)) {
            return Possible.NO;
        }
        if (Set.of(VERTICAL, BOTTOM_RIGHT, BOTTOM_LEFT).contains(value)) {
            return Possible.YES;
        }
        return Possible.NA;
    }

    private Possible getLeft(final CharGrid grid, final Cell cell) {
        final Optional<Cell> w = grid.getCellsW(cell).findFirst();
        if (w.isEmpty()) {
            return Possible.NO;
        }
        final char value = grid.getValue(w.get());
        if (Set.of(OBSTRUCTION, VERTICAL, TOP_RIGHT, BOTTOM_RIGHT).contains(value)) {
            return Possible.NO;
        }
        if (Set.of(HORIZONTAL, TOP_LEFT, BOTTOM_LEFT).contains(value)) {
            return Possible.YES;
        }
        return Possible.NA;
    }

    private Possible getRight(final CharGrid grid, final Cell cell) {
        final Optional<Cell> e = grid.getCellsE(cell).findFirst();
        if (e.isEmpty()) {
            return Possible.NO;
        }
        final char value = grid.getValue(e.get());
        if (Set.of(OBSTRUCTION, VERTICAL, TOP_LEFT, BOTTOM_LEFT).contains(value)) {
            return Possible.NO;
        }
        if (Set.of(HORIZONTAL, TOP_RIGHT, BOTTOM_RIGHT).contains(value)) {
            return Possible.YES;
        }
        return Possible.NA;
    }

    private long getCost(final CharGrid grid) {
        return grid.getCells()
                .filter(c -> COST.containsKey(grid.getValue(c)))
                .mapToLong(c -> COST.get(grid.getValue(c)) * (1 + c.getRow() + 1_000 * c.getCol()))
                .sum();
    }

    @Samples({
        @Sample(method = "part1", input = TEST1, expected = "290521"),
        @Sample(method = "part1", input = TEST2, expected = "1853455"),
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
