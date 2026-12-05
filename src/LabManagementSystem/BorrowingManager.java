
package LabManagementSystem;

import java.util.Collection;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;

public class BorrowingManager {

    private HashTable<String, BorrowRequest> requests;
    private HashTable<String, String> requestTransactions;

    private EquipmentManager equipmentManager;
    private TransactionManager transactionManager;

    private int requestCounter;

    public BorrowingManager(EquipmentManager equipmentManager) {

        requests = new HashTable<>();
        requestTransactions = new HashTable<>();

        this.equipmentManager = equipmentManager;
        this.transactionManager = new TransactionManager();

        requestCounter = 1;
    }

    public String generateRequestID() {

        String id;

        do {
            id = String.format("REQ%03d", requestCounter++);
        } while (requests.containsKey(id));

        return id;
    }

    public boolean submitRequest(BorrowRequest request) {

        if (request == null || request.getItems().isEmpty()) {
            return false;
        }

        HashSet<String> equipmentIDs = new HashSet<>();
        HashSet<String> otherNames = new HashSet<>();

        for (BorrowRequestItem item : request.getItems()) {

            if (item.getQuantity() <= 0) {
                return false;
            }

            if (item.isOther()) {

                String name = item.getEquipmentName();

                if (name == null || name.trim().isEmpty()
                        || !otherNames.add(name.trim().toLowerCase())) {
                    return false;
                }

            } else {

                Equipment equipment = equipmentManager.searchEquipment(item.getEquipmentID());

                if (equipment == null
                        || item.getQuantity() > equipment.getAvailableQuantity()
                        || !equipmentIDs.add(item.getEquipmentID())) {

                    return false;
                }
            }
        }

        if (request.getRequestID() == null
                || request.getRequestID().trim().isEmpty()) {

            request.setRequestID(generateRequestID());

        } else if (requests.containsKey(request.getRequestID())) {
            return false;
        }

        request.setStatus("Pending");

        requests.put(request.getRequestID(), request);
        updateRequestCounter(request.getRequestID());

        return true;
    }

    public BorrowRequest searchRequest(String requestID) {
        return requests.get(requestID);
    }

    public Collection<BorrowRequest> getAllRequests() {
        return requests.values();
    }

    public boolean approveItem(String requestID, String equipmentID) {

        BorrowRequest request = requests.get(requestID);

        if (request == null || !request.getStatus().equals("Pending")) {
            return false;
        }

        BorrowRequestItem selectedItem = null;

        for (BorrowRequestItem item : request.getItems()) {

            if (item.getEquipmentID().equalsIgnoreCase(equipmentID)) {
                selectedItem = item;
                break;
            }
        }

        if (selectedItem == null
                || !selectedItem.getApprovalStatus().equals("Pending")) {
            return false;
        }

        Equipment equipment = equipmentManager.searchEquipment(equipmentID);

        if (equipment == null
                || equipment.getAvailableQuantity() < selectedItem.getQuantity()) {
            return false;
        }

        selectedItem.setEquipmentName(equipment.getName());

        equipment.setAvailableQuantity(
                equipment.getAvailableQuantity() - selectedItem.getQuantity());

        equipment.setBorrowedQuantity(
                equipment.getBorrowedQuantity() + selectedItem.getQuantity());

        selectedItem.setApprovalStatus("Approved");

        updateRequestStatus(request);

        return true;
    }

    public boolean rejectItem(String requestID, String equipmentID) {

        BorrowRequest request = requests.get(requestID);

        if (request == null || !request.getStatus().equals("Pending")) {
            return false;
        }

        BorrowRequestItem selectedItem = null;

        for (BorrowRequestItem item : request.getItems()) {

            if (item.getEquipmentID().equalsIgnoreCase(equipmentID)) {
                selectedItem = item;
                break;
            }
        }

        if (selectedItem == null
                || !selectedItem.getApprovalStatus().equals("Pending")) {
            return false;
        }

        selectedItem.setApprovalStatus("Rejected");

        updateRequestStatus(request);

        return true;
    }

