package LabManagementSystem;

import java.util.Collection;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class TransactionManager {

    private HashTable<String, Transaction> transactions;
    private int transactionCounter;

    public TransactionManager() {
        transactions = new HashTable<>();
        transactionCounter = 1;
    }

    public String generateTransactionID() {

        String id;

        do {
            id = String.format("TRX%03d", transactionCounter++);
        } while (transactions.containsKey(id));

        return id;
    }

    public boolean addTransaction(Transaction transaction) {

        if (transaction == null
                || transactions.containsKey(transaction.getTransactionID())) {
            return false;
        }

        transactions.put(transaction.getTransactionID(), transaction);
        updateTransactionCounter(transaction.getTransactionID());

        return true;
    }

    public Transaction searchTransaction(String transactionID) {
        return transactions.get(transactionID);
    }

    public Collection<Transaction> getAllTransactions() {
        return transactions.values();
    }

    public boolean recordItemReturn(
            String transactionID,
            String equipmentID,
            int goodQuantity,
            int damagedQuantity,
            EquipmentManager equipmentManager) {

        Transaction transaction = transactions.get(transactionID);

        if (transaction == null || !transaction.getStatus().equals("Borrowed")) {
            return false;
        }

        BorrowRequest request = transaction.getRequest();
        BorrowRequestItem selectedItem = null;

        for (BorrowRequestItem item : request.getItems()) {

            if (item.getEquipmentID().equalsIgnoreCase(equipmentID)) {
                selectedItem = item;
                break;
            }
        }

        if (selectedItem == null || selectedItem.getReturnCondition() != null) {
            return false;
        }

        int borrowedQuantity = selectedItem.getQuantity();

        if (goodQuantity < 0
                || damagedQuantity < 0
                || goodQuantity + damagedQuantity != borrowedQuantity) {
            return false;
        }

        Equipment equipment = equipmentManager.searchEquipment(equipmentID);

        if (equipment == null || equipment.getBorrowedQuantity() < borrowedQuantity) {
            return false;
        }

        equipment.setBorrowedQuantity(
                equipment.getBorrowedQuantity() - borrowedQuantity);

        equipment.setAvailableQuantity(
                equipment.getAvailableQuantity() + goodQuantity);

        equipment.setDamagedQuantity(
                equipment.getDamagedQuantity() + damagedQuantity);

        selectedItem.setReturnCondition(
                "Good: " + goodQuantity + ", Damaged: " + damagedQuantity);

        boolean allReturned = true;

        for (BorrowRequestItem item : request.getItems()) {

            if (item.getReturnCondition() == null) {
                allReturned = false;
                break;
            }
        }

        if (allReturned) {

            transaction.setStatus("Returned");

            transaction.setReturnDate(
                    LocalDate.now().format(
                            DateTimeFormatter.ofPattern("MM/dd/yyyy")));
        }

        return true;
    }

    public void updateTransactionCounter(String transactionID) {

        try {

            if (transactionID.startsWith("TRX")) {

                int number = Integer.parseInt(transactionID.substring(3));

                if (number >= transactionCounter) {
                    transactionCounter = number + 1;
                }
            }

        } catch (NumberFormatException e) {
            System.out.println("Invalid transaction ID.");
        }
    }

    public void displayAllTransactions() {

        System.out.println("\nTRANSACTION ID\tSTUDENT NAME\tDATE\t\tSTATUS");

        for (Transaction transaction : transactions.values()) {

            BorrowRequest request = transaction.getRequest();

            System.out.println(
                    transaction.getTransactionID() + "\t\t"
                    + request.getStudentName() + "\t"
                    + transaction.getTransactionDate() + "\t"
                    + transaction.getStatus());
         }
    }
}





