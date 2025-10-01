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

    public int calc(int a, int b) {
        return a + b;
    }
    public int calc(int a, int b, int c) {
        return calc(a, b) + c;
    }


}
