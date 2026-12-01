package service;

import enums.PaymentStatus;
import enums.ProgramType;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import javax.swing.JFileChooser;
import model.Faculty;
import model.Liability;
import model.PaymentRecord;
import model.Program;
import model.Section;
import model.Student;
import model.UniversityUser;

public final class PaymentSystem {

    private static final String FACULTY_PASSWORD = "faculty123";

    private final List<Section> sections;
    private final List<Program> programs;
    private final List<PaymentRecord> pendingPayments;
    private final Map<String, List<PaymentRecord>> studentHistory;
    private final Scanner scanner;

    public PaymentSystem(Scanner scanner) {
        this.scanner = scanner;

        sections = new ArrayList<>();
        programs = new ArrayList<>();
        pendingPayments = new ArrayList<>();
        studentHistory = new HashMap<>();

        initializePrograms();
        initializeSections();
        initializeStudents();
    }

    /* =====================================
       INPUT HELPERS
    ===================================== */

    // Keeps asking until the user types a valid whole number (no more crashes).
    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();

            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    // Keeps asking until the user types something that is not blank.
    private String readRequired(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();

            if (!line.isEmpty()) {
                return line;
            }

            System.out.println("This field cannot be empty.");
        }
    }

    /* =====================================
       OTHER HELPERS
    ===================================== */

    private Date getDefaultDeadline() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(2026, Calendar.DECEMBER, 7, 23, 59, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTime();
    }

    private String selectReceiptImage() {
        try {
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Select Payment Receipt Image");
            chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
            int result = chooser.showOpenDialog(null);

            if (result == JFileChooser.APPROVE_OPTION) {
                File selectedFile = chooser.getSelectedFile();
                String path = selectedFile.getAbsolutePath();
                System.out.println("Selected receipt image: " + path);
                return path;
            }
        } catch (Exception e) {
            System.out.println("Image picker is unavailable. You may enter the image path manually.");
        }

        System.out.print("Enter Receipt Image Path (or leave blank to skip): ");
        return scanner.nextLine().trim();
    }

    private void displayUpcomingDeadlines(Program program) {
        Date today = new Date();
        boolean found = false;
        System.out.println("\n=== DEADLINE REMINDERS ===");

        for (Liability liability : program.getLiabilities()) {
            Date deadline = liability.getDeadline();
            if (deadline == null) continue;

            long millisLeft = deadline.getTime() - today.getTime();
            long daysLeft = (long) Math.ceil(millisLeft / (1000.0 * 60 * 60 * 24));

            if (daysLeft >= 0) {
                found = true;
                String message = daysLeft <= 14
                        ? "[UPCOMING] Deadline is approaching!"
                        : "Upcoming deadline";
                System.out.println(message);
                System.out.println(liability.getName() + " - Due: "
                        + new SimpleDateFormat("MMMM dd, yyyy").format(deadline)
                        + " (" + daysLeft + " day(s) left)");
            }
        }

        if (!found) {
            System.out.println("No upcoming deadlines.");
        }
    }

    // True if this student already has a PENDING payment for the liability.
    private boolean hasPendingPayment(String studentID, String liabilityName) {
        for (PaymentRecord record : pendingPayments) {
            if (record.getStudentID().equalsIgnoreCase(studentID)
                    && record.getLiabilityName().equalsIgnoreCase(liabilityName)) {
                return true;
            }
        }
        return false;
    }

    /* =====================================
       INITIALIZATION
    ===================================== */

    private void initializePrograms() {

        Program bscs = new Program(ProgramType.BSCS);
        bscs.addLiability(new Liability("ACCESS", 100, getDefaultDeadline()));
        bscs.addLiability(new Liability("CICS-SC", 150, getDefaultDeadline()));
        bscs.addLiability(new Liability("JPCS", 50, getDefaultDeadline()));

        Program bsit = new Program(ProgramType.BSIT);
        bsit.addLiability(new Liability("IINTESS", 150, getDefaultDeadline()));
        bsit.addLiability(new Liability("CICS-SC", 100, getDefaultDeadline()));
        bsit.addLiability(new Liability("JPCS", 75, getDefaultDeadline()));

        programs.add(bscs);
        programs.add(bsit);
    }

    private void initializeSections() {
        String[] names = {"CS-A", "CS-B", "CS-C", "CS-D", "IT-A", "IT-B", "IT-C", "IT-D"};

        for (String name : names) {
            sections.add(new Section(name));
        }
    }

    private void initializeStudents() {

        int idCounter = 1001;

        for (Section section : sections) {

            ProgramType type = section.getSectionName().startsWith("CS")
                    ? ProgramType.BSCS
                    : ProgramType.BSIT;

            Program program = getProgram(type);

            for (int i = 1; i <= 5; i++) {

                String studentID = "BSU" + idCounter++;

                Student student = new Student(
                        studentID,
                        "Student " + studentID,
                        section.getSectionName(),
                        type
                );

                for (Liability liability : program.getLiabilities()) {
                    student.addLiability(liability.getName());
                }

                section.addStudent(student);
            }
        }
    }

    /* =====================================
       LOOKUPS
    ===================================== */

    public Program getProgram(ProgramType type) {
        for (Program program : programs) {
            if (program.getType() == type) {
                return program;
            }
        }
        return null;
    }

    public Student findStudent(String studentID) {
        for (Section section : sections) {
            Student student = section.findStudent(studentID);
            if (student != null) {
                return student;
            }
        }
        return null;
    }

    public Section findSection(String sectionName) {
        for (Section section : sections) {
            if (section.getSectionName().equalsIgnoreCase(sectionName)) {
                return section;
            }
        }
        return null;
    }

    /* =====================================
       DISPLAY
    ===================================== */

    public void displaySections() {
        System.out.println("\n=== SECTIONS ===");

        for (int i = 0; i < sections.size(); i++) {
            System.out.println((i + 1) + ". " + sections.get(i).getSectionName());
        }
    }

    public void displayAllStudents() {
        for (Section section : sections) {
            section.displayStudents();
        }
    }

    /* =====================================
       STUDENT DASHBOARD
    ===================================== */

    public void studentDashboard(Student student) {

        Program program = getProgram(student.getProgram());

        // Email-style reminder for deadlines that are 3 days away or less.
        DeadlineReminder.checkDeadline(program);

        boolean running = true;

        while (running) {

            System.out.println("\n================================");
            System.out.println("WELCOME " + student.getName());
            System.out.println("Student ID : " + student.getID());
            System.out.println("Program    : " + student.getProgram());
            System.out.println("Section    : " + student.getSection());
            System.out.println("================================");

            showLiabilityStatus(student);
            displayUpcomingDeadlines(program);

            System.out.println("\n1. Pay Liability");
            System.out.println("2. View Payment History");
            System.out.println("3. Logout");

            int choice = readInt("Choice: ");

            switch (choice) {

                case 1:
                    payLiability(student);
                    break;

                case 2:
                    viewPaymentHistory(student.getID());
                    break;

                case 3:
                    running = false;
                    break;

                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    public void showLiabilityStatus(Student student) {

        System.out.println("\nPAID LIABILITIES");

        boolean paidFound = false;

        for (String liability : student.getLiabilities().keySet()) {
            if (student.isLiabilityPaid(liability)) {
                System.out.println("✓ " + liability);
                paidFound = true;
            }
        }

        if (!paidFound) {
            System.out.println("None");
        }

        System.out.println("\nUNPAID LIABILITIES");

        boolean unpaidFound = false;

        for (String liability : student.getLiabilities().keySet()) {
            if (!student.isLiabilityPaid(liability)) {
                String note = hasPendingPayment(student.getID(), liability)
                        ? " (payment pending review)"
                        : "";
                System.out.println("• " + liability + note);
                unpaidFound = true;
            }
        }

        if (!unpaidFound) {
            System.out.println("All liabilities paid.");
        }
    }

    /* =====================================
       PAY LIABILITY
    ===================================== */

    public void payLiability(Student student) {

        Program program = getProgram(student.getProgram());

        List<Liability> availableLiabilities = new ArrayList<>();

        System.out.println("\nAVAILABLE LIABILITIES");

        int counter = 1;

        for (Liability liability : program.getLiabilities()) {

            boolean unpaid = !student.isLiabilityPaid(liability.getName());
            boolean alreadyPending = hasPendingPayment(student.getID(), liability.getName());

            // Skip liabilities that are paid or already waiting for approval.
            if (unpaid && !alreadyPending) {

                availableLiabilities.add(liability);

                System.out.println(
                        counter + ". "
                        + liability.getName()
                        + " - ₱"
                        + liability.getAmount()
                );

                counter++;
            }
        }

        if (availableLiabilities.isEmpty()) {
            System.out.println("Nothing to pay right now.");
            return;
        }

        int choice = readInt("\nSelect Liability: ");

        if (choice < 1 || choice > availableLiabilities.size()) {
            System.out.println("Invalid Selection.");
            return;
        }

        Liability selected = availableLiabilities.get(choice - 1);

        String transactionID = readRequired("Transaction ID: ");
        String receiptNumber = readRequired("Receipt Number: ");

        System.out.println("\nSelect or provide your receipt image:");
        String imagePath = selectReceiptImage();

        PaymentRecord record = new PaymentRecord(
                student.getID(),
                selected.getName(),
                selected.getAmount(),
                transactionID,
                receiptNumber,
                imagePath
        );

        pendingPayments.add(record);

        studentHistory
                .computeIfAbsent(student.getID(), k -> new ArrayList<>())
                .add(record);

        System.out.println("\nPayment Submitted.");
        System.out.println("Status: " + PaymentStatus.PENDING);
    }

    /* =====================================
       PAYMENT HISTORY
    ===================================== */

    public void viewPaymentHistory(String studentID) {

        List<PaymentRecord> history = studentHistory.get(studentID);

        if (history == null || history.isEmpty()) {
            System.out.println("\nNo payment history found.");
            return;
        }

        System.out.println("\n=== PAYMENT HISTORY ===");

        for (PaymentRecord record : history) {
            record.display();
        }
    }

    /* =====================================
       PENDING / APPROVE / REJECT
    ===================================== */

    public void viewPendingPayments() {

        if (pendingPayments.isEmpty()) {
            System.out.println("\nNo Pending Payments.");
            return;
        }

        for (int i = 0; i < pendingPayments.size(); i++) {
            System.out.println("\nINDEX: " + i);
            pendingPayments.get(i).display();
        }
    }

    public void approvePayment(int index) {

        if (index < 0 || index >= pendingPayments.size()) {
            System.out.println("Invalid Index.");
            return;
        }

        PaymentRecord record = pendingPayments.get(index);

        Student student = findStudent(record.getStudentID());

        if (student != null) {

            student.markLiabilityPaid(record.getLiabilityName());

            record.setStatus(PaymentStatus.APPROVED);

            pendingPayments.remove(index);

            System.out.println("\nPayment Approved.");
        }
    }

    public void rejectPayment(int index, String reason) {

        if (index < 0 || index >= pendingPayments.size()) {
            System.out.println("Invalid Index.");
            return;
        }

        PaymentRecord record = pendingPayments.get(index);

        record.setStatus(PaymentStatus.REJECTED);
        record.setRemarks(reason);

        pendingPayments.remove(index);

        System.out.println("\nPayment Rejected.");
        System.out.println("Reason: " + reason);
    }

    /* =====================================
       STATISTICS
    ===================================== */

    public void showSectionStatistics() {

        System.out.println("\n=== SECTION STATISTICS ===");

        for (Section section : sections) {

            int totalLiabilities = 0;
            int paidLiabilities = 0;

            for (Student student : section.getStudents()) {
                for (Boolean paid : student.getLiabilities().values()) {
                    totalLiabilities++;
                    if (paid) {
                        paidLiabilities++;
                    }
                }
            }

            double percentage = 0;

            if (totalLiabilities > 0) {
                percentage = (paidLiabilities * 100.0) / totalLiabilities;
            }

            System.out.printf(
                    "%s -> %.2f%% Completed%n",
                    section.getSectionName(),
                    percentage
            );
        }
    }

    public void showLiabilityStatistics() {

        System.out.println("\n=== LIABILITY STATISTICS ===");

        for (Program program : programs) {

            System.out.println("\nPROGRAM: " + program.getType());

            for (Liability liability : program.getLiabilities()) {

                int paid = 0;
                int unpaid = 0;

                for (Section section : sections) {
                    for (Student student : section.getStudents()) {
                        if (student.getProgram() == program.getType()) {
                            if (student.isLiabilityPaid(liability.getName())) {
                                paid++;
                            } else {
                                unpaid++;
                            }
                        }
                    }
                }

                int total = paid + unpaid;

                double completion = 0;

                if (total > 0) {
                    completion = (paid * 100.0) / total;
                }

                System.out.printf(
                        "%s -> Paid:%d | Unpaid:%d | %.2f%%%n",
                        liability.getName(),
                        paid,
                        unpaid,
                        completion
                );
            }
        }
    }

    public void showProgramStatistics() {

        System.out.println("\n=== PROGRAM STATISTICS ===");

        for (Program program : programs) {

            int total = 0;
            int paid = 0;

            for (Section section : sections) {
                for (Student student : section.getStudents()) {
                    if (student.getProgram() == program.getType()) {
                        for (Boolean status : student.getLiabilities().values()) {
                            total++;
                            if (status) {
                                paid++;
                            }
                        }
                    }
                }
            }

            double completion = 0;

            if (total > 0) {
                completion = (paid * 100.0) / total;
            }

            System.out.printf(
                    "%s Completion: %.2f%%%n",
                    program.getType(),
                    completion
            );
        }
    }

    /* =====================================
       SEARCH STUDENT
    ===================================== */

    public void searchStudent() {

        System.out.print("\nEnter Student ID: ");

        String id = scanner.nextLine().trim();

        Student student = findStudent(id);

        if (student == null) {
            System.out.println("Student not found.");
            return;
        }

        System.out.println("\n=========================");
        System.out.println("Name    : " + student.getName());
        System.out.println("ID      : " + student.getID());
        System.out.println("Program : " + student.getProgram());
        System.out.println("Section : " + student.getSection());
        System.out.println("=========================");

        showLiabilityStatus(student);
    }

    /* =====================================
       FACULTY MENU
    ===================================== */

    public void facultyMenu() {

        System.out.print("\nFaculty Password: ");

        String password = scanner.nextLine();

        if (!password.equals(FACULTY_PASSWORD)) {
            System.out.println("Access Denied.");
            return;
        }

        // POLYMORPHISM: a parent-class reference points to a Faculty object.
        UniversityUser loggedInUser = new Faculty("FAC001", "Faculty Administrator");
        loggedInUser.displayRole();

        boolean running = true;

        while (running) {

            System.out.println("\n=============================");
            System.out.println("FACULTY MENU");
            System.out.println("=============================");
            System.out.println("1. View Pending Payments");
            System.out.println("2. Approve Payment");
            System.out.println("3. Reject Payment");
            System.out.println("4. View Section Statistics");
            System.out.println("5. View Liability Statistics");
            System.out.println("6. View Program Statistics");
            System.out.println("7. Search Student");
            System.out.println("8. View All Students");
            System.out.println("9. Logout");

            int choice = readInt("Choice: ");

            switch (choice) {

                case 1:
                    viewPendingPayments();
                    break;

                case 2:
                    if (pendingPayments.isEmpty()) {
                        System.out.println("\nNo Pending Payments.");
                        break;
                    }
                    viewPendingPayments();
                    approvePayment(readInt("\nPayment Index: "));
                    break;

                case 3:
                    if (pendingPayments.isEmpty()) {
                        System.out.println("\nNo Pending Payments.");
                        break;
                    }
                    viewPendingPayments();
                    int index = readInt("\nPayment Index: ");
                    String remarks = readRequired("Reason: ");
                    rejectPayment(index, remarks);
                    break;

                case 4:
                    showSectionStatistics();
                    break;

                case 5:
                    showLiabilityStatistics();
                    break;

                case 6:
                    showProgramStatistics();
                    break;

                case 7:
                    searchStudent();
                    break;

                case 8:
                    displayAllStudents();
                    break;

                case 9:
                    running = false;
                    break;

                default:
                    System.out.println("Invalid Choice.");
            }
        }
    }
}
