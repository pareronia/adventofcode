#! /usr/bin/env python3
#
# Advent of Code 2026 Day 11
#

import sys
from collections import deque

from aoc.common import InputData
from aoc.common import SolutionBase
from aoc.common import aoc_samples

Input = list[str]
Output1 = int
Output2 = int


TEST = """\
acc = acc + 48 if acc < 460
acc = 1538 - acc
acc = 2109 - acc if acc > 1055
acc = acc + 513
acc = acc + -8 if acc > 1554
acc = 3937 - acc
acc = 4773 - acc if acc > 2385
acc = acc + 1 if acc > 2380
acc = 4765 - acc if acc < 2382
acc = acc + -1 if acc < 2384
acc = 4769 - acc if acc < 2385
acc = acc + -359
"""


class Solution(SolutionBase[Input, Output1, Output2]):
    def parse_input(self, input_data: InputData) -> Input:
        return list(input_data)

    def part_1(self, inputs: Input) -> Output1:
        ans = 2026
        for inp in inputs:
            line = inp[len("acc = ") :]
            if " < " in line:
                arg = int(line.split()[-1])
                if not ans < arg:
                    continue
            if " > " in line:
                arg = int(line.split()[-1])
                if not ans > arg:
                    continue
            if line.startswith("acc"):
                arg = int(line.split()[2])
                if " + " in line:
                    ans += arg
                else:
                    ans -= arg
            else:
                arg = int(line.split()[0])
                ans = arg + ans if "+" in line else arg - ans
        return ans

    def part_2(self, inputs: Input) -> Output2:  # noqa:C901
        def run_line(idx: int, num: int) -> set[int]:
            res = set[int]()
            line = inputs[::-1][idx]
            line = line[len("acc = ") :]
            if line.startswith("acc"):
                arg = int(line.split()[2])
                num_1 = num - arg if " + " in line else num + arg
            else:
                arg = int(line.split()[0])
                num_1 = arg + num if "+" in line else arg - num
            if " < " in line:
                arg = int(line.split()[-1])
                if num_1 < arg:
                    res.add(num_1)
                if num >= arg:
                    res.add(num)
            elif " > " in line:
                arg = int(line.split()[-1])
                if num_1 > arg:
                    res.add(num_1)
                if num <= arg:
                    res.add(num)
            else:
                res.add(num_1)
            return res

        ans = set[int]()
        sz = len(inputs)
        q = deque[tuple[int, int]]([(0, 2026)])
        seen = {(0, 2026)}
        while len(q) != 0:
            idx, num = q.popleft()
            if idx == sz:
                ans.add(num)
                continue
            seen.add((idx, num))
            res = run_line(idx, num)
            for nxt in res:
                if (idx + 1, nxt) not in seen:
                    q.append((idx + 1, nxt))

        return len(ans)

    @aoc_samples(
        (
            ("part_1", TEST, 3545),
            ("part_2", TEST, 40),
        )
    )
    def samples(self) -> None:
        pass


solution = Solution(2026, 11)


def main() -> None:
    solution.run(sys.argv)


if __name__ == "__main__":
    main()
