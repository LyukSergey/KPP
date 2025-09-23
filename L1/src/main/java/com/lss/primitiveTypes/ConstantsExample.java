package com.lss.primitiveTypes;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ConstantsExample {

    // Constants

    static final int NUMBER = 5;
    public static final List<String> NAMES = List.of("Ed", "Ann");
    public static final Map<String, Integer> AGES = Map.of("Ed", 35, "Ann", 32);
    // Not constants
    static String nonFinal = "non-final";
    final String nonStatic = "non-static";
    static final Set<String> mutableCollection = new HashSet<String>();

//    public ConstantsExample() {
//        nonStatic = "changed";
//    }

    /**
     * This is the main method which serves as the entry point for the program.
     * It demonstrates the use of constants and mutable/immutable collections
     * and variables in Java, showcasing behaviors like immutability, reassignment,
     * and mutable collection modifications.
     *
     * @param args command-line arguments passed to the program during execution
     */
    public static void main(String[] args) {
        // Constants
        System.out.println("NUMBER = " + NUMBER);
        System.out.println("NAMES = " + NAMES);
        System.out.println("AGES = " + AGES);
//        NAMES.add("John");
//        NAMES = new ArrayList<>();
//        AGES.put("John", 30);
        nonFinal = "changed";
        System.out.println("nonFinal = " + nonFinal);

        mutableCollection.add("John");
        System.out.println("mutableCollection = " + mutableCollection);
    }

}
