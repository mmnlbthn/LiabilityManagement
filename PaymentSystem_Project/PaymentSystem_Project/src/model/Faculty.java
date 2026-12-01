package model;

public class Faculty extends UniversityUser {

    public Faculty(String id, String name) {
        super(id, name);
    }

    @Override
    public void displayRole() {
        System.out.println("FACULTY | " + getName() + " | ID: " + getID());
    }
}
