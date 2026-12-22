package com.ua.part2_create.generate;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Частина 2. Stream.generate() — безкінечний потік зі значеннями від Supplier.
 * Обов'язково обмежуємо через limit().
 */
public class StreamGenerateExample {

    public static void main(String[] args) {
        List<UUID> uuids = Stream.generate(UUID::randomUUID)
                .limit(3)
                .collect(Collectors.toList());
        uuids.forEach(System.out::println);
    }
}
