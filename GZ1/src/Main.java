import java.util.Scanner;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {

    final static int NON_MAGIC = 5;

    public static void main(String[] args) {
        int[] numbers = input();// get the returned array
        printArr(numbers);// and pass it to output
    }

    static int[] input() {// this method has to return int[]
        Scanner input = new Scanner(System.in);
        int[] numbers = new int[NON_MAGIC];
        System.out.println("Please enter " + NON_MAGIC + " numbers ");
        for (int i = 0; i < numbers.length; i++) {
            numbers[i] = input.nextInt();
        }
        return numbers;// return array here
    }

    static void printArr(int[] numbers) {
        for (int i = 0; i < numbers.length; i++) {
            System.out.print(numbers[i] + " ");
        }
    }

}