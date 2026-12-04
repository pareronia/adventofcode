import com.github.pareronia.aoc.Counter;
import com.github.pareronia.aoc.solution.Sample;
import com.github.pareronia.aoc.solution.Samples;
import com.github.pareronia.aoc.solution.SolutionBase;

import java.util.List;

@SuppressWarnings({"PMD.ClassNamingConventions", "PMD.NoPackage"})
public final class AoC2026_01 extends SolutionBase<List<Long>, Long, Long> {

    private AoC2026_01(final boolean debug) {
        super(debug);
    }

    public static AoC2026_01 create() {
        return new AoC2026_01(false);
    }

    public static AoC2026_01 createDebug() {
        return new AoC2026_01(true);
    }

    @Override
    protected List<Long> parseInput(final List<String> inputs) {
        return inputs.stream().map(Long::parseLong).toList();
    }

    @Override
    public Long solvePart1(final List<Long> ids) {
        return new Counter<>(ids)
                .mostCommon().subList(0, 3).stream()
                        .map(Counter.Entry::value)
                        .reduce(1L, (a, b) -> a * b);
    }

    @Override
    public Long solvePart2(final List<Long> ids) {
        final Counter<Long> ctr = new Counter<>(ids);
        return ctr.mostCommon().subList(ctr.values().size() - 3, ctr.values().size()).stream()
                .map(Counter.Entry::value)
                .reduce(1L, (a, b) -> a * b);
    }

    @Samples({
        @Sample(method = "part1", input = TEST, expected = "186276"),
        @Sample(method = "part2", input = TEST, expected = "193050"),
    })
    public static void main(final String[] args) throws Exception {
        create().run();
    }

    private static final String TEST =
            """
            57
            57
            55
            57
            76
            78
            57
            45
            43
            78
            43
            76
            43
            78
            57
            45
            57
            76
            43
            43
            76
            """;
}
