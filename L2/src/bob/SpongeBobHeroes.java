package bob;

public class SpongeBobHeroes {

    private final String name;
    private final int id;
    private static int numberOfHeroes = 0;

    public SpongeBobHeroes(String name) {
        this.name = name;
        //"Спочатку ЗМІНИ, потім ВИКОРИСТОВУЙ"
        this.id = ++numberOfHeroes;
        System.out.println("Number of heroes = " + numberOfHeroes);
        System.out.println("Hero created: " + name + " with ID: " + id);

    }

    public String getName() {
        return name;
    }

    public int getId() {
        return id;
    }

    public static int getNumberOfHeroes() {
        return numberOfHeroes;
    }

}
