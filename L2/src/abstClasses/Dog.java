package abstClasses;

public class Dog implements Comparable<Dog> {

    private String name;

    public Dog(String name) {
        this.name = name;
    }

    public String getName() {
        return this.name;
    }

    @Override
    public int compareTo(Dog dog) {
        System.out.println("Comparing " + this.name + " with " + dog.getName());
        System.out.println("Value this = " + Character.valueOf(this.name.charAt(0)));
        System.out.println("Value dog = " + Character.valueOf(dog.getName().charAt(0)));
        System.out.println("Result: " + dog.getName().compareTo(this.name));
        return this.name.compareTo(dog.getName());
    }

    @Override
    public String toString() {
        return "Dog{name='" + name + "'}";
    }
}
