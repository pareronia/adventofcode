import com.github.pareronia.aoc.LongRangeInclusive;
import com.github.pareronia.aoc.solution.Sample;
import com.github.pareronia.aoc.solution.Samples;
import com.github.pareronia.aoc.solution.SolutionBase;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@SuppressWarnings({"PMD.ClassNamingConventions", "PMD.NoPackage"})
public final class AoC2026_11 extends SolutionBase<List<AoC2026_11.Instruction>, Long, Long> {

    private AoC2026_11(final boolean debug) {
        super(debug);
    }

    public static AoC2026_11 create() {
        return new AoC2026_11(false);
    }

    public static AoC2026_11 createDebug() {
        return new AoC2026_11(true);
    }

    @Override
    protected List<Instruction> parseInput(final List<String> inputs) {
        return inputs.stream().map(Instruction::fromInput).toList();
    }

    @Override
    public Long solvePart1(final List<Instruction> instructions) {
        return instructions.stream().reduce(2026L, (a, ins) -> ins.runForward(a), (a, b) -> a);
    }

    @Override
    public Long solvePart2(final List<Instruction> instructions) {
        final List<LongRangeInclusive> ans =
                instructions.reversed().stream()
                        .reduce(
                                List.of(rng(2026L, 2026L)),
                                (rngs, ins) ->
                                        joinRanges(
                                                rngs.stream()
                                                        .flatMap(r -> ins.runBackward(r).stream())
                                                        .toList()),
                                (a, b) -> a);
        return ans.stream().mapToLong(LongRangeInclusive::size).sum();
    }

    @Samples({
        @Sample(method = "part1", input = TEST, expected = "3545"),
        @Sample(method = "part2", input = TEST, expected = "40"),
    })
    public static void main(final String[] args) throws Exception {
        create().run();
    }

    private static final String TEST =
            """
            acc = acc + 48 if acc < 460
            acc = 1538 - acc
            acc = 2109 - acc if acc > 1055
            acc = acc + 513
            acc = acc + -8 if acc > 1554
            acc = 3937 - acc
            acc = 4773 - acc if acc > 2385
            acc = acc + 1 if acc > 2380
            acc = 4765 - acc if acc < 2382
            acc = acc + -1 if acc < 2384
            acc = 4769 - acc if acc < 2385
            acc = acc + -359
            """;

    private static LongRangeInclusive rng(final Long minimum, final Long maximum) {
        return LongRangeInclusive.between(minimum, maximum);
    }

    private static List<LongRangeInclusive> joinRanges(
            final Collection<LongRangeInclusive> ranges) {
        final Deque<LongRangeInclusive> merged = new ArrayDeque<>();
        for (final LongRangeInclusive range : LongRangeInclusive.mergeLongRanges(ranges)) {
            if (merged.isEmpty()) {
                merged.addLast(range);
                continue;
            }
            final LongRangeInclusive last = merged.peekLast();
            if (last.getMaximum() + 1L == range.getMinimum()) {
                merged.removeLast();
                merged.add(rng(last.getMinimum(), range.getMaximum()));
            } else {
                merged.addLast(range);
            }
        }
        return new ArrayList<>(merged);
    }

    enum InstructionType {
        ADD,
        ADD_LT,
        ADD_GT,
        SUB,
        SUB_LT,
        SUB_GT;

        private static final Set<InstructionType> ADDS = EnumSet.of(ADD, ADD_LT, ADD_GT);
        private static final Set<InstructionType> GTS = EnumSet.of(SUB_GT, ADD_GT);
        private static final Set<InstructionType> LTS = EnumSet.of(SUB_LT, ADD_LT);

        public boolean isAdd() {
            return ADDS.contains(this);
        }

        public boolean isGT() {
            return GTS.contains(this);
        }

        public boolean isLT() {
            return LTS.contains(this);
        }
    }

    record Instruction(InstructionType type, long[] args) {

        @SuppressWarnings("PMD.AvoidLiteralsInIfCondition")
        public static Instruction fromInput(final String line) {
            final Instruction instruction;
            final String[] sp = line.substring("acc = ".length()).split("\\s");
            if ("acc".equals(sp[0])) {
                final long arg1 = Long.parseLong(sp[2]);
                if (sp.length == 7) {
                    final InstructionType type =
                            ">".equals(sp[5]) ? InstructionType.ADD_GT : InstructionType.ADD_LT;
                    final long arg2 = Long.parseLong(sp[6]);
                    instruction = new Instruction(type, new long[] {arg1, arg2});
                } else {
                    instruction = new Instruction(InstructionType.ADD, new long[] {arg1});
                }
            } else {
                final long arg1 = Long.parseLong(sp[0]);
                if (sp.length == 7) {
                    final InstructionType type =
                            ">".equals(sp[5]) ? InstructionType.SUB_GT : InstructionType.SUB_LT;
                    final long arg2 = Long.parseLong(sp[6]);
                    instruction = new Instruction(type, new long[] {arg1, arg2});
                } else {
                    instruction = new Instruction(InstructionType.SUB, new long[] {arg1});
                }
            }
            return instruction;
        }

        public long runForward(final long num) {
            final long test = num;
            return switch (this) {
                case Instruction(final var type, final var args)
                        when type.isLT() && test >= args[1] ->
                        num;
                case Instruction(final var type, final var args)
                        when type.isGT() && test <= args[1] ->
                        num;
                case Instruction(final var type, final var args) when type.isAdd() -> num + args[0];
                case Instruction(final var type, final var args) -> args[0] - num;
            };
        }

        public Set<LongRangeInclusive> runBackward(final LongRangeInclusive rngIn) {
            final LongRangeInclusive skip = rng(rngIn.getMinimum(), rngIn.getMaximum());
            final Set<LongRangeInclusive> ans = new HashSet<>();
            final LongRangeInclusive rng;
            switch (this) {
                case Instruction(final var type, final var args) when type.isAdd() ->
                        rng = rng(rngIn.getMinimum() - args[0], rngIn.getMaximum() - args[0]);
                case Instruction(final var type, final var args) ->
                        rng = rng(args[0] - rngIn.getMaximum(), args[0] - rngIn.getMinimum());
            }
            switch (this) {
                case Instruction(final var type, final var args) when type.isGT() -> {
                    final long newMin = Math.max(rng.getMinimum(), args[1] + 1);
                    if (rng.getMaximum() > args[1]) {
                        ans.add(rng(newMin, rng.getMaximum()));
                    }
                    final long newMax = Math.min(skip.getMaximum(), args[1]);
                    if (skip.getMinimum() <= args[1]) {
                        ans.add(rng(skip.getMinimum(), newMax));
                    }
                }
                case Instruction(final var type, final var args) when type.isLT() -> {
                    final long newMax = Math.min(rng.getMaximum(), args[1] - 1);
                    if (rng.getMinimum() < args[1]) {
                        ans.add(rng(rng.getMinimum(), newMax));
                    }
                    final long newMin = Math.max(skip.getMinimum(), args[1]);
                    if (skip.getMaximum() >= args[1]) {
                        ans.add(rng(newMin, skip.getMaximum()));
                    }
                }
                case Instruction(final var type, final var args) -> ans.add(rng);
            }
            return ans;
        }
    }
}
