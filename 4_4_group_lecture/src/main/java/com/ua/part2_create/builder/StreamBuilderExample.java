package com.ua.part2_create.builder;

import java.util.stream.Stream;

/**
 * Частина 2. Stream.builder() — покрокове конструювання потоку через add() + build().
 */
public class StreamBuilderExample {

    public static void main(String[] args) {
        Stream.Builder<String> builder = Stream.builder();
        builder.add("Duncan Macleod")
                .add("Renegade")
                .add("Chuck Norris");

        Stream<String> stream = builder.build();
        stream.forEach(System.out::println);
    }
}
