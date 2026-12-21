package com.ua.part_1_1;

// Для кожної операції доводилося створювати окремий клас
class Addition implements Calculator {

    @Override
    public int calculate(int a, int b) {
        return a + b;
    }
}