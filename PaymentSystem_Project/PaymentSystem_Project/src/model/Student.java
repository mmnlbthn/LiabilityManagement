package model;

import enums.ProgramType;
import java.util.LinkedHashMap;
import java.util.Map;

public class Student extends UniversityUser {

    private final String section;
    private final ProgramType program;

    // LinkedHashMap keeps liabilities in the order they were added.
    private final Map<String, Boolean> liabilitiesPaid;

    public Student(String id, String name, String section, ProgramType program) {
        super(id, name);
        this.section = section;
        this.program = program;
        this.liabilitiesPaid = new LinkedHashMap<>();
    }

    public String getSection() {
        return section;
    }

    public ProgramType getProgram() {
        return program;
    }

    public void addLiability(String liabilityName) {
        liabilitiesPaid.put(liabilityName, false);
    }

    public void markLiabilityPaid(String liabilityName) {
        if (liabilitiesPaid.containsKey(liabilityName)) {
            liabilitiesPaid.put(liabilityName, true);
        }
    }

    public boolean isLiabilityPaid(String liabilityName) {
        return liabilitiesPaid.getOrDefault(liabilityName, false);
    }

    public Map<String, Boolean> getLiabilities() {
        return liabilitiesPaid;
    }

    @Override
    public void displayRole() {
        System.out.println(
                "STUDENT | " + getID()
                + " | " + getName()
                + " | " + section
                + " | " + program
        );
    }

    public void display() {
        displayRole();
    }
}
