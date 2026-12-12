package com.github.pareronia.aoc;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

public class LongRangeInclusive extends RangeInclusive<Long> {

    private LongRangeInclusive(final Long minimum, final Long maximum) {
        super(minimum, maximum);
    }

    public static LongRangeInclusive between(final Long fromInclusive, final Long toInclusive) {
        return new LongRangeInclusive(fromInclusive, toInclusive);
    }

    public long size() {
        return this.getMaximum() - this.getMinimum() + 1;
    }

    @SuppressWarnings({"PMD.UseExplicitTypes", "PMD.LawOfDemeter"})
    public static List<LongRangeInclusive> mergeLongRanges(
            final Collection<LongRangeInclusive> ranges) {
        final var merged = new ArrayDeque<LongRangeInclusive>();
        final var sorted = new ArrayList<>(ranges);
        Collections.sort(
                sorted,
                (r1, r2) -> {
                    final int first = Long.compare(r1.getMinimum(), r2.getMinimum());
                    if (first == 0) {
                        return Long.compare(r1.getMaximum(), r2.getMaximum());
                    }
                    return first;
                });
        for (final var range : sorted) {
            if (merged.isEmpty()) {
                merged.addLast(range);
                continue;
            }
            final var last = merged.peekLast();
            if (range.isOverlappedBy(last)) {
                merged.removeLast();
                final Long newMaximum = Math.max(last.getMaximum(), range.getMaximum());
                merged.add(between(last.getMinimum(), newMaximum));
            } else {
                merged.addLast(range);
            }
        }
        return merged.stream().toList();
    }
}
