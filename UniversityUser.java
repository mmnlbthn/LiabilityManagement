package model;

// INHERITANCE: parent class for Student and Faculty
public abstract class UniversityUser {

    private final String id;
    private final String name;

    public UniversityUser(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getID() {
        return id;
    }

    public String getName() {
        return name;
    }

    // POLYMORPHISM: subclasses provide their own role display.
    public abstract void displayRole();
}
