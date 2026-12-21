package com.ua.part_3_2;

@FunctionalInterface
interface TriFunction<T, V, U, R> {

    R apply(T t, V v, U u);
}