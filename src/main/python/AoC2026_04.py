#! /usr/bin/env python3
#
# Advent of Code 2026 Day 4
#

import sys

from aoc.common import InputData
from aoc.common import SolutionBase
from aoc.common import aoc_samples

Input = InputData
Output1 = int
Output2 = int


TEST1 = """\
rgbrgbrgbr
?rv
o??v???y
??bg?v??
??b?????
???
"""
TEST2 = """\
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
"""


class Solution(SolutionBase[Input, Output1, Output2]):
    def parse_input(self, input_data: InputData) -> Input:
        return input_data

    def solve_line(self, line: str) -> int:
        ans = 0
        for sz in range(1, len(line) + 1):
            for i in range(sz):
                s = {
                    line[j] for j in range(i, len(line), sz) if line[j] != "?"
                }
                if len(s) > 1:
                    break
            else:
                ans += sz
                break
        return ans

    def part_1(self, inputs: Input) -> Output1:
        return sum(self.solve_line(line) for line in inputs)

    def part_2(self, inputs: Input) -> Output2:
        return self.solve_line("".join(inputs))

    @aoc_samples(
        (
            ("part_1", TEST1, 16),
            ("part_2", TEST2, 16),
        )
    )
    def samples(self) -> None:
        pass


solution = Solution(2026, 4)


def main() -> None:
    solution.run(sys.argv)


if __name__ == "__main__":
    main()
