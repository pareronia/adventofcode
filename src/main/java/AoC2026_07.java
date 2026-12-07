import com.github.pareronia.aoc.StringOps;
import com.github.pareronia.aoc.StringOps.StringSplit;
import com.github.pareronia.aoc.solution.Sample;
import com.github.pareronia.aoc.solution.Samples;
import com.github.pareronia.aoc.solution.SolutionBase;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@SuppressWarnings({"PMD.ClassNamingConventions", "PMD.NoPackage"})
public final class AoC2026_07 extends SolutionBase<List<Map<String, Double>>, String, String> {

    private static final String RHS = "rhs";
    private static final int MOD = 1_000_000;
    private static final double PRECISION = 1e-9d;

    private AoC2026_07(final boolean debug) {
        super(debug);
    }

    public static AoC2026_07 create() {
        return new AoC2026_07(false);
    }

    public static AoC2026_07 createDebug() {
        return new AoC2026_07(true);
    }

    @Override
    @SuppressWarnings("PMD.AvoidLiteralsInIfCondition")
    protected List<Map<String, Double>> parseInput(final List<String> inputs) {
        final List<Map<String, Double>> eqs = new ArrayList<>();
        for (final String line : inputs) {
            final String[] sp = line.split("\\s");
            if ("between".equals(sp[2])) {
                eqs.add(new HashMap<>(Map.of(RHS, 0d, sp[0], 2d, sp[3], -1d, sp[5], -1d)));
            } else if ("from".equals(sp[3])) {
                final StringSplit sp1 = StringOps.splitOnce(sp[2], ",");
                final double num = Long.parseLong(sp1.left()) * MOD + Long.parseLong(sp1.right());
                eqs.add(new HashMap<>(Map.of(RHS, num, sp[0], 1d, sp[4], -1d)));
            } else if ("at".equals(sp[2])) {
                final StringSplit sp1 = StringOps.splitOnce(sp[3], ",");
                final double num = Long.parseLong(sp1.left()) * MOD + Long.parseLong(sp1.right());
                eqs.add(new HashMap<>(Map.of(RHS, num, sp[0], 1d)));
            }
        }
        return eqs;
    }

    private String solve(final List<Map<String, Double>> eqs, final String target) {
        final Map<String, Map<String, Double>> rows = new HashMap<>();
        for (final Map<String, Double> row : eqs) {
            final String col =
                    row.keySet().stream()
                            .filter(k -> !RHS.equals(k) && Math.abs(row.get(k)) > PRECISION)
                            .findFirst()
                            .orElseThrow();
            final double c = row.get(col);
            row.keySet().forEach(k -> row.put(k, row.get(k) / c));
            for (final Map<String, Double> eq : eqs) {
                final double f = eq.getOrDefault(col, 0d);
                if (eq.equals(row) || Math.abs(f) <= PRECISION) {
                    continue;
                }
                row.keySet().forEach(k -> eq.put(k, eq.getOrDefault(k, 0d) - f * row.get(k)));
            }
            rows.put(col, row);
        }
        final double ans = rows.get(target).get(RHS);
        return "%.0f,%.0f".formatted(ans / MOD, ans % MOD);
    }

    @Override
    public String solvePart1(final List<Map<String, Double>> eqs) {
        return this.solve(eqs, "SHOVEL");
    }

    @Override
    public String solvePart2(final List<Map<String, Double>> eqs) {
        return this.solve(eqs, "X");
    }

    @Samples({
        @Sample(method = "part1", input = TEST, expected = "10185,13797"),
    })
    public static void main(final String[] args) throws Exception {
        create().run();
    }

    private static final String TEST =
            """
            A is at 10606,13707
            B is +17,-161 from A
            C is -91,+60 from D
            E is at 10379,13888
            G is +0,-0 from H
            SHOVEL is between F and C
            F is at 9960,13817
            D is between E and B
            """;
}
