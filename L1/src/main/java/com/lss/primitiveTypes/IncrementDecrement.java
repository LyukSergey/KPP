package com.lss.primitiveTypes;

public class IncrementDecrement {

    public static void main(String[] args) {
        int x = 5;
        x = x++; // небезпечний код!
        // x залишиться 5, тому що:
        // 1. Зберігається початкове значення x (5)
        // 2. x збільшується до 6
        // 3. Початкове значення (5) присвоюється назад до x
//        System.out.println(x); // Output: 5
//
//        incrementDecrement();

//        int a = 4;
//        System.out.println("before a = " + a);
//        method1(a);
//        System.out.println("after a = " + a);

        A a1 = new A();
        System.out.println("before = " + a1);
        method2(a1);
        System.out.println("after = " + a1);

//        printGrade(80);


    }

    public static void incrementDecrement() {
        int i = 5;
        int result = ++i + i++ + --i + i--;
        // Розберемо покроково:
        // 1. ++i -> i стає 6, result = 6
        // 2. i++ -> використовується 6, потім i стає 7, result = 12
        // 3. --i -> i стає 6, result = 18
        // 4. i-- -> використовується 6, потім i стає 5, result = 24
        System.out.println("i = " + i);        // виведе: i = 5
        System.out.println("result = " + result); // виведе: result = 24

    }

    public static void method1(int x) {
        x = x + 1;
        System.out.println(x);
    }

    public static void method2(A a) {
        a = new A();
        System.out.println("inside = " + a);
    }

    public static void printGrade(int marks, int b, int... v) {
        for (int i : v) {

        }
        if (marks >= 90) {
            System.out.println("Grade:A");
        } else if (marks >= 80) {
            System.out.println("Grade:B");
        } else {
            System.out.println("Bad marks");
        }

    }


}


class A {

    int a;

    public int getA() {
        return a;
    }

    public void setA(int a) {
        this.a = a;
    }
}