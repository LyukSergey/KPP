package abstClasses;

import pacPrivate.InetfaceTest;

public class Rectangle extends Shape implements InetfaceTest {

    private int width = InetfaceTest.CONST;
    private int height;


    public Rectangle(int width, int height) {
        this.width = width;
        this.height = height;
        System.out.println("Rectangle = " + a);
    }

    public double getArea() {
        return width * height;
    }

    public double per() {
        return 2 * (width + height);
    }

    @Override
    public void test() {
        System.out.println("Implemented test method from InetfaceTest");
    }
}
