package thisPackage;

public class Main {

    public static void main(String[] args) {
        Point point1 = new Point3D();
        System.out.println("x = " + point1.x); // -1
        System.out.println("y = " + point1.y); // -1
        System.out.println("z = " + ((Point3D) point1).z); // -1

        Point point2 = new Point3D(1, 2, 3);
        System.out.println("x = " + point2.x); // 1
        System.out.println("y = " + point2.y); // 2
        System.out.println("z = " + ((Point3D) point2).z); // 3

    }
}
