import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

// ==================== ENUMS ====================
enum PaymentStatus {
    PENDING,
    APPROVED,
    REJECTED
}

// ==================== STUDENT CLASS ====================
class Student {
    private final String name;
    private final String id;
    private final String section;
    private boolean hasPaid;

    public Student(String name, String id, String section) {
        this(name, id, section, false);
    }

    public Student(String name, String id, String section, boolean hasPaid) {
        this.name = name;
        this.id = id;
        this.section = section;
        this.hasPaid = hasPaid;
    }

    public String getName() { return name; }
    public String getID() { return id; }
    public String getSection() { return section; }
    public boolean getPaymentStatus() { return hasPaid; }

    public void setPaymentStatus(boolean status) { this.hasPaid = status; }

    public void display() {
        System.out.println("ID: " + id + " | Name: " + name + " | Section: " + section
                + " | Status: " + (hasPaid ? "PAID" : "NOT PAID"));
    }
}

// ==================== PAYMENT RECORD CLASS ====================
class PaymentRecord {
    private final String studentID;
    private final double amount;
    private final String transactionID;
    private final String receiptNumber;
    private final String receiptImagePath;
    private final Date submissionDate;
    private PaymentStatus status;
    private String remarks;

    public PaymentRecord(String studentID, double amount, String transactionID,
                         String receiptNumber, String imagePath) {
        this.studentID = studentID;
        this.amount = amount;
        this.transactionID = transactionID;
        this.receiptNumber = receiptNumber;
        this.receiptImagePath = imagePath == null ? "" : imagePath;
        this.status = PaymentStatus.PENDING;
        this.remarks = "";
        this.submissionDate = new Date();
    }

    public String getStudentID() { return studentID; }
    public double getAmount() { return amount; }
    public String getTransactionID() { return transactionID; }
    public String getReceiptNumber() { return receiptNumber; }
    public String getImagePath() { return receiptImagePath; }
    public Date getSubmissionDate() { return submissionDate; }
    public PaymentStatus getStatus() { return status; }
    public String getRemarks() { return remarks; }

    public void setStatus(PaymentStatus newStatus) { this.status = newStatus; }
    public void setRemarks(String newRemarks) { this.remarks = newRemarks; }

    public void display() {
        System.out.println("\n--- Payment Record ---");
        System.out.println("Student ID: " + studentID);
        System.out.printf("Amount: %.2f%n", amount);
        System.out.println("Transaction ID: " + transactionID);
        System.out.println("Receipt Number: " + receiptNumber);
        if (!receiptImagePath.isEmpty()) {
            System.out.println("Receipt Image: " + receiptImagePath);
        }
        System.out.println("Submitted: " + submissionDate);
        System.out.println("Status: " + status);
        if (!remarks.isEmpty()) {
            System.out.println("Remarks: " + remarks);
        }
        System.out.println("---------------------");
    }
}

// ==================== SECTION CLASS ====================
class Section {
    private final String sectionName;
    private final List<Student> allStudents = new ArrayList<>();
    private final List<Student> notPaidList = new ArrayList<>();
    private final List<Student> paidList = new ArrayList<>();

    public Section(String name) {
        this.sectionName = name;
    }

    public void addStudent(Student student) {
        allStudents.add(student);
        if (!student.getPaymentStatus()) {
            notPaidList.add(student);
        } else {
            paidList.add(student);
        }
    }

    public void moveStudentToPaid(String studentID) {
        Student student = findStudent(studentID);
        if (student != null && !student.getPaymentStatus()) {
            student.setPaymentStatus(true);
            notPaidList.remove(student);
            paidList.add(student);
        }
    }

    public String getSectionName() { return sectionName; }
    public List<Student> getNotPaidList() { return notPaidList; }
    public List<Student> getPaidList() { return paidList; }
    public List<Student> getAllStudents() { return allStudents; }

    public Student findStudent(String studentID) {
        for (Student student : allStudents) {
            if (student.getID().equals(studentID)) {
                return student;
            }
        }
        return null;
    }

