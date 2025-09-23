package newPackage;

public class Main {

    public static void main(String[] args) {
        final Point point = new Point(1, 2);
        System.out.println("point = " + point);
        System.out.println("------------------------");

        final Rectangle rectangle = new Rectangle();
        System.out.println("rectangle = " + rectangle);
        System.out.println("------------------------");

        Rectangle rectangle1 = new Rectangle(point);
        System.out.println("rectangle = " + rectangle1);
        System.out.println("------------------------");

        final Rectangle rectangle2 = new Rectangle(new Point(5, 5), 10, 20);
        System.out.println("rectangle2 = " + rectangle2);
        rectangle2.move(100, 200);
        System.out.println("rectangle2 after move = " + rectangle2);
    }

}
