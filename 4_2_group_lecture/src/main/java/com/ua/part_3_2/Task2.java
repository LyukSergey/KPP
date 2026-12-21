package com.ua.part_3_2;

public class Task2 {

    public static void main(String[] args) {
        Cube cube = new Cube(10, 20, 30);

        TriFunction<Integer, Integer, Integer, Integer> calculateVolume =
                (h, w, l) -> h * w * l;

        int volume = calculateVolume.apply(
                cube.getHeight(),
                cube.getWidth(),
                cube.getLength()
        );

        System.out.println("Cube volume = " + volume); // 6000
    }
}

