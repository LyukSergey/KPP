package initialization;

public class User extends Object {

    private String name;
    private String surname;
    private int age;

    public User(String name, String surname) {
        this.name = name;
        this.surname = surname;
    }

    @Override
    public boolean equals(Object obj) {
        System.out.println("this: " + this);
        System.out.println("obj: " + obj);

        if (this == obj) {
            return true;
        }
//        if (obj == null) {
//            return false;
//        }
        if (this.getClass() != obj.getClass()) {
            return false;
        }
        User other = (User) obj;
        if (this.name.equals(other.name) && this.surname.equals(other.surname) && this.age == other.age) {
            return true;
        }
        return false;
    }

    @Override
    public int hashCode() {
        int result = 17;
        result = 31 * result + (name == null ? 0 : name.hashCode());
        result = 31 * result + (surname == null ? 0 : surname.hashCode());
        result = 31 * result + age;
        return result;
    }
}