    public void displayAllStudents() {
        System.out.println("\n=== All Students in " + sectionName + " ===");
        if (allStudents.isEmpty()) {
            System.out.println("No students in this section.");
            return;
        }
        for (Student student : allStudents) {
            student.display();
        }
    }

    public void displayNotPaidStudents() {
        System.out.println("\n=== Students Who Haven't Paid in " + sectionName + " ===");
        if (notPaidList.isEmpty()) {
            System.out.println("All students have paid! \u2713");
            return;
        }
        for (Student student : notPaidList) {
            student.display();
        }
    }

    public void displayPaidStudents() {
        System.out.println("\n=== Students Who Have Paid in " + sectionName + " ===");
        if (paidList.isEmpty()) {
            System.out.println("No students have paid yet.");
            return;
        }
        for (Student student : paidList) {
            student.display();
        }
    }

    public void displaySummary() {
        System.out.println("\n=== Section Summary: " + sectionName + " ===");
        System.out.println("Total Students: " + allStudents.size());
        System.out.println("Paid: " + paidList.size());
        System.out.println("Not Paid: " + notPaidList.size());
        int completion = allStudents.size() > 0
                ? (paidList.size() * 100) / allStudents.size() : 0;
        System.out.println("Completion: " + completion + "%");
    }
}

// ==================== PAYMENT SYSTEM CLASS ====================
class PaymentSystem {
    private final List<Section> sections = new ArrayList<>();
    private final List<PaymentRecord> pendingPayments = new ArrayList<>();
    private final Map<String, List<PaymentRecord>> studentPaymentHistory = new HashMap<>();
    private final Scanner scanner;

    public PaymentSystem(Scanner scanner) {
        this.scanner = scanner;
    }

    public void initializeSystem() {
        String[] sectionNames = {"CS-A", "CS-B", "IT-A", "IT-B", "SE-A"};
        for (String name : sectionNames) {
            sections.add(new Section(name));
        }

        int studentCount = 0;
        for (String sectName : sectionNames) {
            Section sect = findSection(sectName);
            for (int i = 1; i <= 5; i++) { // Change 5 to 30 for full system
                studentCount++;
                String id = "STU" + (1000 + studentCount);
                String name = "Student " + studentCount;
                sect.addStudent(new Student(name, id, sectName));
            }
        }

        System.out.println("System initialized with 5 sections and sample students.");
    }

    public void studentSubmitPayment(String studentID, double amount,
                                     String transactionID, String receiptNumber,
                                     String imagePath) {
        PaymentRecord record = new PaymentRecord(studentID, amount, transactionID,
                receiptNumber, imagePath);
        pendingPayments.add(record);
        studentPaymentHistory.computeIfAbsent(studentID, k -> new ArrayList<>()).add(record);

        System.out.println("\n\u2713 Payment submitted successfully!");
        System.out.println("Receipt Number: " + receiptNumber);
        System.out.printf("Amount: %.2f%n", amount);
        System.out.println("Status: PENDING (Awaiting faculty verification)");
    }

    public void viewStudentPaymentHistory(String studentID) {
        List<PaymentRecord> history = studentPaymentHistory.get(studentID);
        if (history == null || history.isEmpty()) {
            System.out.println("\nNo payment records found for student " + studentID);
            return;
        }

        System.out.println("\n=== Payment History for Student " + studentID + " ===");
        for (PaymentRecord record : history) {
            record.display();
        }
    }

    public void viewPendingPayments() {
        if (pendingPayments.isEmpty()) {
            System.out.println("\nNo pending payments.");
            return;
        }

        System.out.println("\n=== Pending Payments ===");
        for (int i = 0; i < pendingPayments.size(); i++) {
            System.out.print("\n[" + i + "] ");
            pendingPayments.get(i).display();
        }
    }

