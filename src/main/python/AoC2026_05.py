#! /usr/bin/env python3
#
# Advent of Code 2026 Day 5
#

import sys
from collections.abc import Iterator
from dataclasses import dataclass
from enum import Enum
from enum import auto
from enum import unique
from typing import Self

from aoc.common import InputData
from aoc.common import SolutionBase
from aoc.common import aoc_samples
from aoc.graph import flood_fill


@unique
class Mode(Enum):
    PART_1 = auto()
    PART_2 = auto()

    def filter(self, node: tuple[int, int]) -> bool:
        n, num = node
        match self:
            case Mode.PART_1:
                return n < 3
            case Mode.PART_2:
                return num < 10_000


@unique
class ButtonType(Enum):
    BKSP = auto()
    OCT = auto()
    MUL = auto()
    DIV = auto()
    REPLACE = auto()
    APPEND = auto()


@dataclass(frozen=True)
class Button:
    op: ButtonType
    operand_1: int | None
    operand_2: int | None

    @classmethod
    def from_string(cls, string: str) -> Self:
        if string == "bksp":
            return cls(ButtonType.BKSP, None, None)
        if string == "oct":
            return cls(ButtonType.OCT, None, None)
        if string.startswith("*"):
            return cls(ButtonType.MUL, int(string[1:]), None)
        if string.startswith("/"):
            return cls(ButtonType.DIV, int(string[1:]), None)
        if "->" in string:
            return cls(ButtonType.REPLACE, int(string[0]), int(string[3]))
        return cls(ButtonType.APPEND, int(string), None)

    def push(self, num: int) -> int:
        match self.op:
            case ButtonType.BKSP:
                return num // 10
            case ButtonType.OCT:
                return int(f"{int(num):o}")
            case ButtonType.MUL:
                assert self.operand_1 is not None
                return num * self.operand_1
            case ButtonType.DIV:
                assert self.operand_1 is not None
                return num // self.operand_1
            case ButtonType.REPLACE:
                return int(
                    str(num).replace(str(self.operand_1), str(self.operand_2))
                )
            case ButtonType.APPEND:
                assert self.operand_1 is not None
                return 10 * num + self.operand_1


Input = set[Button]
Output1 = int
Output2 = int


TEST = "[9] [*9] [/2] [1->9] [oct] [bksp]"


class Solution(SolutionBase[Input, Output1, Output2]):
    def parse_input(self, input_data: InputData) -> Input:
        return {
            Button.from_string(s)
            for s in next(iter(input_data))[1:][:-1].split("] [")
        }

    def solve(self, buttons: Input, mode: Mode) -> int:
        def adjacent(node: tuple[int, int]) -> Iterator[tuple[int, int]]:
            n, num = node
            for button in buttons:
                nnum = button.push(num)
                if mode.filter((n, nnum)) and nnum not in nums:
                    nums.add(nnum)
                    yield n + 1, nnum

        nums = set[int]()
        flood_fill((0, 0), adjacent)
        return sum(nums)

    def part_1(self, buttons: Input) -> Output1:
        return self.solve(buttons, Mode.PART_1)

    def part_2(self, buttons: Input) -> Output2:
        return self.solve(buttons, Mode.PART_2)

    @aoc_samples(
        (
            ("part_1", TEST, 4268),
            ("part_2", TEST, 35332647),
        )
    )
    def samples(self) -> None:
        pass


solution = Solution(2026, 5)


def main() -> None:
    solution.run(sys.argv)


if __name__ == "__main__":
    main()
