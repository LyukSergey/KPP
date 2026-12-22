package com.ua.part4_terminal.summarystatistics;

import java.util.LongSummaryStatistics;
import java.util.stream.LongStream;

/**
 * Частина 4. summaryStatistics() (тільки примітивні потоки) — зведена статистика:
 * count, sum, average, min, max.
 */
public class SummaryStatisticsExample {

    public static void main(String[] args) {
        LongSummaryStatistics stats = LongStream.range(2, 16)
                .summaryStatistics();

        System.out.format("  count: %d%n", stats.getCount());     // 14
        System.out.format("    sum: %d%n", stats.getSum());       // 119
        System.out.format("average: %.1f%n", stats.getAverage()); // 8,5
        System.out.format("    min: %d%n", stats.getMin());       // 2
        System.out.format("    max: %d%n", stats.getMax());       // 15
    }
}