    // CONNECT AN OTHER REQUEST ITEM TO AN EXISTING INVENTORY ITEM
    public boolean linkOtherItem(String requestID, String otherID, String equipmentID) {

        BorrowRequest request = requests.get(requestID);

        if (request == null || !request.getStatus().equals("Pending")) {
            return false;
        }

        Equipment equipment = equipmentManager.searchEquipment(equipmentID);

        if (equipment == null) {
            return false;
        }

        for (BorrowRequestItem item : request.getItems()) {

            if (item.getEquipmentID().equalsIgnoreCase(otherID)
                    && item.isOther()
                    && item.getApprovalStatus().equals("Pending")) {

                item.setEquipmentID(equipment.getEquipmentID());
                item.setEquipmentName(equipment.getName());

                return true;
            }
        }

        return false;
    }

    private void updateRequestStatus(BorrowRequest request) {

        boolean allDecided = true;
        boolean hasApproved = false;
        boolean hasRejected = false;

        for (BorrowRequestItem item : request.getItems()) {

            if (item.getApprovalStatus().equals("Pending")) {
                allDecided = false;
            }

            if (item.getApprovalStatus().equals("Approved")) {
                hasApproved = true;
            }

            if (item.getApprovalStatus().equals("Rejected")) {
                hasRejected = true;
            }
        }

        if (!allDecided) {
            request.setStatus("Pending");
            return;
        }

        if (hasApproved && hasRejected) {
            request.setStatus("Partially Approved");

        } else if (hasApproved) {
            request.setStatus("Approved");

        } else {
            request.setStatus("Rejected");
        }

       if (hasApproved
        && !requestTransactions.containsKey(request.getRequestID())) {
    createTransaction(request);
}
    }

    private void createTransaction(BorrowRequest originalRequest) {

        BorrowRequest approvedRequest = new BorrowRequest(
                originalRequest.getRequestID(),
                originalRequest.getStudentID(),
                originalRequest.getStudentName(),
                originalRequest.getRequestDate());

        for (BorrowRequestItem item : originalRequest.getItems()) {

            if (item.getApprovalStatus().equals("Approved")) {

                BorrowRequestItem approvedItem = new BorrowRequestItem(
                        item.getEquipmentID(),
                        item.getEquipmentName(),
                        item.getQuantity());

                approvedItem.setApprovalStatus("Approved");

                approvedRequest.addItem(approvedItem);
            }
        }

        String transactionDate = LocalDate.now()
                .format(DateTimeFormatter.ofPattern("MM/dd/yyyy"));

        String transactionID = transactionManager.generateTransactionID();

        Transaction transaction = new Transaction(
                transactionID, approvedRequest, transactionDate);

        transactionManager.addTransaction(transaction);

        requestTransactions.put(originalRequest.getRequestID(), transactionID);
    }

    public String getTransactionIDForRequest(String requestID) {
        return requestTransactions.get(requestID);
    }

    public boolean approveRequest(String requestID) {

        BorrowRequest request = requests.get(requestID);

        if (request == null || !request.getStatus().equals("Pending")) {
            return false;
        }

        boolean success = true;

        for (BorrowRequestItem item : request.getItems()) {

            if (item.getApprovalStatus().equals("Pending")) {

                if (item.isOther()
                        || !approveItem(requestID, item.getEquipmentID())) {
                    success = false;
                }
            }
        }

        return success;
    }

    public boolean rejectRequest(String requestID) {

        BorrowRequest request = requests.get(requestID);

        if (request == null || !request.getStatus().equals("Pending")) {
            return false;
        }

        for (BorrowRequestItem item : request.getItems()) {

            if (item.getApprovalStatus().equals("Pending")) {
                item.setApprovalStatus("Rejected");
            }
        }

        updateRequestStatus(request);

        return true;
    }

    public void restoreRequest(BorrowRequest request) {

        if (request == null || request.getRequestID() == null) {
            return;
        }

        requests.put(request.getRequestID(), request);
        updateRequestCounter(request.getRequestID());
    }

    public void updateRequestCounter(String requestID) {

        try {

            if (requestID.startsWith("REQ")) {

                int number = Integer.parseInt(requestID.substring(3));

                if (number >= requestCounter) {
                    requestCounter = number + 1;
                }
            }

        } catch (NumberFormatException e) {
            System.out.println("Invalid request ID.");
        }
    }

    public EquipmentManager getEquipmentManager() {
        return equipmentManager;
    }

    public TransactionManager getTransactionManager() {
        return transactionManager;
    }
}


