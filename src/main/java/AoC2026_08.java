import static com.github.pareronia.aoc.Utils.toAString;

import com.github.pareronia.aoc.StringOps;
import com.github.pareronia.aoc.solution.Sample;
import com.github.pareronia.aoc.solution.Samples;
import com.github.pareronia.aoc.solution.SolutionBase;

import java.util.List;
import java.util.stream.LongStream;

@SuppressWarnings({"PMD.ClassNamingConventions", "PMD.NoPackage"})
public final class AoC2026_08
        extends SolutionBase<AoC2026_08.PasswordGeneratorInput, String, String> {

    private AoC2026_08(final boolean debug) {
        super(debug);
    }

    public static AoC2026_08 create() {
        return new AoC2026_08(false);
    }

    public static AoC2026_08 createDebug() {
        return new AoC2026_08(true);
    }

    @Override
    protected PasswordGeneratorInput parseInput(final List<String> inputs) {
        return PasswordGeneratorInput.fromInput(inputs);
    }

    private char find(final char[] seed, final long i) {
        final char ans;
        if (i < seed.length) {
            ans = seed[(int) i];
        } else {
            long ii = i + 1;
            ii -= seed.length;
            final long step = (long) Math.ceil((Math.sqrt(8 * ii + 1) - 1) / 2);
            final long t = step * (step + 1) / 2;
            final long nxt = step + t - ii;
            ans = this.find(seed, nxt - 1);
        }
        return ans;
    }

    private String solve(final PasswordGeneratorInput input) {
        return LongStream.range(input.start, input.start + input.length)
                .mapToObj(i -> this.find(input.seed, i - 1))
                .collect(toAString());
    }

    @Override
    public String solvePart1(final PasswordGeneratorInput input) {
        return this.solve(input);
    }

    @Override
    public String solvePart2(final PasswordGeneratorInput input) {
        return this.solve(input.increaseStart(100_000_000_000_000L));
    }

    @Samples({
        @Sample(method = "part1", input = TEST, expected = "dceacbed"),
        @Sample(method = "part2", input = TEST, expected = "edebcaac"),
    })
    public static void main(final String[] args) throws Exception {
        create().run();
    }

    private static final String TEST =
            """
            Seed: abcde
            Password start: 60
            Password length: 8
            """;

    record PasswordGeneratorInput(char[] seed, long start, int length) {

        public static PasswordGeneratorInput fromInput(final List<String> inputs) {
            final String[] vals =
                    inputs.stream()
                            .map(s -> StringOps.splitOnce(s, ":\\s").right())
                            .toArray(String[]::new);
            return new PasswordGeneratorInput(
                    vals[0].toCharArray(), Long.parseLong(vals[1]), Integer.parseInt(vals[2]));
        }

        public PasswordGeneratorInput increaseStart(final long increment) {
            return new PasswordGeneratorInput(this.seed, this.start + increment, this.length);
        }
    }
}
