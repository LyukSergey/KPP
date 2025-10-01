package initialization;

public class Main {

    public static void main(String[] args) {
//        final Alpha alpha = new Alpha();
//        System.out.println("----------------");
//        final AlphaSub alphaSub = new AlphaSub();

        Gymnast gymnast = new Gymnast();
//        Singer singer = new Singer();
//        Dancer dancer = new Dancer();
//
//        final Class<? extends Gymnast> aClass = gymnast.getClass();
//        System.out.println("Gymnast:" + gymnast);
//        gymnast.equals(singer);

//        XFactor xFactor = new XFactor(0, gymnast, singer, dancer);
//        xFactor.surpriseUs();

        User user1 = new User("John", "Done");
        User user2 = new User("John", "Done1");
        System.out.println(user1.equals(null));

    }

}