    public void approvePayment(int paymentIndex) {
        if (paymentIndex < 0 || paymentIndex >= pendingPayments.size()) {
            System.out.println("Invalid payment index!");
            return;
        }

        PaymentRecord record = pendingPayments.get(paymentIndex);
        String studentID = record.getStudentID();

        boolean found = false;
        for (Section section : sections) {
            if (section.findStudent(studentID) != null) {
                section.moveStudentToPaid(studentID);
                found = true;
                break;
            }
        }

        if (found) {
            record.setStatus(PaymentStatus.APPROVED);
            System.out.println("\n\u2713 Payment APPROVED!");
            System.out.println("Student " + studentID + " has been moved to paid list.");
        } else {
            System.out.println("Student not found in any section!");
        }
    }

    public void rejectPayment(int paymentIndex, String reason) {
        if (paymentIndex < 0 || paymentIndex >= pendingPayments.size()) {
            System.out.println("Invalid payment index!");
            return;
        }

        PaymentRecord record = pendingPayments.get(paymentIndex);
        record.setStatus(PaymentStatus.REJECTED);
        record.setRemarks(reason);
        System.out.println("\n\u2717 Payment REJECTED!");
        System.out.println("Reason: " + reason);
        System.out.println("Student " + record.getStudentID() + " notified.");
    }

    public void viewSectionStudent(int sectionIndex) {
        if (sectionIndex < 0 || sectionIndex >= sections.size()) {
            System.out.println("Invalid section index!");
            return;
        }

        Section sect = sections.get(sectionIndex);
        System.out.println("\n=== Manage Section: " + sect.getSectionName() + " ===");
        System.out.println("1. View all students");
        System.out.println("2. View students who haven't paid");
        System.out.println("3. View students who have paid");
        System.out.println("4. View section summary");
        System.out.print("Enter choice: ");

        int choice = readInt();

        switch (choice) {
            case 1: sect.displayAllStudents(); break;
            case 2: sect.displayNotPaidStudents(); break;
            case 3: sect.displayPaidStudents(); break;
            case 4: sect.displaySummary(); break;
            default: System.out.println("Invalid choice!");
        }
    }

    public Section findSection(String sectionName) {
        for (Section section : sections) {
            if (section.getSectionName().equals(sectionName)) {
                return section;
            }
        }
        return null;
    }

    public void displayAllSections() {
        System.out.println("\n=== Available Sections ===");
        for (int i = 0; i < sections.size(); i++) {
            System.out.println("[" + i + "] " + sections.get(i).getSectionName());
        }
    }

    public void displaySystemStatistics() {
        System.out.println("\n=== System Statistics ===");
        int totalStudents = 0;
        int totalPaid = 0;

        for (Section section : sections) {
            totalStudents += section.getAllStudents().size();
            totalPaid += section.getPaidList().size();
        }

        System.out.println("Total Students: " + totalStudents);
        System.out.println("Total Paid: " + totalPaid);
        System.out.println("Total Pending: " + (totalStudents - totalPaid));
        System.out.println("Pending Payment Records: " + pendingPayments.size());
        if (totalStudents > 0) {
            System.out.println("Overall Completion: " + (totalPaid * 100) / totalStudents + "%");
        }
    }

    // Reads a line and parses it as an int; returns -1 on invalid input.
    private int readInt() {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}

// ==================== MAIN CLASS ====================
public class PaymentSystemApp {
    private static final Scanner scanner = new Scanner(System.in);
    private static final String LINE = "-".repeat(60);

