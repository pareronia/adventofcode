#! /usr/bin/env python3
#
# Advent of Code 2026 Day 10
#

import sys
from collections import deque
from collections.abc import Iterator
from math import prod
from queue import PriorityQueue

from aoc import my_aocd
from aoc.common import InputData
from aoc.common import SolutionBase
from aoc.common import aoc_samples
from aoc.geometry import Direction
from aoc.graph import bfs
from aoc.grid import Cell
from aoc.grid import CharGrid

Input = InputData
Output1 = int
Output2 = int


TEST = """\
###################
#@#...#@....#@....#
#.#.#.#.###.#.#####
#...#.#.#.#.#.#...#
#.#####.#.#.#.#.#.#
#....S#...#S#...#S#
###################

#########################
#@..#.#@....#@..#.#@....#
#.###.#.#####.#.#.#####.#
#.....#.#...#.#.#.#.#...#
#####.#.#.###.###.#.#.###
#....S#....S#....S#....S#
#########################

#########################
#@..#...#@....#.#@......#
#.#.#.#.#.#####.#.#.#####
#.#...#.#.#.....#.#.....#
#.#######.#.###.#.#####.#
#...#...#.#...#.#.#...#.#
#.#.#.###.###.#.#.###.#.#
#.#....S#.....#S#...#..S#
#########################
"""


class Solution(SolutionBase[Input, Output1, Output2]):
    def parse_input(self, input_data: InputData) -> Input:
        return input_data

    def solve_1(self, grid: CharGrid) -> int:
        def adjacent(node: Cell) -> Iterator[Cell]:
            for nxt in grid.get_capital_neighbours(node):
                if grid.get_value(nxt) != "#":
                    yield nxt

        starts = list(grid.get_all_equal_to("@"))
        ends = list(grid.get_all_equal_to("S"))
        ans = 0
        for start, end in zip(starts, ends, strict=True):
            dist, _ = bfs(start, lambda node: node == end, adjacent)  # noqa: B023
            ans += dist
        return ans

    def part_1(self, inputs: Input) -> Output1:
        return prod(
            self.solve_1(grid)
            for grid in [
                CharGrid.from_strings(b) for b in my_aocd.to_blocks(inputs)
            ]
        )

    def solve_2(self, grid: CharGrid) -> int:
        starts = tuple(grid.get_all_equal_to("@"))
        ends = tuple(grid.get_all_equal_to("S"))
        q = deque(e for e in ends)
        dists = dict.fromkeys(ends, 0)
        while len(q) != 0:
            node = q.popleft()
            for nxt in grid.get_capital_neighbours(node):
                if grid.get_value(nxt) != "#" and nxt not in dists:
                    dists[nxt] = dists[node] + 1
                    q.append(nxt)
        return a_star(grid, starts, ends, dists)

    def part_2(self, inputs: Input) -> Output2:
        return prod(
            self.solve_2(grid)
            for grid in [
                CharGrid.from_strings(b) for b in my_aocd.to_blocks(inputs)
            ]
        )

    @aoc_samples(
        (
            ("part_1", TEST, 48384),
            ("part_2", TEST, 21 * 16 * 34),
        )
    )
    def samples(self) -> None:
        pass


def a_star(
    grid: CharGrid,
    starts: tuple[Cell, ...],
    ends: tuple[Cell, ...],
    dists: dict[Cell, int],
) -> int:
    q: PriorityQueue[tuple[int, int, tuple[Cell, ...]]] = PriorityQueue()
    q.put((max(dists[start] for start in starts), 0, starts))
    seen = {starts: 0}
    while not q.empty():
        _, g, current = q.get()
        if current == ends:
            return g
        if g > seen[current]:
            continue
        for d in Direction.capitals():
            nxt = tuple(
                cell.at(d)
                if grid.is_in_bounds(cell.at(d))
                and grid.get_value(cell.at(d)) != "#"
                else cell
                for cell in current
            )
            if nxt in seen:
                continue
            nxt_g = g + 1
            if seen.get(nxt, sys.maxsize) > nxt_g:
                seen[nxt] = nxt_g
                h = max(dists[cell] for cell in nxt)
                q.put((nxt_g + h, nxt_g, nxt))
    msg = "A* failed to find a solution"
    raise RuntimeError(msg)


solution = Solution(2026, 10)


def main() -> None:
    solution.run(sys.argv)


if __name__ == "__main__":
    main()
