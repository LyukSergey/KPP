package com.lss.casting;

public class ObjectCasting {

    public static void main(String[] args) {
        Animal animal = new Dog();// Upcasting (implicit)
        animal.eat();

        Dog dog = (Dog) animal;// Downcasting (explicit)
        dog.bark();
        dog.eat();

        int i = 0;
        i += 10D;
        System.out.println(i);
    }

}


class Animal {

    public void eat() {
        System.out.println("Animal is eating");
    }

}

class Dog extends Animal {

    public void bark() {
        System.out.println("Dog is barking");
    }

}

