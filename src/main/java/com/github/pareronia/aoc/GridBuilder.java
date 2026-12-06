package com.github.pareronia.aoc;

import static java.util.stream.Collectors.toSet;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * <a href="https://algo.monster/liteproblems/3311">Construct 2D Grid Matching Graph Layout</a>
 */
public final class GridBuilder {

    private GridBuilder() {
    }

    @SuppressWarnings({"PMD.CognitiveComplexity", "PMD.AvoidInstantiatingObjectsInLoops"})
    public static IntGrid build(final Map<Integer, Set<Integer>> edges) {
        final Set<Integer> corners =
                edges.keySet().stream().filter(k -> edges.get(k).size() == 2).collect(toSet());

        final List<Integer> firstRow = new ArrayList<>();
        int currentNode = corners.stream().findFirst().get();
        firstRow.add(currentNode);

        int previousNode = currentNode;
        currentNode = edges.get(previousNode).stream().findFirst().get();

        while (edges.get(currentNode).size() > 2) {
            firstRow.add(currentNode);
            for (final int n : edges.get(currentNode)) {
                if (n != previousNode && edges.get(n).size() < 4) {
                    previousNode = currentNode;
                    currentNode = n;
                    break;
                }
            }
        }
        firstRow.add(currentNode);

        final List<List<Integer>> grid = new ArrayList<>();
        grid.add(new ArrayList<>(firstRow));

        final boolean[] visited =
                new boolean
                        [edges.keySet().stream().mapToInt(Integer::intValue).max().getAsInt() + 1];
        final int rowWidth = firstRow.size();
        final int numRows = edges.size() / rowWidth;

        List<Integer> currentRow = firstRow;
        for (int i = 0; i < numRows - 1; i++) {
            for (final int node : currentRow) {
                visited[node] = true;
            }

            final List<Integer> nextRow = new ArrayList<>();
            for (final int node : currentRow) {
                for (final int neighbor : edges.get(node)) {
                    if (!visited[neighbor]) {
                        nextRow.add(neighbor);
                        break;
                    }
                }
            }

            grid.add(new ArrayList<>(nextRow));
            currentRow = nextRow;
        }

        final int[][] values = new int[grid.size()][rowWidth];
        for (int i = 0; i < grid.size(); i++) {
            for (int j = 0; j < rowWidth; j++) {
                values[i][j] = grid.get(i).get(j);
            }
        }

        return new IntGrid(values);
    }
}
