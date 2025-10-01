package bob;

public class Student extends User{

    private User user;

    public Student(String name, int age) {
        super(name, age);
    }

    public void m() {
        System.out.println(user.name);
    }





}
