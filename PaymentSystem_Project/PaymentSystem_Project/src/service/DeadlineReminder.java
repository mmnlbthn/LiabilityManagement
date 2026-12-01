package service;

import java.util.Date;
import model.Liability;
import model.Program;

public class DeadlineReminder {

    private static final long MILLIS_PER_DAY = 1000L * 60 * 60 * 24;

    // Prints a reminder for every unpaid-deadline that is due in 3 days or less.
    public static void checkDeadline(Program program) {

        Date currentDate = new Date();

        for (Liability liability : program.getLiabilities()) {

            if (liability.getDeadline() == null) {
                continue;
            }

            long difference = liability.getDeadline().getTime() - currentDate.getTime();

            if (difference < 0) {
                continue; // already past the deadline
            }

            long days = difference / MILLIS_PER_DAY;

            if (days <= 3) {
                System.out.println("\n[EMAIL REMINDER]");
                System.out.println("Liability: " + liability.getName());
                System.out.println("Deadline is in " + days + " day(s).");
                System.out.println("Reminder Email Sent.");
            }
        }
    }
}
