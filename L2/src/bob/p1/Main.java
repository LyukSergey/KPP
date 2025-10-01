package bob.p1;

import bob.Teacher;
import bob.User;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {

    public static void main(String[] args) {
//        SpongeBobHeroes spongeBob = new SpongeBobHeroes("SpongeBob");
//        System.out.println("--------------------");
//        SpongeBobHeroes pearl = new SpongeBobHeroes("Pearl");
//        System.out.println("--------------------");
//        SpongeBobHeroes plankton = new SpongeBobHeroes("Plankton");
//        System.out.println("--------------------");
//        SpongeBobHeroes mrKrab = new SpongeBobHeroes("Mr. Krabs");
//        System.out.println("--------------------");
//        SpongeBobHeroes patrick = new SpongeBobHeroes("Patrick");
//
//        System.out.println(plankton.getName() + " id : " + plankton.getId());
//        System.out.println("number of heroes : " + SpongeBobHeroes.getNumberOfHeroes());

        final User bob = new User("Bob", 30);
        System.out.println(bob);

        new Teacher("Alice", 28).showName();


    }
}