package model;

import enums.ProgramType;
import java.util.ArrayList;
import java.util.List;

public class Program {

    private final ProgramType type;
    private final List<Liability> liabilities;

    public Program(ProgramType type) {
        this.type = type;
        this.liabilities = new ArrayList<>();
    }

    public ProgramType getType() {
        return type;
    }

    public void addLiability(Liability liability) {
        liabilities.add(liability);
    }

    public List<Liability> getLiabilities() {
        return liabilities;
    }

    public Liability findLiability(String name) {
        for (Liability liability : liabilities) {
            if (liability.getName().equalsIgnoreCase(name)) {
                return liability;
            }
        }
        return null;
    }

    public void displayLiabilities() {
        System.out.println("\n=== " + type + " LIABILITIES ===");

        for (int i = 0; i < liabilities.size(); i++) {
            Liability liability = liabilities.get(i);

            System.out.println(
                    "[" + (i + 1) + "] "
                    + liability.getName()
                    + " - ₱"
                    + liability.getAmount()
            );
        }
    }
}
