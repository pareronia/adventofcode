#! /usr/bin/env python3
#
# Advent of Code 2026 Day 10
#

import heapq
import sys
from collections import defaultdict
from collections import deque
from collections.abc import Iterator
from math import prod

from aoc import my_aocd
from aoc.common import InputData
from aoc.common import SolutionBase
from aoc.common import aoc_samples
from aoc.graph import bfs

Tile = tuple[int, int]
Region = tuple[set[Tile], tuple[Tile, ...], tuple[Tile, ...]]
Input = list[Region]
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

MOVES = ((-1, 0), (0, 1), (1, 0), (0, -1))


class Solution(SolutionBase[Input, Output1, Output2]):
    def parse_input(self, input_data: InputData) -> Input:
        regions = list[Region]()
        for block in my_aocd.to_blocks(input_data):
            tiles = defaultdict[str, set[Tile]](set)
            for r, row in enumerate(block):
                for c, ch in enumerate(row):
                    tiles[ch].add((r, c))
            starts = tuple(sorted(tile for tile in tiles["@"]))
            ends = tuple(sorted(tile for tile in tiles["S"]))
            opens = tiles["S"] | tiles["@"] | tiles["."]
            regions.append((opens, starts, ends))
        return regions

    def part_1(self, inputs: Input) -> Output1:
        def solve(region: Region) -> int:
            opens, starts, ends = region

            def adjacent(tile: Tile) -> Iterator[Tile]:
                yield from (
                    (tile[0] + dr, tile[1] + dc)
                    for dr, dc in MOVES
                    if (tile[0] + dr, tile[1] + dc) in opens
                )

            return sum(
                bfs(start, lambda node: node == end, adjacent)[0]  # noqa: B023
                for start, end in zip(starts, ends, strict=True)
            )

        return prod(solve(region) for region in inputs)

    def part_2(self, inputs: Input) -> Output2:
        return prod(a_star(region) for region in inputs)

    @aoc_samples(
        (
            ("part_1", TEST, 48384),
            ("part_2", TEST, 21 * 16 * 34),
        )
    )
    def samples(self) -> None:
        pass


def a_star(region: Region) -> int:
    opens, starts, ends = region
    dq = deque(e for e in ends)
    dists = dict.fromkeys(ends, 0)
    while len(dq) != 0:
        node = dq.popleft()
        r, c = node
        for dr, dc in MOVES:
            rr, cc = r + dr, c + dc
            if (rr, cc) in opens and (rr, cc) not in dists:
                dists[(rr, cc)] = dists[node] + 1
                dq.append((rr, cc))
    q = [(max(dists[start] for start in starts), 0, starts)]
    seen = {starts: 0}
    while len(q) != 0:
        _, g, current = heapq.heappop(q)
        if current == ends:
            return g
        if g > seen[current]:
            continue
        for dr, dc in MOVES:
            nxt = tuple(
                (r + dr, c + dc) if (r + dr, c + dc) in opens else (r, c)
                for r, c in current
            )
            nxt_g = g + 1
            if seen.get(nxt, sys.maxsize) > nxt_g:
                seen[nxt] = nxt_g
                h = max(dists[tile] for tile in nxt)
                heapq.heappush(q, (nxt_g + h, nxt_g, nxt))
    msg = "A* failed to find a solution"
    raise RuntimeError(msg)


solution = Solution(2026, 10)


def main() -> None:
    solution.run(sys.argv)


if __name__ == "__main__":
    main()
