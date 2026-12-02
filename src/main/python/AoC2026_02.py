#! /usr/bin/env python3
#
# Advent of Code 2026 Day 2
#

import sys
from collections import Counter

from aoc.common import InputData
from aoc.common import SolutionBase
from aoc.common import aoc_samples

Input = str
Output1 = int
Output2 = int

COLORS = "roygbvroygbv"

TEST1 = """obbvb"""
TEST2 = """roygbv"""
TEST3 = """vbgyor"""
TEST4 = """vvvvvv"""
TEST5 = """rybryb"""
TEST6 = """vrvbvg"""
TEST7 = """groovyyoyo"""
TEST8 = """roygbvroygbvroygbv"""


class Solution(SolutionBase[Input, Output1, Output2]):
    def parse_input(self, input_data: InputData) -> Input:
        return next(iter(input_data))

    def dist(self, start: str, end: str) -> int:
        if start == end:
            return 6
        p1 = COLORS.find(start, 0)
        p2 = COLORS.find(end, p1)
        return p2 - p1

    def part_1(self, inputs: Input) -> Output1:
        ans = 0
        ch = "r"
        for tst in inputs:
            ans += self.dist(ch, tst)
            ch = tst
        return ans

    def part_2(self, inputs: Input) -> Output2:
        ctr = Counter(inputs)
        ans = 0
        ch = "r"
        for tst in ("r", "v", "b", "g", "y", "o"):
            if tst in ctr:
                ans += self.dist(ch, tst)
                ans += (ctr[tst] - 1) * 6
                ch = tst
        return ans

    @aoc_samples(
        (
            ("part_1", TEST1, 16),
            ("part_1", TEST2, 11),
            ("part_1", TEST3, 30),
            ("part_1", TEST4, 35),
            ("part_2", TEST5, 32),
            ("part_2", TEST6, 33),
            ("part_2", TEST7, 55),
            ("part_2", TEST8, 103),
        )
    )
    def samples(self) -> None:
        pass


solution = Solution(2026, 2)


def main() -> None:
    solution.run(sys.argv)


if __name__ == "__main__":
    main()
