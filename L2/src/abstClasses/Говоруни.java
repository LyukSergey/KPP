package abstClasses;

public interface Говоруни {
    public static final int A = 5;

    void say();

    default void say2() {
       say4();
    }

    static void say3() {
        System.out.println("Hello from static method");
    }

    private void say4() {
        System.out.println("Hello from private method");
    }

    public class A {
        public A() {
            System.out.println("A");
        }
    }

}
