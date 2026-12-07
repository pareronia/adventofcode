#! /usr/bin/env python3
#
# Advent of Code 2026 Day 7
#

import sys

from aoc.common import InputData
from aoc.common import SolutionBase
from aoc.common import aoc_samples

Input = list[str]
Output1 = str
Output2 = str


TEST = """\
A is at 10606,13707
B is +17,-161 from A
C is -91,+60 from D
E is at 10379,13888
G is +0,-0 from H
SHOVEL is between F and C
F is at 9960,13817
D is between E and B
"""

PRECISION = 1e-9


class Solution(SolutionBase[Input, Output1, Output2]):
    def parse_input(self, input_data: InputData) -> Input:
        return list(input_data)

    def part_1(self, inputs: Input) -> Output1:
        def dfs(target: str) -> tuple[int, int]:
            s = d[target].split()
            if s[0] == "between":
                a = dfs(s[1])
                b = dfs(s[3])
                return ((a[0] + b[0]) // 2, (a[1] + b[1]) // 2)
            if s[1] == "from":
                b = dfs(s[2])
                ss = s[0].split(",")
                return (
                    b[0] + (1 if ss[0][0] == "+" else -1) * int(ss[0][1:]),
                    b[1] + (1 if ss[1][0] == "+" else -1) * int(ss[1][1:]),
                )
            if s[0] == "at":
                ss = s[1].split(",")
                return (int(ss[0]), int(ss[1]))
            raise ValueError

        d = dict[str, str]()
        for line in inputs:
            sp = line.split(" is ")
            d[sp[0]] = sp[1]
        ans = dfs("SHOVEL")
        return f"{ans[0]},{ans[1]}"

    def part_2(self, inputs: Input) -> Output2:
        """https://old.reddit.com/r/adventofcode/comments/1yeuk5m/2026_day_7_solutions/19tr04e2qgghs/."""
        eqs = list[dict[str, float | complex]]()
        for line in inputs:
            s = line.split()
            if s[2] == "between":
                eqs.append({"": 0, s[0]: 2, s[3]: -1, s[5]: -1})
            elif s[3] == "from":
                r, j = map(int, s[2].split(","))
                eqs.append({"": complex(r, j), s[0]: 1, s[4]: -1})
            elif s[2] == "at":
                r, j = map(int, s[3].split(","))
                eqs.append({"": complex(r, j), s[0]: 1})

        rows = dict[str, dict[str, float | complex]]()
        for row in eqs:
            col = next(k for k in row if k and abs(row[k]) > PRECISION)
            c = row[col]
            for k in row:
                row[k] /= c
            for eq in eqs:
                f = eq.get(col, 0)
                if eq == row or abs(f) <= PRECISION:
                    continue
                for k in row:
                    eq[k] = eq.get(k, 0) - f * row[k]
            rows[col] = row
        ans = rows["X"][""]
        return f"{int(ans.real)},{int(ans.imag)}"

    @aoc_samples((("part_1", TEST, "10185,13797"),))
    def samples(self) -> None:
        pass


solution = Solution(2026, 7)


def main() -> None:
    solution.run(sys.argv)


if __name__ == "__main__":
    main()
