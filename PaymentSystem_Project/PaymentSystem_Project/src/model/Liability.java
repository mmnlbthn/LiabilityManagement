package model;

import java.util.Date;

public class Liability {

    private final String name;
    private final double amount;
    private final Date deadline;

    public Liability(String name, double amount) {
        this(name, amount, null);
    }

    public Liability(String name, double amount, Date deadline) {
        this.name = name;
        this.amount = amount;
        this.deadline = deadline;
    }

    public String getName() {
        return name;
    }

    public double getAmount() {
        return amount;
    }

    public Date getDeadline() {
        return deadline;
    }

    @Override
    public String toString() {
        return name + " - ₱" + amount;
    }
}
