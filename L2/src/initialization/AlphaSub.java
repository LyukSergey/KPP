package initialization;

public class AlphaSub extends Alpha {

    public AlphaSub() {
        System.out.println("3 sub - AlphaSub constructor");
    }

    {
        System.out.println("2 sub - AlphaSub instance variables initialization block");
    }

    static {
        System.out.println("1 sub - AlphaSub class variables initialization block");
    }

}
