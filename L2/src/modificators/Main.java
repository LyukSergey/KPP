package modificators;

import modificators.one.Alpha;
import modificators.one.Bravo;

public class Main {

    public static void main(String[] args) {
        Alpha alpha = new Alpha();
        alpha.publicField = 1; // accessible
//        alpha.protectedField = 1;
//        alpha.packagePrivateField = 1;
//         alpha.privateField = 1; // not accessible

        Bravo bravo = new Bravo();
        //bravo.testVisibility(alpha);

        modificators.two.CharLine charLine = new modificators.two.CharLine();
        charLine.testVisibility(alpha);

        final Alpha alpha1 = new Alpha();
        alpha1.publicField = 2;
        final Alpha alpha2 = new Alpha();
        alpha2.publicField = 2;
        alpha2.testVisibility(alpha1);
        System.out.println(alpha2);

    }

}
