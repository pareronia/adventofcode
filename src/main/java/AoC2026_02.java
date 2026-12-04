import com.github.pareronia.aoc.Counter;
import com.github.pareronia.aoc.Utils;
import com.github.pareronia.aoc.solution.Sample;
import com.github.pareronia.aoc.solution.Samples;
import com.github.pareronia.aoc.solution.SolutionBase;

import java.util.List;

@SuppressWarnings({"PMD.ClassNamingConventions", "PMD.NoPackage"})
public final class AoC2026_02 extends SolutionBase<String, Long, Long> {

    private static final String COLORS = "roygbvroygbv";

    private AoC2026_02(final boolean debug) {
        super(debug);
    }

    public static AoC2026_02 create() {
        return new AoC2026_02(false);
    }

    public static AoC2026_02 createDebug() {
        return new AoC2026_02(true);
    }

    @Override
    protected String parseInput(final List<String> inputs) {
        return inputs.getFirst();
    }

    private long dist(final char start, final char end) {
        final long ans;
        if (start == end) {
            ans = 6;
        } else {
            final int p1 = COLORS.indexOf(start);
            final int p2 = COLORS.indexOf(end, p1);
            ans = p2 - p1;
        }
        return ans;
    }

    @Override
    public Long solvePart1(final String program) {
        long ans = 0;
        char ch = 'r';
        for (final char tst : program.toCharArray()) {
            ans += this.dist(ch, tst);
            ch = tst;
        }
        return ans;
    }

    @Override
    public Long solvePart2(final String program) {
        final Counter<Character> ctr = new Counter<>(Utils.asCharacterStream(program));
        long ans = 0;
        char ch = 'r';
        for (final char tst : new char[] {'r', 'v', 'b', 'g', 'y', 'o'}) {
            final long cnt = ctr.get(tst);
            if (cnt > 0) {
                ans += this.dist(ch, tst) + (cnt - 1) * 6;
                ch = tst;
            }
        }
        return ans;
    }

    @SuppressWarnings("PMD.AvoidDuplicateLiterals")
    @Samples({
        @Sample(method = "part1", input = TEST1, expected = "16"),
        @Sample(method = "part1", input = TEST2, expected = "11"),
        @Sample(method = "part1", input = TEST3, expected = "30"),
        @Sample(method = "part1", input = TEST4, expected = "35"),
        @Sample(method = "part2", input = TEST5, expected = "32"),
        @Sample(method = "part2", input = TEST6, expected = "33"),
        @Sample(method = "part2", input = TEST7, expected = "55"),
        @Sample(method = "part2", input = TEST8, expected = "103"),
    })
    public static void main(final String[] args) throws Exception {
        create().run();
    }

    private static final String TEST1 = "obbvb";
    private static final String TEST2 = "roygbv";
    private static final String TEST3 = "vbgyor";
    private static final String TEST4 = "vvvvvv";
    private static final String TEST5 = "rybryb";
    private static final String TEST6 = "vrvbvg";
    private static final String TEST7 = "groovyyoyo";
    private static final String TEST8 = "roygbvroygbvroygbv";
}
