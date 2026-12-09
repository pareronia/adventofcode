#! /usr/bin/env python3
#
# Advent of Code 2026 Day 9
#

import sys
from enum import Enum
from enum import auto
from enum import unique
from functools import reduce
from operator import or_

from aoc.common import InputData
from aoc.common import SolutionBase
from aoc.common import aoc_samples
from aoc.geometry import Direction
from aoc.geometry import Turn
from aoc.grid import Cell
from aoc.grid import CharGrid

Input = list[str]
Output1 = int
Output2 = int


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
OK = {
    Direction.RIGHT: OK_RIGHT,
    Direction.LEFT: OK_LEFT,
    Direction.UP: OK_UP,
    Direction.DOWN: OK_DOWN,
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
        Direction.UP,
        Direction.DOWN,
        Direction.LEFT,
        Direction.RIGHT,
    ],
    HORIZONTAL: [
        Direction.LEFT,
        Direction.RIGHT,
        Direction.UP,
        Direction.DOWN,
    ],
    TOP_LEFT: [
        Direction.RIGHT,
        Direction.DOWN,
        Direction.UP,
        Direction.LEFT,
    ],
    TOP_RIGHT: [
        Direction.LEFT,
        Direction.DOWN,
        Direction.UP,
        Direction.RIGHT,
    ],
    BOTTOM_LEFT: [
        Direction.RIGHT,
        Direction.UP,
        Direction.DOWN,
        Direction.LEFT,
    ],
    BOTTOM_RIGHT: [
        Direction.LEFT,
        Direction.UP,
        Direction.DOWN,
        Direction.RIGHT,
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
        grid = CharGrid.from_strings(inputs)
        traces = sum(1 for _ in grid.get_all_equal_to(DAMAGED))
        while True:
            if self.fix(grid, fix_type, traces) == 0:
                break
        return sum(
            COST[grid.get_value(cell)] * (1 + cell.row + 1_000 * cell.col)
            for cell in grid.get_cells()
            if grid.get_value(cell) in COST
        )

    def get_possible(
        self, grid: CharGrid, cell: Cell, direction: Direction
    ) -> Possible:
        nxt = next(grid.get_cells_dir(cell, direction), None)
        if nxt is None:
            return Possible.NO
        value = grid.get_value(nxt)
        return (
            Possible.NA
            if value == DAMAGED
            else Possible.YES
            if value in OK[direction]
            else Possible.NO
        )

    def fix(self, grid: CharGrid, fix_type: FixType, sz: int) -> int:
        cnt = 0
        p = Possibles()
        for cell in grid.get_all_equal_to(DAMAGED):
            for direction in Direction.capitals():
                p.put(direction, self.get_possible(grid, cell, direction))
            if fix_type == FixType.PART_2:
                for direction in Direction.capitals():
                    if reduce(
                        or_,
                        (
                            p.possible(d)
                            and self.find_loop(grid, cell, d, direction, sz)
                            for d in Direction.capitals()
                            if d != direction
                        ),
                    ):
                        p.put(direction, Possible.NO)
            for k in MAP:
                if (p.possible(MAP[k][0]) and p.possible(MAP[k][1])) or (
                    p.not_possible(MAP[k][2]) and p.not_possible(MAP[k][3])
                ):
                    grid.set_value(cell, k)
            if grid.get_value(cell) != DAMAGED:
                cnt += 1
        return cnt

    def find_loop(
        self,
        grid: CharGrid,
        cell: Cell,
        start: Direction,
        end: Direction,
        expected_sz: int,
    ) -> bool:
        curr = cell.at(start)
        direction = start
        sz = 2
        while True:
            value = grid.get_value(curr)
            if curr == cell.at(end) or value == DAMAGED:
                break
            sz += 1
            for d in Direction.capitals():
                if value in OK[d] and d != direction:
                    direction = d.turn(Turn.AROUND)
                    curr = curr.at(direction)
                    break
        return curr == cell.at(end) and sz < expected_sz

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
