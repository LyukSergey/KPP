package com.lss.primitiveTypes;

public class PrimitiveTypes {

    public static void main(String[] args) {
        int big = 1234567890;
        float approx = big;
        // output: -46
        // thus indicating that information was lost during the conversion
        // from type int to type float because values of type float
        // are not precise to nine significant digits.
        System.out.println(big - (int) approx);
    }

}
