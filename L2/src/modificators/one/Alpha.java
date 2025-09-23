package modificators.one;

public class Alpha {

    public int publicField;
    protected int protectedField;
    int packagePrivateField; // package-private
    private int privateField;

    // All fields are accessible within the same class
    public void testVisibility(Alpha alpha) {
        alpha.publicField = 1;
        alpha.protectedField = 1;
        alpha.packagePrivateField = 1;
        alpha.privateField = 5; // not accessible
    }

    @Override
    public String toString() {
        return "Alpha{" +
                "publicField=" + publicField +
                ", protectedField=" + protectedField +
                ", packagePrivateField=" + packagePrivateField +
                ", privateField=" + privateField +
                '}';
    }
}
