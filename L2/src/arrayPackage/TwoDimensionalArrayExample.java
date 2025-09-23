package arrayPackage;

import java.util.Arrays;

public class TwoDimensionalArrayExample {

    public static void main(String[] args) {

        int[][] matrix = {
                {1, 2, 3, 4},   // 0-й рядок
                {5, 6, 7, 8},   // 1-й рядок
                {9, 10, 11, 12} // 2-й рядок
        };

        System.out.println("--- Матриця, ініціалізована одразу ---");
        print2DArray(matrix);

        int rows = 2;
        int columns = 3;
        String[][] ticTacToeBoard = new String[rows][columns];

        // Заповнюємо "ігрове поле"
        ticTacToeBoard[0][0] = "X";
        ticTacToeBoard[0][1] = "O";
        ticTacToeBoard[0][2] = "X";
        ticTacToeBoard[1][0] = "O";
        ticTacToeBoard[1][1] = "X";
        ticTacToeBoard[1][2] = "O";

        System.out.println("\n--- Ігрове поле \"Хрестики-нулики\" ---");
        print2DStringArray(ticTacToeBoard);

    }

    public static void print2DArray(int[][] array2D) {
        for (int[] row : array2D) {
            System.out.println(Arrays.toString(row));
        }
    }

    public static void print2DStringArray(String[][] array2D) {
        for (String[] row : array2D) {
            System.out.println(Arrays.toString(row));
        }
    }
}
