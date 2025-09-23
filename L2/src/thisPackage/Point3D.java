package thisPackage;

public class Point3D extends Point {

    int z;
    public Point3D() {
        super(); // implicit call is unnecessary
        this.z = -1;// Point know nothing about z
    }
    public Point3D(int x, int y, int z) {
        super(x, y);// x&y initialization is Point responsibility
        this.z = z;// Point know nothing about z
        this.x = x; //we can do this, but it`ll be unnecessary
    }

}
