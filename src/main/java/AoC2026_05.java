import static java.util.stream.Collectors.toSet;

import com.github.pareronia.aoc.StringUtils;
import com.github.pareronia.aoc.graph.BFS;
import com.github.pareronia.aoc.solution.Sample;
import com.github.pareronia.aoc.solution.Samples;
import com.github.pareronia.aoc.solution.SolutionBase;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Stream;

@SuppressWarnings({"PMD.ClassNamingConventions", "PMD.NoPackage"})
public final class AoC2026_05 extends SolutionBase<Set<AoC2026_05.Button>, Long, Long> {

    private AoC2026_05(final boolean debug) {
        super(debug);
    }

    public static AoC2026_05 create() {
        return new AoC2026_05(false);
    }

    public static AoC2026_05 createDebug() {
        return new AoC2026_05(true);
    }

    @Override
    protected Set<Button> parseInput(final List<String> inputs) {
        final String tmp = StringUtils.strip(inputs.getFirst(), "[]");
        return Arrays.stream(tmp.split("\\] \\[")).map(Button::fromString).collect(toSet());
    }

    private long solve(final Set<Button> buttons, final Mode mode) {
        final Set<Integer> nums = new HashSet<>();
        final Function<State, Stream<State>> adjacent =
                state ->
                        buttons.stream()
                                .map(button -> new State(state.n + 1, button.push(state.num)))
                                .filter(
                                        nstate -> {
                                            if (mode.filter(nstate) && !nums.contains(nstate.num)) {
                                                nums.add(nstate.num);
                                                return true;
                                            } else {
                                                return false;
                                            }
                                        });
        BFS.floodFill(new State(0, 0), adjacent);
        return nums.stream().mapToLong(Long::valueOf).sum();
    }

    @Override
    public Long solvePart1(final Set<Button> buttons) {
        return this.solve(buttons, Mode.PART_1);
    }

    @Override
    public Long solvePart2(final Set<Button> buttons) {
        return this.solve(buttons, Mode.PART_2);
    }

    @Samples({
        @Sample(method = "part1", input = TEST, expected = "4268"),
        @Sample(method = "part2", input = TEST, expected = "35332647"),
    })
    public static void main(final String[] args) throws Exception {
        create().run();
    }

    private static final String TEST = "[9] [*9] [/2] [1->9] [oct] [bksp]";

    private record State(int n, int num) {}

    private enum Mode {
        PART_1,
        PART_2;

        public boolean filter(final State state) {
            return switch (this) {
                case PART_1 -> state.n <= 3;
                case PART_2 -> state.num < 10_000;
            };
        }
    }

    private enum ButtonType {
        BKSP,
        OCT,
        MUL,
        DIV,
        REPLACE,
        APPEND;
    }

    record Button(ButtonType op, List<Integer> operands) {

        @SuppressWarnings("PMD.AvoidLiteralsInIfCondition")
        public static Button fromString(final String string) {
            final Button button;
            if ("bksp".equals(string)) {
                button = new Button(ButtonType.BKSP, List.of());
            } else if ("oct".equals(string)) {
                button = new Button(ButtonType.OCT, List.of());
            } else {
                if (string.startsWith("*")) {
                    final int operand = Integer.parseInt(string.substring(1));
                    button = new Button(ButtonType.MUL, List.of(operand));
                } else if (string.startsWith("/")) {
                    final int operand = Integer.parseInt(string.substring(1));
                    button = new Button(ButtonType.DIV, List.of(operand));
                } else if (string.contains("->")) {
                    final int operand1 = Integer.parseInt(string.substring(0, 1));
                    final int operand2 = Integer.parseInt(string.substring(3));
                    button = new Button(ButtonType.REPLACE, List.of(operand1, operand2));
                } else {
                    button = new Button(ButtonType.APPEND, List.of(Integer.parseInt(string)));
                }
            }
            return button;
        }

        public int push(final int num) {
            return switch (this.op) {
                case ButtonType.BKSP -> num / 10;
                case ButtonType.OCT -> Integer.parseInt(Integer.toOctalString(num));
                case ButtonType.MUL -> num * this.operands.get(0);
                case ButtonType.DIV -> num / this.operands.get(0);
                case ButtonType.REPLACE ->
                        Integer.parseInt(
                                String.valueOf(num)
                                        .replaceAll(
                                                String.valueOf(this.operands.get(0)),
                                                String.valueOf(this.operands.get(1))));
                case ButtonType.APPEND -> num * 10 + this.operands.get(0);
            };
        }
    }
}
