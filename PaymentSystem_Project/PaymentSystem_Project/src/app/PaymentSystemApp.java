package app;

import java.util.Scanner;
import model.Student;
import service.PaymentSystem;

public class PaymentSystemApp {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        PaymentSystem system = new PaymentSystem(scanner);

        boolean running = true;

        System.out.println("\n=========================================");
        System.out.println(" UNIVERSITY MEMBERSHIP PAYMENT SYSTEM");
        System.out.println("=========================================");

        while (running) {

            System.out.println("\n========== MAIN MENU ==========");
            System.out.println("1. Student Login");
            System.out.println("2. Faculty Login");
            System.out.println("3. Exit");
            System.out.print("Enter Choice: ");

            int choice;

            try {
                choice = Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                choice = -1;
            }

            switch (choice) {

                /* STUDENT LOGIN */
                case 1:
                    System.out.print("\nEnter Student ID: ");
                    String studentID = scanner.nextLine().trim();

                    Student student = system.findStudent(studentID);

                    if (student == null) {
                        System.out.println("Student not found.");
                        break;
                    }

                    system.studentDashboard(student);
                    break;

                /* FACULTY LOGIN */
                case 2:
                    system.facultyMenu();
                    break;

                /* EXIT */
                case 3:
                    running = false;
                    System.out.println("\nThank you for using the system.");
                    break;

                default:
                    System.out.println("Invalid Choice.");
            }
        }

        scanner.close();
    }
}
