package bob;

public class Teacher extends User {

    public Teacher(String name, int age) {
        super(name, age);
    }

    public void showName(){
        System.out.println(age + " is teaching");
    }
}
