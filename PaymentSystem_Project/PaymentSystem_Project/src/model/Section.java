package model;

import java.util.ArrayList;
import java.util.List;

public class Section {

    private final String sectionName;
    private final List<Student> students;

    public Section(String sectionName) {
        this.sectionName = sectionName;
        this.students = new ArrayList<>();
    }

    public String getSectionName() {
        return sectionName;
    }

    public List<Student> getStudents() {
        return students;
    }

    public void addStudent(Student student) {
        students.add(student);
    }

    public Student findStudent(String id) {
        for (Student student : students) {
            if (student.getID().equalsIgnoreCase(id)) {
                return student;
            }
        }
        return null;
    }

    public void displayStudents() {
        System.out.println("\n=== " + sectionName + " ===");

        for (Student student : students) {
            student.display();
        }
    }
}
