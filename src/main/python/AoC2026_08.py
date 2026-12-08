#! /usr/bin/env python3
#
# Advent of Code 2026 Day 8
#

import sys
from dataclasses import dataclass
from math import ceil
from math import sqrt
from typing import Self

from aoc.common import InputData
from aoc.common import SolutionBase
from aoc.common import aoc_samples

TEST = """\
Seed: abcde
Password start: 60
Password length: 8
"""


@dataclass(frozen=True)
class PasswordGeneratorInput:
    seed: str
    start: int
    length: int

    @classmethod
    def from_input(cls, input_data: InputData) -> Self:
        seed, start, length = (line.split(": ")[1] for line in input_data)
        return cls(seed, int(start), int(length))


Input = PasswordGeneratorInput
Output1 = str
Output2 = str


class Solution(SolutionBase[Input, Output1, Output2]):
    def parse_input(self, input_data: InputData) -> Input:
        return PasswordGeneratorInput.from_input(input_data)

    def solve(self, inputs: Input) -> str:
        def find(i: int) -> str:
            if i < len(inputs.seed):
                return inputs.seed[i]
            ii = i + 1
            ii -= len(inputs.seed)
            step = ceil((sqrt(8 * ii + 1) - 1) / 2)
            t = step * (step + 1) // 2
            nxt = step + t - ii
            return find(nxt - 1)

        return "".join(
            find(i - 1)
            for i in range(inputs.start, inputs.start + inputs.length)
        )

    def part_1(self, inputs: Input) -> Output1:
        return self.solve(inputs)

    def part_2(self, inputs: Input) -> Output2:
        return self.solve(
            PasswordGeneratorInput(
                inputs.seed, inputs.start + 100_000_000_000_000, inputs.length
            )
        )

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
