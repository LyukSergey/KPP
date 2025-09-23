package modificators.two;

import modificators.one.Alpha;

public class AlphaSub extends Alpha {

    // protected and public fields are accessible in subclass even if it is in another package
    public AlphaSub() {
        this.protectedField = 1;
        this.publicField = 1;
    }
}
