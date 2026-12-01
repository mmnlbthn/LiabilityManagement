package model;

import enums.PaymentStatus;
import java.text.SimpleDateFormat;
import java.util.Date;

public class PaymentRecord {

    private final String studentID;
    private final String liabilityName;
    private final double amount;
    private final String transactionID;
    private final String receiptNumber;
    private final String imagePath;
    private final Date paymentDate;
    private PaymentStatus status;
    private String remarks;

    public PaymentRecord(
            String studentID,
            String liabilityName,
            double amount,
            String transactionID,
            String receiptNumber,
            String imagePath) {

        this.studentID = studentID;
        this.liabilityName = liabilityName;
        this.amount = amount;
        this.transactionID = transactionID;
        this.receiptNumber = receiptNumber;
        this.imagePath = imagePath;
        this.paymentDate = new Date();
        this.status = PaymentStatus.PENDING;
        this.remarks = "";
    }

    public String getStudentID() {
        return studentID;
    }

    public String getLiabilityName() {
        return liabilityName;
    }

    public double getAmount() {
        return amount;
    }

    public String getTransactionID() {
        return transactionID;
    }

    public String getReceiptNumber() {
        return receiptNumber;
    }

    public String getImagePath() {
        return imagePath;
    }

    public Date getPaymentDate() {
        return paymentDate;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setStatus(PaymentStatus status) {
        this.status = status;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public void display() {

        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy HH:mm");

        System.out.println("\n=======================");
        System.out.println("Student ID : " + studentID);
        System.out.println("Liability  : " + liabilityName);
        System.out.println("Amount     : ₱" + amount);
        System.out.println("Transaction: " + transactionID);
        System.out.println("Receipt No : " + receiptNumber);
        if (imagePath != null && !imagePath.isEmpty()) {
            System.out.println("Image      : " + imagePath);
        }
        System.out.println("Date       : " + sdf.format(paymentDate));
        System.out.println("Status     : " + status);

        if (!remarks.isEmpty()) {
            System.out.println("Remarks    : " + remarks);
        }

        System.out.println("=======================");
    }
}
