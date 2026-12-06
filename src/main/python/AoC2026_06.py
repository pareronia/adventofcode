#! /usr/bin/env python3
#
# Advent of Code 2026 Day 6
#

import sys
from collections import defaultdict

from aoc.common import InputData
from aoc.common import SolutionBase
from aoc.common import aoc_samples
from aoc.grid import Cell
from aoc.grid import GridBuilder
from aoc.grid import IntGrid

Input = IntGrid
Output1 = int
Output2 = str


TEST = """\
7-8
6-9,8
1-4,6
5-7,6,2
9-2,4
3-1
8-3
"""


class Solution(SolutionBase[Input, Output1, Output2]):
    def parse_input(self, input_data: InputData) -> Input:
        edges = defaultdict[int, set[int]](set)
        for line in input_data:
            node_1, other = line.split("-")
            for n in other.split(","):
                edges[int(node_1)].add(int(n))
                edges[int(n)].add(int(node_1))
        return GridBuilder.build(edges)

    def part_1(self, grid: Input) -> Output1:
        return grid.get_value_at(
            grid.get_max_row_index() // 2, grid.get_max_col_index() // 2
        )

    def solve_part_2(
        self, grid: Input, given: dict[int, Cell], target: int
    ) -> Output2:
        def get_distance(points: dict[int, Cell], from_: int, to: int) -> Cell:
            return Cell(
                points[from_].row - points[to].row,
                points[from_].col - points[to].col,
            )

        d12 = get_distance(given, 1, 2)
        d13 = get_distance(given, 1, 3)
        for grid2 in grid.get_permutations():
            points = {
                i: next(iter(grid2.get_all_equal_to(i))) for i in (1, 2, 3)
            }
            test12 = get_distance(points, 1, 2)
            test13 = get_distance(points, 1, 3)
            if d12 == test12 and d13 == test13:
                ans = next(iter(grid2.get_all_equal_to(target)))
                r = given[1].row + ans.row - points[1].row
                c = given[1].col + ans.col - points[1].col
                return f"{r},{c}"
        raise ValueError

    def sample_2(self, grid: Input) -> Output2:
        given = {1: Cell(11, 20), 2: Cell(10, 22), 3: Cell(12, 20)}
        return self.solve_part_2(grid, given, target=7)

    def part_2(self, grid: Input) -> Output2:
        given = {1: Cell(47, 30), 2: Cell(29, 59), 3: Cell(56, 35)}
        return self.solve_part_2(grid, given, target=2026)

    @aoc_samples(
        (
            ("part_1", TEST, 6),
            ("sample_2", TEST, "12,22"),
        )
    )
    def samples(self) -> None:
        pass


solution = Solution(2026, 6)


def main() -> None:
    solution.run(sys.argv)


if __name__ == "__main__":
    main()
