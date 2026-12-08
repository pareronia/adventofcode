#! /usr/bin/env python3
#
# Advent of Code 2026 Day 8
#

import sys
from math import ceil
from math import sqrt

from aoc.common import InputData
from aoc.common import SolutionBase
from aoc.common import aoc_samples
from aoc.common import log

Input = tuple[str, int, int]
Output1 = str
Output2 = str


TEST = """\
Seed: abcde
Password start: 60
Password length: 8
"""


class Solution(SolutionBase[Input, Output1, Output2]):
    def parse_input(self, input_data: InputData) -> Input:
        lines = list(input_data)
        return (
            lines[0].split(": ")[1],
            int(lines[1].split(": ")[1]),
            int(lines[2].split(": ")[1]),
        )

    def part_1(self, inputs: Input) -> Output1:
        seed, start, length = inputs
        start -= 1
        s = seed
        n = 0
        while True:
            if len(s) >= start + length:
                break
            s = s + s[n : 2 * n + 1][::-1]
            n += 1
        return s[start : start + length]

    def part_2(self, inputs: Input) -> Output2:
        seed, start, length = inputs
        start += 100000000000000

        def find(i: int) -> str:
            if i < len(seed):
                return seed[i]
            ii = i + 1
            ii -= len(seed)
            step = ceil((sqrt(8 * ii + 1) - 1) / 2)
            t = step * (step + 1) // 2
            nxt = step + t - ii
            return find(nxt - 1)

        ans = ""
        for i in range(start, start + length):
            tmp = find(i - 1)
            ans += tmp
            log(tmp)
        return ans

    @aoc_samples(
        (
            ("part_1", TEST, "dceacbed"),
            ("part_2", TEST, "edebcaac"),
        )
    )
    def samples(self) -> None:
        pass


solution = Solution(2026, 8)


def main() -> None:
    solution.run(sys.argv)


if __name__ == "__main__":
    main()
