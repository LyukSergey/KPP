package modificators.one;

public class Bravo {

    // only public and package-private fields are accessible within the same package
    void testVisibility(Alpha alpha) {
     alpha.packagePrivateField = 1;
    }
}
