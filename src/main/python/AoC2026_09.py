#! /usr/bin/env python3
#
# Advent of Code 2026 Day 9
#

import sys
from collections.abc import Iterator
from enum import Enum
from enum import auto
from enum import unique
from functools import reduce
from operator import or_

from aoc.common import InputData
from aoc.common import SolutionBase
from aoc.common import aoc_samples

Input = list[str]
Output1 = int
Output2 = int
Direction = tuple[int, int]
Cell = tuple[int, int]
Grid = list[list[str]]


TEST1 = """\
...#..
......
F...F.
L..7..
......
...#..
"""
TEST2 = """\
..........
.|.F..|...
..|....-..
...L.F-..J
L...#...-.
.....-...|
..7#L..|..
|.........
..||..-.-.
..........
"""

VERTICAL = "|"
HORIZONTAL = "-"
DAMAGED = "."
TOP_LEFT = "F"
TOP_RIGHT = "7"
BOTTOM_LEFT = "L"
BOTTOM_RIGHT = "J"
OK_RIGHT = (HORIZONTAL, TOP_RIGHT, BOTTOM_RIGHT)
OK_LEFT = (HORIZONTAL, TOP_LEFT, BOTTOM_LEFT)
OK_DOWN = (VERTICAL, BOTTOM_RIGHT, BOTTOM_LEFT)
OK_UP = (VERTICAL, TOP_RIGHT, TOP_LEFT)
UP = 0
RIGHT = 1
DOWN = 2
LEFT = 3
DIRECTIONS = [(-1, 0), (0, 1), (1, 0), (0, -1)]
OK = {
    DIRECTIONS[RIGHT]: OK_RIGHT,
    DIRECTIONS[LEFT]: OK_LEFT,
    DIRECTIONS[UP]: OK_UP,
    DIRECTIONS[DOWN]: OK_DOWN,
}
COST = {
    VERTICAL: 2,
    HORIZONTAL: 3,
    TOP_LEFT: 5,
    TOP_RIGHT: 7,
    BOTTOM_LEFT: 11,
    BOTTOM_RIGHT: 13,
}
MAP = {
    VERTICAL: [
        DIRECTIONS[UP],
        DIRECTIONS[DOWN],
        DIRECTIONS[LEFT],
        DIRECTIONS[RIGHT],
    ],
    HORIZONTAL: [
        DIRECTIONS[LEFT],
        DIRECTIONS[RIGHT],
        DIRECTIONS[UP],
        DIRECTIONS[DOWN],
    ],
    TOP_LEFT: [
        DIRECTIONS[RIGHT],
        DIRECTIONS[DOWN],
        DIRECTIONS[UP],
        DIRECTIONS[LEFT],
    ],
    TOP_RIGHT: [
        DIRECTIONS[LEFT],
        DIRECTIONS[DOWN],
        DIRECTIONS[UP],
        DIRECTIONS[RIGHT],
    ],
    BOTTOM_LEFT: [
        DIRECTIONS[RIGHT],
        DIRECTIONS[UP],
        DIRECTIONS[DOWN],
        DIRECTIONS[LEFT],
    ],
    BOTTOM_RIGHT: [
        DIRECTIONS[LEFT],
        DIRECTIONS[UP],
        DIRECTIONS[DOWN],
        DIRECTIONS[RIGHT],
    ],
}


@unique
class Possible(Enum):
    YES = auto()
    NO = auto()
    NA = auto()


@unique
class FixType(Enum):
    PART_1 = auto()
    PART_2 = auto()


class Possibles:
    the_map: dict[Direction, Possible]

    def __init__(self) -> None:
        self.the_map = dict[Direction, Possible]()

    def put(self, direction: Direction, possible: Possible) -> None:
        self.the_map[direction] = possible

    def possible(self, direction: Direction) -> bool:
        return self.the_map[direction] == Possible.YES

    def not_possible(self, direction: Direction) -> bool:
        return self.the_map[direction] == Possible.NO


class Solution(SolutionBase[Input, Output1, Output2]):
    def parse_input(self, input_data: InputData) -> Input:
        return list(input_data)

    def part_1(self, inputs: Input) -> Output1:
        return self.solve(inputs, FixType.PART_1)

    def part_2(self, inputs: Input) -> Output2:
        return self.solve(inputs, FixType.PART_2)

    def solve(self, inputs: Input, fix_type: FixType) -> int:
        grid = [list(line) for line in inputs]
        traces = sum(grid[r][c] == DAMAGED for r, c in self.cells(grid))
        while True:
            if self.fix(grid, fix_type, traces) == 0:
                break
        return sum(
            COST[grid[r][c]] * (1 + r + 1_000 * c)
            for r, c in self.cells(grid)
            if grid[r][c] in COST
        )

    def get_possible(
        self, grid: Grid, cell: Cell, direction: Direction
    ) -> Possible:
        def it() -> Iterator[Cell]:
            r, c = cell
            while True:
                r, c = r + direction[0], c + direction[1]
                if 0 <= r < len(grid) and 0 <= c < len(grid[r]):
                    yield (r, c)
                else:
                    break

        nxt = next(it(), None)
        if nxt is None:
            return Possible.NO
        value = grid[nxt[0]][nxt[1]]
        return (
            Possible.NA
            if value == DAMAGED
            else Possible.YES
            if value in OK[direction]
            else Possible.NO
        )

    def fix(self, grid: Grid, fix_type: FixType, sz: int) -> int:
        cnt = 0
        p = Possibles()
        for r, c in self.cells(grid):
            if grid[r][c] != DAMAGED:
                continue
            for direction in DIRECTIONS:
                p.put(direction, self.get_possible(grid, (r, c), direction))
            if fix_type == FixType.PART_2:
                for direction in DIRECTIONS:
                    if reduce(
                        or_,
                        (
                            p.possible(d)
                            and self.find_loop(grid, (r, c), d, direction, sz)
                            for d in DIRECTIONS
                            if d != direction
                        ),
                    ):
                        p.put(direction, Possible.NO)
            for k in MAP:
                if (p.possible(MAP[k][0]) and p.possible(MAP[k][1])) or (
                    p.not_possible(MAP[k][2]) and p.not_possible(MAP[k][3])
                ):
                    grid[r][c] = k
            if grid[r][c] != DAMAGED:
                cnt += 1
        return cnt

    def find_loop(
        self,
        grid: Grid,
        cell: Cell,
        start: Direction,
        end: Direction,
        expected_sz: int,
    ) -> bool:
        r, c = cell[0] + start[0], cell[1] + start[1]
        the_end = cell[0] + end[0], cell[1] + end[1]
        direction = start
        sz = 2
        while True:
            value = grid[r][c]
            if (r, c) == the_end or value == DAMAGED:
                break
            sz += 1
            for i, d in enumerate(DIRECTIONS):
                if value in OK[d] and d != direction:
                    direction = DIRECTIONS[(i + 2) % 4]
                    r, c = r + direction[0], c + direction[1]
                    break
        return (r, c) == the_end and sz < expected_sz

    def cells(self, grid: Grid) -> Iterator[Cell]:
        for r in range(len(grid)):
            for c in range(len(grid[r])):
                yield (r, c)

    @aoc_samples(
        (
            ("part_1", TEST1, 290521),
            ("part_1", TEST2, 1853455),
            ("part_2", TEST1, 662985),
            ("part_2", TEST2, 2663193),
        )
    )
    def samples(self) -> None:
        pass


solution = Solution(2026, 9)


def main() -> None:
    solution.run(sys.argv)


if __name__ == "__main__":
    main()
