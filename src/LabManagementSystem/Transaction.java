package LabManagementSystem;

public class Transaction {

    private String transactionID;
    private BorrowRequest request;
    private String transactionDate;
    private String returnDate;
    private String status;

    public Transaction(String transactionID, BorrowRequest request,
                       String transactionDate) {
        this.transactionID = transactionID;
        this.request = request;
        this.transactionDate = transactionDate;
        this.returnDate = "N/A";
        this.status = "Borrowed";
    }

    public String getTransactionID() {
        return transactionID;
    }

    public BorrowRequest getRequest() {
        return request;
    }

    public String getTransactionDate() {
        return transactionDate;
    }

    public String getReturnDate() {
        return returnDate;
    }

    public String getStatus() {
        return status;
    }

    public void setReturnDate(String returnDate) {
        this.returnDate = returnDate;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}