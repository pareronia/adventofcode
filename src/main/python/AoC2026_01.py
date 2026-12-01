#! /usr/bin/env python3
#
# Advent of Code 2026 Day 1
#

import sys
from collections import Counter
from math import prod

from aoc.common import InputData
from aoc.common import SolutionBase
from aoc.common import aoc_samples

Input = list[int]
Output1 = int
Output2 = int


TEST = """\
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
"""


class Solution(SolutionBase[Input, Output1, Output2]):
    def parse_input(self, input_data: InputData) -> Input:
        return list(map(int, input_data))

    def part_1(self, inputs: Input) -> Output1:
        return prod(i[0] for i in Counter(inputs).most_common()[:3])

    def part_2(self, inputs: Input) -> Output2:
        return prod(i[0] for i in Counter(inputs).most_common()[-3:])

    @aoc_samples(
        (
            ("part_1", TEST, 186276),
            ("part_2", TEST, 193050),
        )
    )
    def samples(self) -> None:
        pass


solution = Solution(2026, 1)


def main() -> None:
    solution.run(sys.argv)


if __name__ == "__main__":
    main()
