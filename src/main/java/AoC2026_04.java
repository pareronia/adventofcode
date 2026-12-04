import static com.github.pareronia.aoc.IntegerSequence.Range.range;

import com.github.pareronia.aoc.StringUtils;
import com.github.pareronia.aoc.solution.Sample;
import com.github.pareronia.aoc.solution.Samples;
import com.github.pareronia.aoc.solution.SolutionBase;

import java.util.List;

@SuppressWarnings({"PMD.ClassNamingConventions", "PMD.NoPackage"})
public final class AoC2026_04 extends SolutionBase<List<String>, Long, Long> {

    private AoC2026_04(final boolean debug) {
        super(debug);
    }

    public static AoC2026_04 create() {
        return new AoC2026_04(false);
    }

    public static AoC2026_04 createDebug() {
        return new AoC2026_04(true);
    }

    @Override
    protected List<String> parseInput(final List<String> inputs) {
        return inputs;
    }

    @SuppressWarnings("PMD.AvoidLiteralsInIfCondition")
    private long solveLine(final String line) {
        long ans = 0;
        for (int sz = 1; sz <= line.length(); sz++) {
            boolean ok = true;
            for (int i = 0; i < sz; i++) {
                if (range(i, line.length(), sz).stream()
                                .map(line::charAt)
                                .filter(ch -> ch != '?')
                                .distinct()
                                .count()
                        > 1) {
                    ok = false;
                    break;
                }
            }
            if (ok) {
                ans += sz;
                break;
            }
        }
        return ans;
    }

    @Override
    public Long solvePart1(final List<String> lines) {
        return lines.stream().mapToLong(this::solveLine).sum();
    }

    @Override
    public Long solvePart2(final List<String> lines) {
        return this.solveLine(StringUtils.join(lines, ""));
    }

    @Samples({
        @Sample(method = "part1", input = TEST1, expected = "16"),
        @Sample(method = "part2", input = TEST2, expected = "16"),
    })
    public static void main(final String[] args) throws Exception {
        create().run();
    }

    private static final String TEST1 =
            """
            rgbrgbrgbr
            ?rv
            o??v???y
            ??bg?v??
            ??b?????
            ???
            """;
    private static final String TEST2 =
            """
            rro??
            ?g
            ?g???
            ??r?????
            ??g?
            ??
            yy?v?o
            ???v
            b?g??
            ?y??v?or
            ????r?o
            ??
            ?????
            ?r??v?r
            """;
}
