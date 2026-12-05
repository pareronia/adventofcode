#! /usr/bin/env python3
#
# Advent of Code 2026 Day 5
#

import sys
from collections import deque
from itertools import product

from aoc.common import InputData
from aoc.common import SolutionBase
from aoc.common import aoc_samples

Input = list[str]
Output1 = int
Output2 = int


TEST = """\
[9] [*9] [/2] [1->9] [oct] [bksp]
"""


class Solution(SolutionBase[Input, Output1, Output2]):
    def parse_input(self, input_data: InputData) -> Input:
        line = next(iter(input_data))
        return line[1:][:-1].split("] [")

    def exec(self, op: str, num: str) -> str:
        if op == "bksp":
            num = "0" if len(num) == 1 else num[:-1]
        elif op == "oct":
            num = f"{int(num):o}"
        elif op.startswith("*"):
            num = str(int(num) * int(op[1:]))
        elif op.startswith("/"):
            num = str(int(num) // int(op[1:]))
        elif "->" in op:
            num = num.replace(op[0], op[3])
        else:
            num = op if num == "0" else num + op
        return num

    def part_1(self, inputs: Input) -> Output1:
        ans = set[int]()
        for n in [1, 2, 3]:
            for c in product(inputs, repeat=n):
                num = "0"
                for op in c:
                    num = self.exec(op, num)
                ans.add(int(num))
        return sum(ans)

    def part_2(self, inputs: Input) -> Output2:
        ans = set[int]()
        q: deque[str] = deque()
        q.append("0")
        ans.add(0)
        while len(q) != 0:
            num = q.popleft()
            for op in inputs:
                res = self.exec(op, num)
                if int(res) in ans or len(res) > 4:
                    continue
                ans.add(int(res))
                q.append(res)
        return sum(ans)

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
