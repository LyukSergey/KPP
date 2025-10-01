package bob.p1;

import bob.User;

public class Child extends User {

    public Child(String name, int age) {
        super(name, age);
    }

    public void showName(){
        System.out.println(age + " is learning");
    }
}
