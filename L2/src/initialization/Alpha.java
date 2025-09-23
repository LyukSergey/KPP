package initialization;

public class Alpha {

    public Alpha() {
        System.out.println("3 - Alpha constructor");
    }

    {
        System.out.println("2 - Alpha instance variables initialization block");
    }

    static {
        System.out.println("1 - Alpha class variables initialization block");
    }


}
