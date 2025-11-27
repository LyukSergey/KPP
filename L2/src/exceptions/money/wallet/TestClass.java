package exceptions.money.wallet;

import java.io.FileNotFoundException;
import java.io.FileReader;

public class TestClass {

    public void m(int a, int b) {
        try {
            System.out.println("a/b = " + (a / b));
        } catch (Exception e) {
            System.out.println("Exception caught: " + e.getMessage());
            throw new RuntimeException(e);
        }finally {

        }
    }

}
