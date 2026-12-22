package com.ua.part4_terminal.find;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

/**
 * Частина 4. findFirst() & findAny() — повертають Optional з першим / будь-яким
 * елементом. У паралельному режимі findAny() може повернути будь-який і швидше.
 */
public class FindFirstAnyExample {

    public static void main(String[] args) {
        // Example 1: послідовно vs паралельно
        int anySeq = IntStream.range(4, 65536).findAny().getAsInt();
        int firstSeq = IntStream.range(4, 65536).findFirst().getAsInt();
        int anyParallel = IntStream.range(4, 65536).parallel().findAny().getAsInt();
        int firstParallel = IntStream.range(4, 65536).parallel().findFirst().getAsInt();

        System.out.println("anySeq: " + anySeq);               // 4
        System.out.println("firstSeq: " + firstSeq);           // 4
        System.out.println("anyParallel: " + anyParallel);     // будь-яке, напр. 32770
        System.out.println("firstParallel: " + firstParallel); // 4

        System.out.println("---");

        // Example 2
        List<Integer> list = new ArrayList<>(Arrays.asList(1, 2, 3, 4, 5));
        Optional<Integer> ans = list.stream().findFirst();
        ans.ifPresent(value -> System.out.println("First Value: " + value)); // 1

        Optional<Integer> ans2 = list.stream().findAny();
        ans2.ifPresent(value -> System.out.println("Any Value: " + value));  // 1
    }
}
