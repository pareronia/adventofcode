#! /usr/bin/env python3
#
# Advent of Code 2026 Day 11
#

import sys

from aoc.common import InputData
from aoc.common import SolutionBase
from aoc.common import aoc_samples
from aoc.range import RangeInclusive

Input = list[str]
Output1 = int
Output2 = int


TEST = """\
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
"""


class Solution(SolutionBase[Input, Output1, Output2]):
    def parse_input(self, input_data: InputData) -> Input:
        return list(input_data)

    def part_1(self, inputs: Input) -> Output1:
        ans = 2026
        for inp in inputs:
            line = inp[len("acc = ") :]
            if " < " in line:
                arg = int(line.split()[-1])
                if not ans < arg:
                    continue
            if " > " in line:
                arg = int(line.split()[-1])
                if not ans > arg:
                    continue
            if line.startswith("acc"):
                arg = int(line.split()[2])
                if " + " in line:
                    ans += arg
                else:
                    ans -= arg
            else:
                arg = int(line.split()[0])
                ans = arg + ans if "+" in line else arg - ans
        return ans

    def run_line(
        self, inputs: Input, idx: int, rng: RangeInclusive
    ) -> set[RangeInclusive]:
        skip = RangeInclusive.between(rng.minimum, rng.maximum)
        res = set[RangeInclusive]()
        line = inputs[::-1][idx]
        line = line[len("acc = ") :]
        if line.startswith("acc"):
            arg = int(line.split()[2])
            if " + " in line:
                rng = RangeInclusive.between(
                    rng.minimum - arg, rng.maximum - arg
                )
            else:
                rng = RangeInclusive.between(
                    rng.minimum + arg, rng.maximum + arg
                )
        else:
            assert " - " in line
            arg = int(line.split()[0])
            rng = RangeInclusive.between(arg - rng.maximum, arg - rng.minimum)
        if " > " in line:
            arg = int(line.split()[-1])
            new_min = max(rng.minimum, arg + 1)
            if rng.maximum > arg:
                res.add(RangeInclusive.between(new_min, rng.maximum))
            new_max = min(skip.maximum, arg)
            if skip.minimum <= arg:
                res.add(RangeInclusive.between(skip.minimum, new_max))
        elif " < " in line:
            arg = int(line.split()[-1])
            new_max = min(rng.maximum, arg - 1)
            if rng.minimum < arg:
                res.add(RangeInclusive.between(rng.minimum, new_max))
            new_min = max(skip.minimum, arg)
            if skip.maximum >= arg:
                res.add(RangeInclusive.between(new_min, skip.maximum))
        else:
            res.add(rng)
        return res

    def part_2(self, inputs: Input) -> Output2:
        rngs = [RangeInclusive.between(2026, 2026)]
        for i in range(len(inputs)):
            new_rngs = set[RangeInclusive]()
            for rng in rngs:
                new_rngs |= self.run_line(inputs, i, rng)
            rngs = list(RangeInclusive.merge(new_rngs, join=True))
        return sum(rng.len for rng in rngs)

    @aoc_samples(
        (
            ("part_1", TEST, 3545),
            ("part_2", TEST, 40),
        )
    )
    def samples(self) -> None:
        pass


solution = Solution(2026, 11)


def main() -> None:
    solution.run(sys.argv)


if __name__ == "__main__":
    main()
