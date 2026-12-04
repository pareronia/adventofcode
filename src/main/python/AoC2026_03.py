#! /usr/bin/env python3
#
# Advent of Code 2026 Day 3
#

from __future__ import annotations

import sys
from dataclasses import dataclass
from enum import Enum
from enum import auto
from enum import unique
from typing import TYPE_CHECKING
from typing import Self

if TYPE_CHECKING:
    from collections.abc import Iterator

from aoc.common import InputData
from aoc.common import SolutionBase
from aoc.common import aoc_samples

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


@unique
class Mode(Enum):
    ALL = auto()
    AXIS_ALIGNED = auto()


@dataclass(frozen=True)
class Forest:
    forest: list[str]

    @classmethod
    def from_input(cls, inputs: InputData) -> Self:
        return cls(list(inputs))

    def _trees(self) -> Iterator[tuple[int, int]]:
        sz = len(self.forest)
        for r in range(sz - 1):
            for c in range(sz - 1):
                if self.forest[r][c] == "#":
                    yield (r, c)

    def count_squares(self, mode: Mode) -> int:
        sz = len(self.forest)
        ans = 0
        for r, c in self._trees():
            for cc in range(1, sz - c):
                if (
                    r + cc < sz
                    and c + cc < sz
                    and self.forest[r][c + cc] == "#"
                    and self.forest[r + cc][c] == "#"
                    and self.forest[r + cc][c + cc] == "#"
                ):
                    ans += 1

                if mode == Mode.AXIS_ALIGNED:
                    continue

                for rr in range(1, sz - r):
                    rr1, cc1 = r + rr, c + cc
                    if not (
                        rr1 < sz and cc1 < sz and self.forest[rr1][cc1] == "#"
                    ):
                        continue
                    rr2, cc2 = rr1 + cc, cc1 - rr
                    if not (
                        rr2 < sz and cc2 >= 0 and self.forest[rr2][cc2] == "#"
                    ):
                        continue
                    rr3, cc3 = rr2 - rr, cc2 - cc
                    if not (
                        rr3 >= 0 and cc3 >= 0 and self.forest[rr3][cc3] == "#"
                    ):
                        continue
                    ans += 1
        return ans


Input = Forest
Output1 = int
Output2 = int


class Solution(SolutionBase[Input, Output1, Output2]):
    def parse_input(self, input_data: InputData) -> Input:
        return Forest.from_input(input_data)

    def part_1(self, forest: Input) -> Output1:
        return forest.count_squares(Mode.AXIS_ALIGNED)

    def part_2(self, forest: Input) -> Output2:
        return forest.count_squares(Mode.ALL)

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
