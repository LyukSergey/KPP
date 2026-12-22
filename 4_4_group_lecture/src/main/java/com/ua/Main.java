package com.ua;

/**
 * Точка входу-довідник. Кожен приклад лекції "Stream API" винесено в окремий пакет
 * з власним класом та методом main(). Запускайте потрібний приклад напряму.
 *
 * Частина 1 (вступ):
 *   com.ua.part1_intro.PipelineExample
 *   com.ua.part1_intro.Java7VsStreamExample
 *
 * Частина 2 (створення потоків):
 *   com.ua.part2_create.empty.StreamEmptyExample
 *   com.ua.part2_create.builder.StreamBuilderExample
 *   com.ua.part2_create.of.StreamOfExample
 *   com.ua.part2_create.arrays.ArraysStreamExample
 *   com.ua.part2_create.concat.StreamConcatExample
 *   com.ua.part2_create.generate.StreamGenerateExample
 *   com.ua.part2_create.iterate.StreamIterateExample
 *
 * Частина 3 (проміжні операції):
 *   com.ua.part3_intermediate.filter.FilterExample
 *   com.ua.part3_intermediate.map.MapExample
 *   com.ua.part3_intermediate.sorted.SortedExample
 *   com.ua.part3_intermediate.distinct.DistinctExample
 *   com.ua.part3_intermediate.peek.PeekExample
 *   com.ua.part3_intermediate.limit.LimitExample
 *   com.ua.part3_intermediate.takewhile.TakeWhileExample
 *   com.ua.part3_intermediate.skip.SkipExample
 *   com.ua.part3_intermediate.dropwhile.DropWhileExample
 *
 * Частина 4 (термінальні операції):
 *   com.ua.part4_terminal.foreach.ForEachExample
 *   com.ua.part4_terminal.foreachordered.ForEachOrderedExample
 *   com.ua.part4_terminal.count.CountExample
 *   com.ua.part4_terminal.reduce.ReduceExample
 *   com.ua.part4_terminal.toarray.ToArrayExample
 *   com.ua.part4_terminal.minmax.MinMaxExample
 *   com.ua.part4_terminal.find.FindFirstAnyExample
 *   com.ua.part4_terminal.allmatch.AllMatchExample
 *   com.ua.part4_terminal.average.AverageExample
 *   com.ua.part4_terminal.sum.SumExample
 *   com.ua.part4_terminal.summarystatistics.SummaryStatisticsExample
 *
 * Частина 5 (підсумок):
 *   com.ua.part5_summary.SummaryExample
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("Запустіть конкретний приклад Stream API з відповідного пакета com.ua.partN_*.");
        System.out.println("Перелік усіх прикладів дивіться у Javadoc класу Main.");
    }
}
