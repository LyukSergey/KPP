package exceptions;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

public final class Main {

    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(new File("/L2/src/exceptions/File.txt"))) {
            while (scanner.hasNext()) {
                System.out.println(scanner.nextLine());
            }
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        } catch (Exception e) {
            throw new MyCustomException("Something went wrong");
        } finally {
            System.out.println("Finally block executed");
        }


    }
}