    private static int readInt() {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static double readDouble() {
        try {
            return Double.parseDouble(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    // ==================== MENU FUNCTIONS ====================
    static void studentMenu(PaymentSystem system, String studentID) {
        boolean loggedIn = true;

        System.out.println("\n" + LINE);
        System.out.println("STUDENT MENU - Welcome " + studentID);
        System.out.println(LINE);

        while (loggedIn) {
            System.out.println("\n1. Submit Payment");
            System.out.println("2. View Payment History");
            System.out.println("3. Back to Main Menu");
            System.out.print("Enter your choice: ");
            int choice = readInt();

            switch (choice) {
                case 1: {
                    System.out.println("\n=== Submit Payment ===");
                    System.out.print("Enter payment amount: ");
                    double amount = readDouble();
                    if (amount <= 0) {
                        System.out.println("Invalid amount!");
                        break;
                    }

                    System.out.print("Enter transaction ID: ");
                    String transactionID = scanner.nextLine();

                    System.out.print("Enter receipt number: ");
                    String receiptNumber = scanner.nextLine();

                    System.out.print("Enter receipt image path (leave empty if none): ");
                    String imagePath = scanner.nextLine();

                    system.studentSubmitPayment(studentID, amount, transactionID,
                            receiptNumber, imagePath);
                    break;
                }
                case 2:
                    system.viewStudentPaymentHistory(studentID);
                    break;
                case 3:
                    loggedIn = false;
                    System.out.println("\nLogging out... Returning to main menu.");
                    break;
                default:
                    System.out.println("Invalid choice! Please try again.");
            }
        }
    }

    static void facultyMenu(PaymentSystem system) {
        boolean loggedIn = true;

        System.out.println("\n" + LINE);
        System.out.println("FACULTY LOGIN");
        System.out.println(LINE);
        System.out.print("\nEnter faculty password: ");
        String password = scanner.nextLine();

        if (!password.equals("faculty123")) {
            System.out.println("Invalid password! Access denied.");
            return;
        }

        System.out.println("\nLogin successful!");
        System.out.println(LINE);
        System.out.println("FACULTY MENU");
        System.out.println(LINE);

        while (loggedIn) {
            System.out.println("\n1. View Pending Payments");
            System.out.println("2. Approve Payment");
            System.out.println("3. Reject Payment");
            System.out.println("4. View Section Students");
            System.out.println("5. View Section Summary");
            System.out.println("6. Back to Main Menu");
            System.out.print("Enter your choice: ");
            int choice = readInt();

            switch (choice) {
                case 1:
                    system.viewPendingPayments();
                    break;
                case 2: {
                    system.viewPendingPayments();
                    System.out.print("\nEnter payment index to approve: ");
                    system.approvePayment(readInt());
                    break;
                }
                case 3: {
                    system.viewPendingPayments();
                    System.out.print("\nEnter payment index to reject: ");
                    int index = readInt();
                    System.out.print("Enter rejection reason: ");
                    String reason = scanner.nextLine();
                    system.rejectPayment(index, reason);
                    break;
                }
                case 4:
                case 5: {
                    system.displayAllSections();
                    System.out.print("\nEnter section index: ");
                    system.viewSectionStudent(readInt());
                    break;
                }
                case 6:
                    loggedIn = false;
                    System.out.println("\nLogging out... Returning to main menu.");
                    break;
                default:
                    System.out.println("Invalid choice! Please try again.");
            }
        }
    }

    static void mainMenu(PaymentSystem system) {
        int mainChoice;
        do {
            System.out.println("\n" + LINE);
            System.out.println("MAIN MENU");
            System.out.println(LINE);
            System.out.println("1. Student Login");
            System.out.println("2. Faculty Login");
            System.out.println("3. View System Statistics");
            System.out.println("4. Exit");
            System.out.print("Enter your choice: ");
            mainChoice = readInt();

            switch (mainChoice) {
                case 1: {
                    System.out.print("\nEnter your Student ID: ");
                    String studentID = scanner.nextLine().trim();
                    studentMenu(system, studentID);
                    break;
                }
                case 2:
                    facultyMenu(system);
                    break;
                case 3:
                    system.displaySystemStatistics();
                    break;
                case 4:
                    System.out.println("\nThank you for using the system. Goodbye!");
                    break;
                default:
                    System.out.println("Invalid choice! Please try again.");
            }
        } while (mainChoice != 4);
    }

    // ==================== MAIN FUNCTION ====================
    public static void main(String[] args) {
        PaymentSystem system = new PaymentSystem(scanner);
        system.initializeSystem();

        System.out.println("\n" + "=".repeat(60));
        System.out.println("  UNIVERSITY MEMBERSHIP PAYMENT MANAGEMENT SYSTEM");
        System.out.println("=".repeat(60));

        mainMenu(system);
        scanner.close();
    }
}
