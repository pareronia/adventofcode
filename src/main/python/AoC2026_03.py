#! /usr/bin/env python3
#
# Advent of Code 2026 Day 3
#

import sys
from collections.abc import Iterator

from aoc.common import InputData
from aoc.common import SolutionBase
from aoc.common import aoc_samples

Input = list[str]
Output1 = int
Output2 = int


TEST1 = """\
#..#
.##.
.##.
#..#
"""
TEST2 = """\
#...#
.....
..#.#
.....
#.#.#
"""
TEST3 = """\
#...#..
.......
..#...#
.......
#...#..
.......
..#...#
"""
TEST4 = """\
.##..
.##.#
.....
#.##.
..##.
"""
TEST5 = """\
#.#.#
.....
#.#.#
.....
#.#.#
"""
TEST6 = """\
#####
#####
#####
#####
#####
"""
TEST7 = """\
#...#
.....
.....
.....
#...#
"""
TEST8 = """\
.#...
....#
.....
#....
...#.
"""
TEST9 = """\
..#..
.....
#...#
.....
..#..
"""
TEST10 = """\
....#..
.......
#......
.......
......#
.......
..#....
"""
TEST11 = """\
#..#..#
.......
.......
#..#..#
.......
.......
#..#..#
"""
TEST12 = """\
..#....
....#..
.#....#
...#...
#....#.
..#....
....#..
"""
TEST13 = """\
#.###
.##.#
##.##
.#.#.
.##.#
"""
TEST14 = """\
#######
#######
#######
#######
#######
#######
#######
"""


class Solution(SolutionBase[Input, Output1, Output2]):
    def parse_input(self, input_data: InputData) -> Input:
        return list(input_data)

    def trees(self, inputs: Input) -> Iterator[tuple[int, int]]:
        sz = len(inputs)
        for r in range(sz - 1):
            for c in range(sz - 1):
                if inputs[r][c] == "#":
                    yield (r, c)

    def square(self, inputs: Input, r: int, c: int, d: int) -> bool:
        sz = len(inputs)
        return (
            r + d < sz
            and c + d < sz
            and inputs[r][c + d] == "#"
            and inputs[r + d][c] == "#"
            and inputs[r + d][c + d] == "#"
        )

    def part_1(self, inputs: Input) -> Output1:
        sz = len(inputs)
        ans = 0
        for r, c in self.trees(inputs):
            for cc in range(1, sz - c):
                if self.square(inputs, r, c, cc):
                    ans += 1
        return ans

    def part_2(self, inputs: Input) -> Output2:
        sz = len(inputs)
        ans = 0
        for r, c in self.trees(inputs):
            for cc in range(1, sz - c):
                if self.square(inputs, r, c, cc):
                    ans += 1
                for rr in range(1, sz - r):
                    rr1, cc1 = r + rr, c + cc
                    if not (rr1 < sz and cc1 < sz and inputs[rr1][cc1] == "#"):
                        continue
                    rr2, cc2 = rr1 + cc, cc1 - rr
                    if not (rr2 < sz and cc2 >= 0 and inputs[rr2][cc2] == "#"):
                        continue
                    rr3, cc3 = rr2 - rr, cc2 - cc
                    if not (rr3 >= 0 and cc3 >= 0 and inputs[rr3][cc3] == "#"):
                        continue
                    ans += 1
        return ans

    @aoc_samples(
        (
            ("part_1", TEST1, 2),
            ("part_1", TEST2, 2),
            ("part_1", TEST3, 2),
            ("part_1", TEST4, 2),
            ("part_1", TEST5, 5),
            ("part_1", TEST6, 30),
            ("part_2", TEST7, 1),
            ("part_2", TEST8, 1),
            ("part_2", TEST9, 1),
            ("part_2", TEST10, 1),
            ("part_2", TEST11, 6),
            ("part_2", TEST12, 6),
            ("part_2", TEST13, 5),
            ("part_2", TEST14, 196),
        )
    )
    def samples(self) -> None:
        pass


solution = Solution(2026, 3)


def main() -> None:
    solution.run(sys.argv)


if __name__ == "__main__":
    main()
