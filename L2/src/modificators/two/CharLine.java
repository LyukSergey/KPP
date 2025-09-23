package modificators.two;

import modificators.one.Alpha;

public class CharLine {

    //only public field is accessible from another package
    public void testVisibility(Alpha alpha) {
        alpha.publicField = 1;
    }

}
