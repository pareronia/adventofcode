package com.github.pareronia.aoc.graph;

import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Stream;

public final class AStar {

    public static <T> long distance(
            final T start,
            final Predicate<T> isEnd,
            final Function<T, Stream<T>> adjacent,
            final BiFunction<T, T, Long> cost,
            final BiFunction<T, T, Long> heuristic
    ) {
        final PriorityQueue<State<T>> q = new PriorityQueue<>();
        q.add(new State<>(start, 0, 0));
        final Map<T, Long> seen = new HashMap<>();
        seen.put(start, 0L);
        while (!q.isEmpty()) {
            final State<T> state = q.poll();
            if (isEnd.test(state.node)) {
                return state.cost;
            }
            if (state.cost > seen.get(state.node)) {
                continue;
            }
            adjacent.apply(state.node)
                .forEach(nxt -> {
                    final long nxt_cost = state.cost + cost.apply(state.node, nxt);
                    if (seen.getOrDefault(nxt, Long.MAX_VALUE) > nxt_cost) {
                        seen.put(nxt, nxt_cost);
                        final long h = heuristic.apply(state.node, nxt);
                        q.add(new State<>(nxt, nxt_cost, nxt_cost + h));
                    }
                });
        }
        throw new IllegalStateException("Unsolvable");
    }

    public record State<T>(T node, long cost, long h) implements Comparable<State<T>> {
    
        @Override
        public int compareTo(final State<T> other) {
            final int c = Long.compare(this.h, other.h);
            if (c == 0) {
                return Long.compare(this.cost, other.cost);
            }
            return c;
        }
    }
}
