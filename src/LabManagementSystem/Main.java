package LabManagementSystem;

import java.util.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;

public class Main {

	private static Scanner scanner = new Scanner(System.in);

	private static EquipmentManager equipmentManager = new EquipmentManager();

	private static BorrowingManager borrowingManager = new BorrowingManager(equipmentManager);

	private static TransactionManager transactionManager = borrowingManager.getTransactionManager();

	private static FileManager fileManager = new FileManager();

	private static final String USERNAME = "admin";
	private static final String PASSWORD = "admin123";

	private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("MM/dd/yyyy");

	private static final int ID_WIDTH = 12;
	private static final int NAME_WIDTH = 30;
	private static final int CATEGORY_WIDTH = 30;
	private static final int QUANTITY_WIDTH = 12;
	private static final int STATUS_WIDTH = 18;

	private static JFrame frame;

	public static void main(String[] args) {

		fileManager.loadEquipment(equipmentManager);
		fileManager.loadRequests(borrowingManager);
		fileManager.loadTransactions(borrowingManager);

		SwingUtilities.invokeLater(() -> showRoleSelection());
	}

	private static String fitText(String text, int width) {

		if (text == null) {
			return "";
		}

		if (text.length() > width) {
			return text.substring(0, width - 3) + "...";
		}

		return text;
	}

	private static String displayCategory(String category) {

		if (category == null) {
			return "";
		}

		if (category.equalsIgnoreCase("Personal Protective Equipment")) {
			return "PPE";
		}

		return category;
	}

	private static void printTableLine(int width) {

		for (int i = 0; i < width; i++) {
			System.out.print("-");
		}

		System.out.println();
	}

	// Finds equipment using an exact name match.
	private static Equipment findEquipmentByExactName(String name) {

		if (name == null || name.trim().isEmpty()) {
			return null;
		}

		for (Equipment equipment : equipmentManager.getAllEquipment()) {

			if (equipment.getName().equalsIgnoreCase(name.trim())) {
				return equipment;
			}
		}

		return null;
	}

	// Displays the correct name even for equipment requested through OTHER.
	private static String getRequestEquipmentName(BorrowRequestItem item) {

		Equipment equipment = equipmentManager.searchEquipment(item.getEquipmentID());

		if (equipment != null) {
			return equipment.getName();
		}

		if (item.getEquipmentName() != null && !item.getEquipmentName().trim().isEmpty()) {

			return item.getEquipmentName();
		}

		return "Unknown";
	}

	private static void studentMenu() {

		boolean back = false;

		while (!back) {

			System.out.println("\n==================================================");
			System.out.println("                  STUDENT MENU");
			System.out.println("==================================================");
			System.out.println("1. Submit Borrowing Request");
			System.out.println("2. View Request Status");
			System.out.println("3. Back");
			System.out.print("\nEnter choice: ");

			int choice = readInt();

			switch (choice) {

			case 1:
				submitBorrowingRequest();
				break;

			case 2:
				viewStudentRequestStatus();
				break;

			case 3:
				back = true;
				break;

			default:
				System.out.println("\nInvalid choice.");
			}
		}
	}

	private static void submitBorrowingRequest() {

		System.out.println("\n==================================================");
		System.out.println("             SUBMIT BORROWING REQUEST");
		System.out.println("==================================================");

		System.out.print("\nEnter Student Name: ");
		String studentName = scanner.nextLine().trim();

		System.out.print("Enter Student ID: ");
		String studentID = scanner.nextLine().trim();

		if (studentName.isEmpty() || studentID.isEmpty()) {
			System.out.println("\nStudent information cannot be empty.");
			return;
		}

		String requestDate = LocalDate.now().format(DATE_FORMAT);

		BorrowRequest request = new BorrowRequest("", studentID, studentName, requestDate);

		boolean adding = true;

		while (adding) {

			displayStudentEquipment();

			System.out.println("\nOTHER. Equipment not listed above");

			System.out.print("\nEnter Equipment ID or OTHER: ");
			String equipmentID = scanner.nextLine().trim();

			if (equipmentID.equalsIgnoreCase("OTHER")) {

				System.out.print("Enter Equipment Name: ");
				String equipmentName = scanner.nextLine().trim();

				if (equipmentName.isEmpty()) {
					System.out.println("\nEquipment name cannot be empty.");
					continue;
				}

				if (findEquipmentByExactName(equipmentName) != null) {
					System.out.println("\nThis equipment is already listed in the inventory.");
					System.out.println("Please select its Equipment ID instead.");
					continue;
				}

				boolean duplicate = false;

				for (BorrowRequestItem item : request.getItems()) {

					if (item.getEquipmentName() != null && item.getEquipmentName().equalsIgnoreCase(equipmentName)) {

						duplicate = true;
						break;
					}
				}

				if (duplicate) {
					System.out.println("\nEquipment already added to request.");
					continue;
				}

				System.out.print("Enter Quantity: ");
				int quantity = readInt();

				if (quantity <= 0) {
					System.out.println("\nInvalid quantity.");
					continue;
				}

				String otherID = "OTHER-" + (request.getItems().size() + 1);

				request.addItem(new BorrowRequestItem(otherID, equipmentName, quantity));

				System.out.println("\nEquipment added to request successfully!");

			} else {

				Equipment selectedEquipment = equipmentManager.searchEquipment(equipmentID);

				if (selectedEquipment == null) {
					System.out.println("\nEquipment ID not found. Please try again.");
					continue;
				}

				if (selectedEquipment.getAvailableQuantity() <= 0) {
					System.out.println("\nEquipment is currently unavailable.");
					continue;
				}

				boolean alreadySelected = false;

				for (BorrowRequestItem item : request.getItems()) {

					if (item.getEquipmentID().equalsIgnoreCase(equipmentID)) {

						alreadySelected = true;
						break;
					}
				}

				if (alreadySelected) {
					System.out.println("\nEquipment already added to request.");
					continue;
				}

				System.out.print("Enter Quantity: ");
				int quantity = readInt();

				if (quantity <= 0 || quantity > selectedEquipment.getAvailableQuantity()) {

					System.out.println("\nInvalid quantity.");
					System.out.println("Available quantity: " + selectedEquipment.getAvailableQuantity());

					continue;
				}

				request.addItem(new BorrowRequestItem(selectedEquipment.getEquipmentID(), quantity));

				System.out.println("\nEquipment added to request successfully!");
			}

			displaySelectedItems(request);

			System.out.println("\n1. Add Another Equipment");
			System.out.println("2. Submit Request");
			System.out.println("3. Cancel Request");
			System.out.print("\nEnter choice: ");

			int nextChoice = readInt();

			if (nextChoice == 1) {
				adding = true;

			} else if (nextChoice == 2) {
				adding = false;

			} else if (nextChoice == 3) {
				System.out.println("\nRequest cancelled.");
				return;

			} else {
				System.out.println("\nInvalid choice. Please try again.");
			}
		}

		if (request.getItems().isEmpty()) {
			System.out.println("\nNo equipment selected.");
			return;
		}

		if (borrowingManager.submitRequest(request)) {

			saveAll();

			System.out.println("\n==================================================");
			System.out.println("             REQUEST SUBMITTED");
			System.out.println("==================================================");
			System.out.println("Request ID: " + request.getRequestID());
			System.out.println("Student Name: " + studentName);
			System.out.println("Status: Pending");
			System.out.println("\nYour borrowing request was submitted successfully.");

		} else {
			System.out.println("\nUnable to submit borrowing request.");
		}
	}

	private static void displayStudentEquipment() {

		System.out.println("\n==================================================");
		System.out.println("                 AVAILABLE EQUIPMENT");
		System.out.println("==================================================");

		System.out.printf("%-" + ID_WIDTH + "s %-" + NAME_WIDTH + "s %-" + CATEGORY_WIDTH + "s %" + QUANTITY_WIDTH
				+ "s %-" + STATUS_WIDTH + "s%n", "ID", "EQUIPMENT NAME", "CATEGORY", "AVAILABLE", "STATUS");

		printTableLine(108);

		ArrayList<Equipment> list = new ArrayList<>(equipmentManager.getAllEquipment());

		list.sort(Comparator.comparing(Equipment::getEquipmentID));

		for (Equipment equipment : list) {

			String status = equipment.getAvailableQuantity() > 0 ? "Available" : "Unavailable";

			System.out.printf(
					"%-" + ID_WIDTH + "s %-" + NAME_WIDTH + "s %-" + CATEGORY_WIDTH + "s %" + QUANTITY_WIDTH + "d %-"
							+ STATUS_WIDTH + "s%n",
					fitText(equipment.getEquipmentID(), ID_WIDTH), fitText(equipment.getName(), NAME_WIDTH),
					fitText(displayCategory(equipment.getCategory()), CATEGORY_WIDTH), equipment.getAvailableQuantity(),
					status);
		}

		printTableLine(108);
	}

	private static void displaySelectedItems(BorrowRequest request) {

		System.out.println("\n========== SELECTED EQUIPMENT ==========");

		System.out.printf("%-" + ID_WIDTH + "s %-" + NAME_WIDTH + "s %12s%n", "ID", "EQUIPMENT NAME", "QUANTITY");

		printTableLine(56);

		for (BorrowRequestItem item : request.getItems()) {

			String name = getRequestEquipmentName(item);

			System.out.printf("%-" + ID_WIDTH + "s %-" + NAME_WIDTH + "s %12d%n",
					fitText(item.getEquipmentID(), ID_WIDTH), fitText(name, NAME_WIDTH), item.getQuantity());
		}

		printTableLine(56);
	}

	private static void viewStudentRequestStatus() {

		System.out.println("\n========== VIEW REQUEST STATUS ==========");

		System.out.print("Enter Request ID: ");
		String requestID = scanner.nextLine().trim();

		BorrowRequest request = borrowingManager.searchRequest(requestID);

		if (request == null) {
			System.out.println("\nRequest not found.");
			return;
		}

		System.out.println("\nRequest ID: " + request.getRequestID());
		System.out.println("Student Name: " + request.getStudentName());
		System.out.println("Student ID: " + request.getStudentID());
		System.out.println("Request Date: " + request.getRequestDate());

		System.out.println("\nEQUIPMENT REQUESTED");

		System.out.printf("%-" + NAME_WIDTH + "s %12s %-18s%n", "EQUIPMENT NAME", "QUANTITY", "STATUS");

		printTableLine(64);

		for (BorrowRequestItem item : request.getItems()) {

			String name = getRequestEquipmentName(item);

			System.out.printf("%-" + NAME_WIDTH + "s %12d %-18s%n", fitText(name, NAME_WIDTH), item.getQuantity(),
					fitText(item.getApprovalStatus(), 18));

			if ("Rejected".equalsIgnoreCase(item.getApprovalStatus())) {

				String reason = item.getRejectionReason();

				System.out.println("  Rejection Reason: "
						+ (reason == null || reason.trim().isEmpty() ? "Not specified" : reason));
			}
		}

		printTableLine(64);

		System.out.println("\nOverall Request Status: " + request.getStatus());

		String transactionID = borrowingManager.getTransactionIDForRequest(requestID);

		if (transactionID != null) {
			System.out.println("Transaction ID: " + transactionID);
		}
	}

	private static void personnelLogin() {

		System.out.println("\n==================================================");
		System.out.println("              LABORATORY PERSONNEL LOGIN");
		System.out.println("==================================================");

		System.out.print("\nUsername: ");
		String username = scanner.nextLine().trim();

		System.out.print("Password: ");
		String password = scanner.nextLine().trim();

		if (username.equals(USERNAME) && password.equals(PASSWORD)) {

			System.out.println("\nLogin successful!");
			personnelMenu();

		} else {
			System.out.println("\nInvalid username or password.");
			System.out.println("Access denied.");
		}
	}

	private static void personnelMenu() {

		boolean logout = false;

		while (!logout) {

			System.out.println("\n==================================================");
			System.out.println("                 PERSONNEL MENU");
			System.out.println("==================================================");
			System.out.println("1. Manage Equipment");
			System.out.println("2. Review Borrowing Requests");
			System.out.println("3. Record Equipment Return");
			System.out.println("4. Transaction History");
			System.out.println("5. Logout");
			System.out.print("\nEnter choice: ");

			int choice = readInt();

			switch (choice) {

			case 1:
				manageEquipment();
				break;

			case 2:
				reviewBorrowingRequests();
				break;

			case 3:
				recordEquipmentReturn();
				break;

			case 4:
				transactionHistory();
				break;

			case 5:
				saveAll();
				System.out.println("\nLogging out...");
				System.out.println("Returning to Main Menu...");
				logout = true;
				break;

			default:
				System.out.println("\nInvalid choice.");
			}
		}
	}

	private static void manageEquipment() {

		boolean back = false;

		while (!back) {

			System.out.println("\n==================================================");
			System.out.println("                 MANAGE EQUIPMENT");
			System.out.println("==================================================");

			equipmentManager.displayAllEquipment();

			System.out.println("\n--------------------------------------------------");
			System.out.println("ACTIONS");
			System.out.println("--------------------------------------------------");
			System.out.println("1. Add Equipment");
			System.out.println("2. Edit Equipment");
			System.out.println("3. Delete Equipment");
			System.out.println("4. Search Equipment");
			System.out.println("5. Back");
			System.out.print("\nEnter choice: ");

			int choice = readInt();

			switch (choice) {

			case 1:
				addEquipment();
				break;

			case 2:
				editEquipment();
				break;

			case 3:
				deleteEquipment();
				break;

			case 4:
				searchEquipment();
				break;

			case 5:
				back = true;
				break;

			default:
				System.out.println("\nInvalid choice.");
			}
		}
	}

	private static void addEquipment() {

		System.out.println("\n========== ADD EQUIPMENT ==========");

		System.out.print("Equipment Name: ");
		String name = scanner.nextLine().trim();

		System.out.print("Category: ");
		String category = scanner.nextLine().trim();

		System.out.print("Description: ");
		String description = scanner.nextLine().trim();

		System.out.print("Total Quantity: ");
		int quantity = readInt();

		if (name.isEmpty() || category.isEmpty() || quantity <= 0) {

			System.out.println("\nInvalid equipment information.");
			return;
		}

		String equipmentID = equipmentManager.generateEquipmentID();

		Equipment equipment = new Equipment(equipmentID, name, category, description, quantity);

		if (equipmentManager.addEquipment(equipment)) {

			saveAll();

			System.out.println("\nEquipment added successfully!");
			System.out.println("Generated Equipment ID: " + equipmentID);

		} else {
			System.out.println("\nUnable to add equipment.");
		}
	}

	private static void editEquipment() {

		System.out.println("\n================ EDIT EQUIPMENT ================");

		System.out.print("\nEnter Equipment ID: ");
		String equipmentID = scanner.nextLine().trim();

		Equipment equipment = equipmentManager.searchEquipment(equipmentID);

		if (equipment == null) {
			System.out.println("\nEquipment not found.");
			return;
		}

		System.out.println("\nCurrent Equipment Details");
		System.out.println("Name: " + equipment.getName());
		System.out.println("Category: " + equipment.getCategory());
		System.out.println("Description: " + equipment.getDescription());
		System.out.println("Total Quantity: " + equipment.getTotalQuantity());

		System.out.println("\nWhat would you like to edit?");
		System.out.println("1. Equipment Name");
		System.out.println("2. Category");
		System.out.println("3. Description");
		System.out.println("4. Total Quantity");
		System.out.println("5. Back");
		System.out.print("\nEnter choice: ");

		int choice = readInt();

		switch (choice) {

		case 1:
			System.out.print("\nNew Equipment Name: ");
			String newName = scanner.nextLine().trim();

			if (newName.isEmpty()) {
				System.out.println("\nName cannot be empty.");
				return;
			}

			equipment.setName(newName);
			System.out.println("\nEquipment name updated successfully!");
			break;

		case 2:
			System.out.print("\nNew Category: ");
			String newCategory = scanner.nextLine().trim();

			if (newCategory.isEmpty()) {
				System.out.println("\nCategory cannot be empty.");
				return;
			}

			equipment.setCategory(newCategory);
			System.out.println("\nCategory updated successfully!");
			break;

		case 3:
			System.out.print("\nNew Description: ");
			String newDescription = scanner.nextLine().trim();

			equipment.setDescription(newDescription);
			System.out.println("\nDescription updated successfully!");
			break;

		case 4:
			System.out.print("\nNew Total Quantity: ");
			int newTotal = readInt();

			if (newTotal < 0) {
				System.out.println("\nEnter a valid number.");
				return;
			}

			if (!equipment.setTotalQuantity(newTotal)) {
				System.out.println(
						"\nCannot set total quantity below the combined " + "borrowed and damaged quantities.");
				return;
			}

			System.out.println("\nTotal quantity updated successfully!");
			break;

		case 5:
			return;

		default:
			System.out.println("\nInvalid choice.");
			return;
		}

		saveAll();
	}

	private static void deleteEquipment() {

		System.out.println("\n========== DELETE EQUIPMENT ==========");

		System.out.print("\nEnter Equipment ID to Delete: ");
		String equipmentID = scanner.nextLine().trim();

		Equipment equipment = equipmentManager.searchEquipment(equipmentID);

		if (equipment == null) {
			System.out.println("\nEquipment not found.");
			return;
		}

		if (equipment.hasActiveBorrowing()) {

			System.out.println("\nCannot delete equipment!");
			System.out.println("\nThis equipment currently has active borrowing records.");
			System.out.println("\nPlease wait until all borrowed quantities");
			System.out.println("have been returned.");

			return;
		}

		System.out.print("\nAre you sure you want to delete this equipment? (Y/N): ");

		String confirmation = scanner.nextLine().trim();

		if (confirmation.equalsIgnoreCase("Y")) {

			if (equipmentManager.deleteEquipment(equipmentID)) {

				saveAll();
				System.out.println("\nEquipment deleted successfully!");

			} else {
				System.out.println("\nCannot delete equipment.");
			}

		} else {
			System.out.println("\nDeletion cancelled.");
		}
	}

	private static void searchEquipment() {

		System.out.println("\n========== SEARCH EQUIPMENT ==========");
		System.out.print("Enter Equipment ID or Name: ");

		String keyword = scanner.nextLine().trim();

		Equipment equipment = equipmentManager.searchEquipment(keyword);

		if (equipment == null) {
			equipment = equipmentManager.searchEquipmentByName(keyword);
		}

		if (equipment == null) {
			System.out.println("\nEquipment not found.");
			return;
		}

		System.out.println("\nEquipment ID: " + equipment.getEquipmentID());
		System.out.println("Name: " + equipment.getName());
		System.out.println("Category: " + displayCategory(equipment.getCategory()));
		System.out.println("Description: " + equipment.getDescription());
		System.out.println("Total: " + equipment.getTotalQuantity());
		System.out.println("Available: " + equipment.getAvailableQuantity());
		System.out.println("Borrowed: " + equipment.getBorrowedQuantity());
		System.out.println("Damaged: " + equipment.getDamagedQuantity());
	}

	private static void reviewBorrowingRequests() {

		boolean back = false;

		while (!back) {

			System.out.println("\n==================================================");
			System.out.println("             REVIEW BORROWING REQUESTS");
			System.out.println("==================================================");

			System.out.printf("%-15s %-30s %-15s %8s %-18s%n", "REQUEST ID", "STUDENT NAME", "DATE", "ITEMS", "STATUS");

			printTableLine(92);

			for (BorrowRequest request : borrowingManager.getAllRequests()) {

				System.out.printf("%-15s %-30s %-15s %8d %-18s%n", fitText(request.getRequestID(), 15),
						fitText(request.getStudentName(), 30), fitText(request.getRequestDate(), 15),
						request.getItems().size(), fitText(request.getStatus(), 18));
			}

			printTableLine(92);

			System.out.println("\n--------------------------------------------------");
			System.out.println("ACTIONS");
			System.out.println("--------------------------------------------------");
			System.out.println("1. View Request");
			System.out.println("2. Back");
			System.out.print("\nEnter choice: ");

			int choice = readInt();

			switch (choice) {

			case 1:
				viewBorrowingRequest();
				break;

			case 2:
				back = true;
				break;

			default:
				System.out.println("\nInvalid choice.");
			}
		}
	}

	private static void viewBorrowingRequest() {

		System.out.print("\nEnter Request ID: ");
		String requestID = scanner.nextLine().trim();

		BorrowRequest request = borrowingManager.searchRequest(requestID);

		if (request == null) {
			System.out.println("\nRequest not found.");
			return;
		}

		System.out.println("\n==================================================");
		System.out.println("                 REQUEST DETAILS");
		System.out.println("==================================================");

		System.out.println("Request ID: " + request.getRequestID());
		System.out.println("Student Name: " + request.getStudentName());
		System.out.println("Student ID: " + request.getStudentID());
		System.out.println("Request Date: " + request.getRequestDate());

		displayRequestItems(request);

		if (!request.getStatus().equals("Pending")) {
			System.out.println("\nThis request has already been processed.");
			displayRequestSummary(request);
			return;
		}

		System.out.println("\n1. Approve/Reject Items");
		System.out.println("2. Back");
		System.out.print("\nEnter choice: ");

		int choice = readInt();

		if (choice == 1) {
			processRequestItems(request);
		}
	}

	private static void displayRequestItems(BorrowRequest request) {

		System.out.println("\nEQUIPMENT REQUESTED");

		System.out.printf("%-" + ID_WIDTH + "s %-" + NAME_WIDTH + "s %12s %-18s%n", "ID", "EQUIPMENT NAME", "QUANTITY",
				"ACTION");

		printTableLine(76);

		for (BorrowRequestItem item : request.getItems()) {

			String name = getRequestEquipmentName(item);

			System.out.printf("%-" + ID_WIDTH + "s %-" + NAME_WIDTH + "s %12d %-18s%n",
					fitText(item.getEquipmentID(), ID_WIDTH), fitText(name, NAME_WIDTH), item.getQuantity(),
					fitText(item.getApprovalStatus(), 18));
		}

		printTableLine(76);
	}

	private static void processRequestItems(BorrowRequest request) {

		while (request.getStatus().equals("Pending")) {

			BorrowRequestItem pendingItem = null;

			for (BorrowRequestItem item : request.getItems()) {
				if (item.getApprovalStatus().equals("Pending")) {
					pendingItem = item;
					break;
				}
			}

			if (pendingItem == null) {
				break;
			}

			String itemID = pendingItem.getEquipmentID();
			String equipmentName = getRequestEquipmentName(pendingItem);

			System.out.println("\n----------------------------------------");
			System.out.println("Equipment ID: " + itemID);
			System.out.println("Equipment Name: " + equipmentName);
			System.out.println("Requested Quantity: " + pendingItem.getQuantity());
			System.out.println("----------------------------------------");

			Equipment equipment = null;

			if (!pendingItem.isOther()) {
				equipment = equipmentManager.searchEquipment(itemID);

				if (equipment == null) {
					System.out.println("\nEquipment not found.");
					return;
				}

				System.out.println("\nAvailable Quantity: " + equipment.getAvailableQuantity());
			}

			System.out.println("\n1. Approve");
			System.out.println("2. Reject");
			System.out.println("3. Back");
			System.out.print("\nEnter choice: ");

			int choice = readInt();

			if (choice == 1) {

				// For OTHER requests, check the inventory only when approving.
				if (pendingItem.isOther()) {

					equipment = findEquipmentByExactName(pendingItem.getEquipmentName());

					if (equipment == null) {
						System.out.println("\nEquipment is not yet registered in the inventory.");
						System.out.println("Please physically verify and add it through Manage Equipment first.");
						return;
					}

					// Link the requested item to its actual inventory ID.
					if (!borrowingManager.linkOtherItem(request.getRequestID(), itemID, equipment.getEquipmentID())) {

						System.out.println("\nUnable to link the requested equipment.");
						return;
					}

					saveAll();

					itemID = equipment.getEquipmentID();

					System.out.println("\nEquipment verified and linked!");
					System.out.println("Inventory ID: " + itemID);
				}

				if (borrowingManager.approveItem(request.getRequestID(), itemID)) {

					System.out.println("\n" + equipment.getName() + " request approved!");
					saveAll();

				} else {
					System.out.println("\nUnable to approve request. Check available quantity.");
				}

			} else if (choice == 2) {

				System.out.println("\nSelect Rejection Reason:");
				System.out.println("1. Unverified Equipment");
				System.out.println("2. Equipment Unavailable");
				System.out.println("3. Invalid Request Information");
				System.out.print("\nEnter choice: ");

				int reasonChoice = readInt();
				String reason;

				switch (reasonChoice) {
				case 1:
					reason = "Unverified Equipment";
					break;

				case 2:
					reason = "Equipment Unavailable";
					break;

				case 3:
					reason = "Invalid Request Information";
					break;

				default:
					System.out.println("\nInvalid choice. Rejection cancelled.");
					continue;
				}

				if (borrowingManager.rejectItem(request.getRequestID(), itemID)) {

					pendingItem.setRejectionReason(reason);

					System.out.println("\n" + equipmentName + " request rejected!");
					System.out.println("Rejection Reason: " + reason);

					saveAll();

				} else {
					System.out.println("\nUnable to reject request.");
				}

			} else if (choice == 3) {
				return;

			} else {
				System.out.println("\nInvalid choice.");
			}
		}

		if (!request.getStatus().equals("Pending")) {
			saveAll();
			displayRequestSummary(request);
		}
	}

	private static void displayRequestSummary(BorrowRequest request) {

		System.out.println("\n==================================================");
		System.out.println("                 REQUEST SUMMARY");
		System.out.println("==================================================");

		System.out.println("Request ID: " + request.getRequestID());

		System.out.printf("%-" + NAME_WIDTH + "s %12s %-18s%n", "EQUIPMENT NAME", "QUANTITY", "STATUS");

		printTableLine(64);

		for (BorrowRequestItem item : request.getItems()) {

			String name = getRequestEquipmentName(item);

			System.out.printf("%-" + NAME_WIDTH + "s %12d %-18s%n", fitText(name, NAME_WIDTH), item.getQuantity(),
					fitText(item.getApprovalStatus(), 18));
		}

		printTableLine(64);

		System.out.println("\nOverall Request Status: " + request.getStatus());

		String transactionID = borrowingManager.getTransactionIDForRequest(request.getRequestID());

		if (transactionID != null) {
			System.out.println("Transaction ID: " + transactionID);
		}
	}

	private static void recordEquipmentReturn() {

		boolean back = false;

		while (!back) {

			System.out.println("\n==================================================");
			System.out.println("              RECORD EQUIPMENT RETURN");
			System.out.println("==================================================");

			displayBorrowedTransactions();

			System.out.println("\n--------------------------------------------------");
			System.out.println("1. View Transaction");
			System.out.println("2. Back");
			System.out.print("\nEnter choice: ");

			int choice = readInt();

			switch (choice) {

			case 1:
				viewTransactionForReturn();
				break;

			case 2:
				back = true;
				break;

			default:
				System.out.println("\nInvalid choice.");
			}
		}
	}

	private static void displayBorrowedTransactions() {

		System.out.printf("%-18s %-30s %-15s %-18s%n", "TRANSACTION ID", "STUDENT NAME", "DATE", "STATUS");

		printTableLine(85);

		for (Transaction transaction : transactionManager.getAllTransactions()) {

			if (transaction.getStatus().equals("Borrowed")) {

				BorrowRequest request = transaction.getRequest();

				System.out.printf("%-18s %-30s %-15s %-18s%n", fitText(transaction.getTransactionID(), 18),
						fitText(request.getStudentName(), 30), fitText(transaction.getTransactionDate(), 15),
						fitText(transaction.getStatus(), 18));
			}
		}

		printTableLine(85);
	}

	private static void viewTransactionForReturn() {

		System.out.print("\nEnter Transaction ID: ");
		String transactionID = scanner.nextLine().trim();

		Transaction transaction = transactionManager.searchTransaction(transactionID);

		if (transaction == null || !transaction.getStatus().equals("Borrowed")) {

			System.out.println("\nBorrowed transaction not found.");
			return;
		}

		BorrowRequest request = transaction.getRequest();

		System.out.println("\n==================================================");
		System.out.println("              TRANSACTION DETAILS");
		System.out.println("==================================================");

		System.out.println("Transaction ID: " + transaction.getTransactionID());
		System.out.println("Student Name: " + request.getStudentName());
		System.out.println("Student ID: " + request.getStudentID());

		System.out.println("\nBORROWED EQUIPMENT");

		System.out.printf("%-" + ID_WIDTH + "s %-" + NAME_WIDTH + "s %12s%n", "ID", "EQUIPMENT NAME", "BORROWED");

		printTableLine(56);

		for (BorrowRequestItem item : request.getItems()) {

			if (!item.getApprovalStatus().equals("Approved")) {
				continue;
			}

			String name = getRequestEquipmentName(item);

			System.out.printf("%-" + ID_WIDTH + "s %-" + NAME_WIDTH + "s %12d%n",
					fitText(item.getEquipmentID(), ID_WIDTH), fitText(name, NAME_WIDTH), item.getQuantity());
		}

		printTableLine(56);

		System.out.println("\n--------------------------------------------------");
		System.out.println("RECORD RETURN");
		System.out.println("--------------------------------------------------");

		for (BorrowRequestItem item : request.getItems()) {

			if (!item.getApprovalStatus().equals("Approved") || item.getReturnCondition() != null) {
				continue;
			}

			Equipment equipment = equipmentManager.searchEquipment(item.getEquipmentID());

			String name = getRequestEquipmentName(item);

			if (equipment == null) {
				System.out.println("\nEquipment not found: " + name);
				return;
			}

			System.out.println("\nEquipment: " + name);
			System.out.println("Borrowed Quantity: " + item.getQuantity());

			System.out.print("Good Quantity: ");
			int good = readInt();

			System.out.print("Damaged Quantity: ");
			int damaged = readInt();

			if (good < 0 || damaged < 0 || good + damaged != item.getQuantity()) {

				System.out.println("\nInvalid return quantities. Please try again.");

				good = -1;
			}

			while (good < 0) {

				System.out.print("Good Quantity: ");
				good = readInt();

				System.out.print("Damaged Quantity: ");
				damaged = readInt();

				if (good < 0 || damaged < 0 || good + damaged != item.getQuantity()) {

					System.out.println("\nGood and Damaged quantities must equal " + "the borrowed quantity.");

					good = -1;
				}
			}

			boolean recorded = transactionManager.recordItemReturn(transactionID, item.getEquipmentID(), good, damaged,
					equipmentManager);

			if (!recorded) {
				System.out.println("\nUnable to record return for " + name + ".");
				return;
			}

			saveAll();
		}

		if (transaction.getStatus().equals("Returned")) {

			System.out.println("\n--------------------------------------------------");
			System.out.println("Return successfully recorded!");
			System.out.println("Transaction Status: Returned");
			System.out.println("--------------------------------------------------");

		} else {
			System.out.println("\nSome equipment items still need to be returned.");
		}
	}

	private static void transactionHistory() {

		boolean back = false;

		while (!back) {

			displayTransactionHistoryList();

			System.out.println("\n==================================================");
			System.out.println("1. Search Transaction / Student");
			System.out.println("2. Filter by Status");
			System.out.println("3. View Transaction Details");
			System.out.println("4. Back");
			System.out.println("==================================================");
			System.out.print("\nEnter choice: ");

			int choice = readInt();

			switch (choice) {

			case 1:
				searchTransactionHistory();
				break;

			case 2:
				filterTransactionHistory();
				break;

			case 3:
				viewTransactionDetails();
				break;

			case 4:
				System.out.println("\nReturning to Laboratory Personnel Menu...");
				back = true;
				break;

			default:
				System.out.println("\nInvalid choice.");
			}
		}
	}

	private static void displayTransactionHistoryList() {

		System.out.println("\n============================================================");
		System.out.println("                    TRANSACTION HISTORY");
		System.out.println("============================================================");

		printTransactionHeader();

		for (Transaction transaction : transactionManager.getAllTransactions()) {

			printTransactionRow(transaction);
		}

		printTableLine(85);
	}

	private static void printTransactionHeader() {

		System.out.printf("%-18s %-30s %-15s %-18s%n", "TRANSACTION ID", "STUDENT NAME", "DATE", "STATUS");

		printTableLine(85);
	}

	private static void searchTransactionHistory() {

		System.out.print("\nEnter Transaction ID, Student Name, or Student ID: ");

		String keyword = scanner.nextLine().trim().toLowerCase();

		System.out.println("\nSearch Results:");

		printTransactionHeader();

		boolean found = false;

		for (Transaction transaction : transactionManager.getAllTransactions()) {

			BorrowRequest request = transaction.getRequest();

			if (transaction.getTransactionID().toLowerCase().contains(keyword)
					|| request.getStudentName().toLowerCase().contains(keyword)
					|| request.getStudentID().toLowerCase().contains(keyword)) {

				printTransactionRow(transaction);
				found = true;
			}
		}

		if (!found) {
			System.out.println("No matching transactions found.");
		}

		printTableLine(85);
	}

	private static void filterTransactionHistory() {

		System.out.println("\n========== FILTER BY STATUS ==========");
		System.out.println("1. All");
		System.out.println("2. Borrowed");
		System.out.println("3. Returned");
		System.out.print("\nEnter choice: ");

		int choice = readInt();

		String selectedStatus;

		switch (choice) {

		case 1:
			selectedStatus = "All";
			break;

		case 2:
			selectedStatus = "Borrowed";
			break;

		case 3:
			selectedStatus = "Returned";
			break;

		default:
			System.out.println("\nInvalid choice.");
			return;
		}

		System.out.println("\nFiltered Transactions:");

		printTransactionHeader();

		for (Transaction transaction : transactionManager.getAllTransactions()) {

			if (selectedStatus.equals("All") || transaction.getStatus().equals(selectedStatus)) {

				printTransactionRow(transaction);
			}
		}

		printTableLine(85);
	}

	private static void printTransactionRow(Transaction transaction) {

		BorrowRequest request = transaction.getRequest();

		System.out.printf("%-18s %-30s %-15s %-18s%n", fitText(transaction.getTransactionID(), 18),
				fitText(request.getStudentName(), 30), fitText(transaction.getTransactionDate(), 15),
				fitText(transaction.getStatus(), 18));
	}

	private static void viewTransactionDetails() {

		System.out.print("\nEnter Transaction ID: ");
		String transactionID = scanner.nextLine().trim();

		Transaction transaction = transactionManager.searchTransaction(transactionID);

		if (transaction == null) {
			System.out.println("\nTransaction not found.");
			return;
		}

		BorrowRequest request = transaction.getRequest();

		System.out.println("\n==================================================");
		System.out.println("                 TRANSACTION DETAILS");
		System.out.println("==================================================");

		System.out.println("Transaction ID : " + transaction.getTransactionID());
		System.out.println("Request ID     : " + request.getRequestID());
		System.out.println("Student Name   : " + request.getStudentName());
		System.out.println("Student ID     : " + request.getStudentID());
		System.out.println("Borrow Date    : " + transaction.getTransactionDate());
		System.out.println("Return Date    : " + transaction.getReturnDate());

		System.out.println("\nEQUIPMENT DETAILS");

		System.out.printf("%-" + ID_WIDTH + "s %-" + NAME_WIDTH + "s %10s %10s %10s%n", "ID", "EQUIPMENT NAME",
				"BORROWED", "RETURNED", "DAMAGED");

		printTableLine(76);

		for (BorrowRequestItem item : request.getItems()) {

			if (!item.getApprovalStatus().equals("Approved")) {
				continue;
			}

			String name = getRequestEquipmentName(item);

			int returned = 0;
			int damaged = 0;

			String condition = item.getReturnCondition();

			if (condition != null) {
				returned = extractQuantity(condition, "Good");
				damaged = extractQuantity(condition, "Damaged");
			}

			System.out.printf("%-" + ID_WIDTH + "s %-" + NAME_WIDTH + "s %10d %10d %10d%n",
					fitText(item.getEquipmentID(), ID_WIDTH), fitText(name, NAME_WIDTH), item.getQuantity(), returned,
					damaged);
		}

		printTableLine(76);

		System.out.println("\nTRANSACTION STATUS: " + transaction.getStatus());
		System.out.println("==================================================");

		System.out.print("\nPress Enter to continue...");
		scanner.nextLine();
	}

	private static int extractQuantity(String condition, String type) {

		try {

			String[] parts = condition.split(",");

			for (String part : parts) {

				if (part.trim().startsWith(type + ":")) {

					return Integer.parseInt(part.substring(part.indexOf(":") + 1).trim());
				}
			}

		} catch (NumberFormatException e) {
			return 0;
		}

		return 0;
	}

	private static void saveAll() {

		fileManager.saveEquipment(equipmentManager);
		fileManager.saveRequests(borrowingManager);
		fileManager.saveTransactions(transactionManager);
	}

	private static int readInt() {

		while (true) {

			String input = scanner.nextLine().trim();

			try {
				return Integer.parseInt(input);

			} catch (NumberFormatException e) {
				System.out.print("Enter a valid number: ");
			}
		}
	}

	// ========================= GUI METHODS =========================

	private static final Color NAVY = new Color(42, 61, 87);
	private static final Color BLUE = new Color(125, 151, 184);
	private static final Color PALE = new Color(218, 246, 250);
	private static final Color BG = new Color(245, 248, 252);
	private static final Color WHITE = Color.WHITE;
	private static JPanel contentPanel;
	private static CardLayout contentLayout;

	private static void showRoleSelection() {
		frame = new JFrame("Chemistry Laboratory Equipment System");
		frame.setSize(1250, 780);
		frame.setMinimumSize(new Dimension(1000, 650));
		frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
		frame.addWindowListener(new WindowAdapter() {
			@Override public void windowClosing(WindowEvent e) { saveAll(); frame.dispose(); }
		});
		frame.setLocationRelativeTo(null);
		JPanel root = new JPanel(new GridBagLayout());
		root.setBackground(WHITE);
		JPanel body = new JPanel();
		body.setOpaque(false);
		body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
		JLabel title = new JLabel("<html><center>Chemistry Laboratory Equipment<br>System</center></html>");
		title.setFont(new Font("Arial", Font.BOLD,  forty()));
		title.setForeground(NAVY); title.setAlignmentX(Component.CENTER_ALIGNMENT);
		JLabel subtitle = new JLabel("Choose your role to continue");
		subtitle.setFont(new Font("Arial", Font.PLAIN, 20)); subtitle.setForeground(WHITE);
		JPanel pill = new JPanel(new GridBagLayout()); pill.setBackground(BLUE);
		pill.setPreferredSize(new Dimension(350, 55)); pill.setMaximumSize(new Dimension(350, 55));
		pill.setAlignmentX(Component.CENTER_ALIGNMENT); pill.add(subtitle);
		JPanel cards = new JPanel(new GridLayout(1, 2, 65, 0)); cards.setOpaque(false);
		cards.setPreferredSize(new Dimension(900, 340)); cards.setMaximumSize(new Dimension(900, 340));
		cards.add(roleCard("Student", "Browse equipment and<br>submit borrowing requests.", "Continue as student", () -> showStudentDashboard()));
		cards.add(roleCard("Laboratory personnel", "Manage records,<br>review requests, record returns.", "Continue as personnel", () -> personnelLoginGUI()));
		body.add(title); body.add(Box.createVerticalStrut(28)); body.add(pill);
		body.add(Box.createVerticalStrut(38)); body.add(cards);
		root.add(body); frame.setContentPane(root); frame.setVisible(true);
	}

	private static int forty() { return 40; }

	private static JPanel roleCard(String heading, String description, String buttonText, Runnable action) {
		GradientPanel card = new GradientPanel();
		card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
		card.setBorder(BorderFactory.createEmptyBorder(24, 25, 24, 25));
		JLabel h = new JLabel(heading); h.setFont(new Font("Arial", Font.BOLD, 27)); h.setAlignmentX(Component.CENTER_ALIGNMENT);
		JLabel d = new JLabel("<html><center>" + description + "</center></html>");
		d.setFont(new Font("Arial", Font.PLAIN, 23)); d.setAlignmentX(Component.CENTER_ALIGNMENT);
		JButton b = darkButton(buttonText); b.setAlignmentX(Component.CENTER_ALIGNMENT); b.addActionListener(e -> action.run());
		card.add(h); card.add(Box.createVerticalGlue()); card.add(d); card.add(Box.createVerticalGlue()); card.add(b);
		return card;
	}

	private static JButton darkButton(String text) {
		JButton b = new JButton(text); b.setFont(new Font("Arial", Font.BOLD, 15));
		b.setForeground(WHITE); b.setBackground(NAVY); b.setFocusPainted(false);
		b.setBorder(BorderFactory.createEmptyBorder(11, 20, 11, 20)); b.setCursor(new Cursor(Cursor.HAND_CURSOR));
		return b;
	}

	private static JButton actionButton(String text) {
		JButton b = new JButton(text); b.setFont(new Font("Arial", Font.BOLD, 13));
		b.setFocusPainted(false); b.setCursor(new Cursor(Cursor.HAND_CURSOR)); return b;
	}

	private static JPanel gradientCard() {
		GradientPanel p = new GradientPanel(); p.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
		return p;
	}

	private static JLabel heading(String text) {
		JLabel l = new JLabel(text); l.setFont(new Font("Arial", Font.BOLD, 24)); l.setForeground(NAVY); return l;
	}

	private static JLabel fieldLabel(String text) {
		JLabel l = new JLabel(text); l.setFont(new Font("Arial", Font.PLAIN, 15)); return l;
	}

	private static JTextField roundedField(int columns) {
		JTextField f = new JTextField(columns); f.setFont(new Font("Arial", Font.PLAIN, 15));
		f.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(220,225,232)), BorderFactory.createEmptyBorder(8, 12, 8, 12)));
		return f;
	}

	private static JScrollPane tableScroll(JTable table) {
		table.setRowHeight( thirty()); table.setFont(new Font("Arial", Font.PLAIN, 14));
		table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
		table.getTableHeader().setBackground(new Color(235, 240, 247));
		table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); table.setFillsViewportHeight(true);
		JScrollPane s = new JScrollPane(table); s.setBorder(BorderFactory.createLineBorder(new Color(215,222,231))); return s;
	}

	private static int thirty() { return 34; }

	private static void installWorkspace(String role, String activePage) {
		JPanel root = new JPanel(new BorderLayout()); root.setBackground(BG);
		JPanel top = new JPanel(new BorderLayout()); top.setBackground(NAVY); top.setBorder(BorderFactory.createEmptyBorder(18, 25, 18, 25));
		JLabel brand = new JLabel(role); brand.setForeground(WHITE); brand.setFont(new Font("Arial", Font.BOLD, 25));
		JButton switchRole = new JButton("Switch role"); switchRole.setForeground(WHITE); switchRole.setOpaque(false); switchRole.setContentAreaFilled(false); switchRole.setBorderPainted(false);
		switchRole.setFont(new Font("Arial", Font.PLAIN, 15)); switchRole.addActionListener(e -> { saveAll(); showRoleSelection(); });
		top.add(brand, BorderLayout.WEST); top.add(switchRole, BorderLayout.EAST); root.add(top, BorderLayout.NORTH);
		contentLayout = new CardLayout(); contentPanel = new JPanel(contentLayout); contentPanel.setBackground(BG);
		root.add(contentPanel, BorderLayout.CENTER);
		frame.setContentPane(root); frame.revalidate(); frame.repaint();
	}

	private static void showStudentDashboard() {
		installWorkspace("Student", "Student");
		JPanel page = new JPanel(new GridBagLayout()); page.setBackground(BG);
		JPanel split = new JPanel(new GridLayout(1,2,25,0)); split.setBackground(BG); split.setBorder(BorderFactory.createEmptyBorder(25,25,25,25));
		JPanel inventory = gradientCard(); inventory.setLayout(new BorderLayout(12,12));
		JPanel invTop = new JPanel(new BorderLayout(10,5)); invTop.setOpaque(false);
		invTop.add(heading("Available equipment"), BorderLayout.WEST);
		JTextField search = roundedField(15); search.setToolTipText("Search by Equipment ID or name"); invTop.add(search, BorderLayout.EAST);
		String[] cols = {"ID", "Name", "Category", "Available", "Status"};
		DefaultTableModel model = new DefaultTableModel(cols,0) { public boolean isCellEditable(int r,int c){return false;} };
		JTable table = new JTable(model); Runnable refresh = () -> { model.setRowCount(0); ArrayList<Equipment> list = new ArrayList<>(equipmentManager.getAllEquipment()); list.sort(Comparator.comparing(Equipment::getEquipmentID)); String q=search.getText().trim().toLowerCase(); for(Equipment x:list){ if(q.isEmpty() || x.getEquipmentID().toLowerCase().contains(q) || x.getName().toLowerCase().contains(q)){ model.addRow(new Object[]{x.getEquipmentID(),x.getName(),displayCategory(x.getCategory()),x.getAvailableQuantity(),x.getAvailableQuantity()>0?"Available":"Unavailable"}); }} };
		refresh.run(); search.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){public void insertUpdate(javax.swing.event.DocumentEvent e){refresh.run();} public void removeUpdate(javax.swing.event.DocumentEvent e){refresh.run();} public void changedUpdate(javax.swing.event.DocumentEvent e){refresh.run();}});
		inventory.add(invTop,BorderLayout.NORTH); inventory.add(tableScroll(table),BorderLayout.CENTER);
		JPanel request = gradientCard(); request.setLayout(new BoxLayout(request,BoxLayout.Y_AXIS));
		request.add(heading("Borrow request")); request.add(Box.createVerticalStrut(18));
		JTextField studentName=roundedField(18), studentID=roundedField(18), equipmentID=roundedField(18), quantity=roundedField(18);
		addFormField(request,"Name",studentName); addFormField(request,"Student ID",studentID); addFormField(request,"Equipment ID (or OTHER)",equipmentID); addFormField(request,"Quantity",quantity);
		JButton submit=darkButton("Submit request"); submit.setAlignmentX(Component.CENTER_ALIGNMENT);
		submit.addActionListener(e -> submitStudentRequest(studentName.getText(),studentID.getText(),equipmentID.getText(),quantity.getText(),refresh));
		request.add(Box.createVerticalStrut(12)); request.add(submit);
		JButton status=actionButton("Check request status"); status.setAlignmentX(Component.CENTER_ALIGNMENT); status.addActionListener(e -> checkStudentStatus()); request.add(Box.createVerticalStrut(12)); request.add(status);
		JLabel note=new JLabel("<html><center>After submitting, check your request status<br>with your Student ID.</center></html>"); note.setAlignmentX(Component.CENTER_ALIGNMENT); request.add(Box.createVerticalStrut(12)); request.add(note);
		split.add(inventory); split.add(request); page.add(split); contentPanel.add(page,"student"); frame.setContentPane(wrapTopOnly("Student",page)); frame.revalidate(); frame.repaint();
	}

	private static JPanel wrapTopOnly(String role, JPanel page) {
		JPanel root=new JPanel(new BorderLayout()); root.setBackground(BG); JPanel top=new JPanel(new BorderLayout()); top.setBackground(NAVY); top.setBorder(BorderFactory.createEmptyBorder(18,25,18,25));
		JLabel label=new JLabel(role); label.setForeground(WHITE); label.setFont(new Font("Arial",Font.BOLD,25)); JButton sw=new JButton("Switch role"); sw.setForeground(WHITE); sw.setOpaque(false); sw.setContentAreaFilled(false); sw.setBorderPainted(false); sw.addActionListener(e->{saveAll();showRoleSelection();}); top.add(label,BorderLayout.WEST);top.add(sw,BorderLayout.EAST);root.add(top,BorderLayout.NORTH);root.add(page,BorderLayout.CENTER);return root;
	}

	private static void addFormField(JPanel panel,String label,JTextField field){ panel.add(fieldLabel(label)); panel.add(Box.createVerticalStrut(5)); field.setMaximumSize(new Dimension(Integer.MAX_VALUE,38)); panel.add(field); panel.add(Box.createVerticalStrut(12)); }

	private static void submitStudentRequest(String name,String sid,String id,String qtyText,Runnable refresh){
		name=name.trim();sid=sid.trim();id=id.trim(); if(name.isEmpty()||sid.isEmpty()||id.isEmpty()){message("Complete all student and equipment fields.");return;}
		int qty; try{qty=Integer.parseInt(qtyText.trim());}catch(Exception ex){message("Enter a valid quantity.");return;} if(qty<=0){message("Quantity must be greater than zero.");return;}
		BorrowRequest request=new BorrowRequest("",sid,name,LocalDate.now().format(DATE_FORMAT));
		if(id.equalsIgnoreCase("OTHER")){String otherName=JOptionPane.showInputDialog(frame,"Enter equipment name:");if(otherName==null||otherName.trim().isEmpty())return;if(findEquipmentByExactName(otherName)!=null){message("This equipment is already in the inventory. Use its Equipment ID.");return;}request.addItem(new BorrowRequestItem("OTHER-1",otherName.trim(),qty));}
		else{Equipment eq=equipmentManager.searchEquipment(id);if(eq==null){message("Equipment ID not found.");return;}if(qty>eq.getAvailableQuantity()){message("Requested quantity exceeds available quantity ("+eq.getAvailableQuantity()+").");return;}request.addItem(new BorrowRequestItem(eq.getEquipmentID(),qty));}
		if(borrowingManager.submitRequest(request)){saveAll();message("Request submitted successfully!\nRequest ID: "+request.getRequestID()+"\nStatus: Pending");if(refresh!=null)refresh.run();}else message("Unable to submit request.");
	}

	private static void checkStudentStatus(){String sid=JOptionPane.showInputDialog(frame,"Enter your Student ID:");if(sid==null||sid.trim().isEmpty())return;StringBuilder out=new StringBuilder();boolean found=false;for(BorrowRequest r:borrowingManager.getAllRequests()){if(r.getStudentID().equalsIgnoreCase(sid.trim())){found=true;out.append("Request ID: ").append(r.getRequestID()).append("\nDate: ").append(r.getRequestDate()).append("\nStatus: ").append(r.getStatus()).append("\n");for(BorrowRequestItem item:r.getItems()){out.append(" • ").append(getRequestEquipmentName(item)).append(" x ").append(item.getQuantity()).append(" — ").append(item.getApprovalStatus());if("Rejected".equalsIgnoreCase(item.getApprovalStatus()))out.append(" ( ").append(item.getRejectionReason()).append(" )");out.append("\n");}String tx=borrowingManager.getTransactionIDForRequest(r.getRequestID());if(tx!=null)out.append("Transaction ID: ").append(tx).append("\n");out.append("\n----------------------\n");}}if(!found)out.append("No requests found for that Student ID.");JTextArea area=new JTextArea(out.toString(),18,45);area.setEditable(false);JOptionPane.showMessageDialog(frame,new JScrollPane(area),"Request status",JOptionPane.INFORMATION_MESSAGE);}

	private static void personnelLoginGUI(){JTextField user=roundedField(18);JPasswordField pass=new JPasswordField(18);Object[] fields={"Username",user,"Password",pass};int result=JOptionPane.showConfirmDialog(frame,fields,"Laboratory Personnel Login",JOptionPane.OK_CANCEL_OPTION);if(result==JOptionPane.OK_OPTION){if(USERNAME.equals(user.getText().trim())&&PASSWORD.equals(new String(pass.getPassword()))){showPersonnelDashboard("Dashboard");}else message("Invalid username or password.");}}

	private static void showPersonnelDashboard(String selected){
		JPanel root=new JPanel(new BorderLayout());root.setBackground(BG);JPanel top=new JPanel(new BorderLayout());top.setBackground(NAVY);top.setBorder(BorderFactory.createEmptyBorder(15,22,15,22));JLabel title=new JLabel("Laboratory personnel");title.setFont(new Font("Arial",Font.BOLD,24));title.setForeground(WHITE);JButton sw=new JButton("Switch role");sw.setForeground(WHITE);sw.setOpaque(false);sw.setContentAreaFilled(false);sw.setBorderPainted(false);sw.addActionListener(e->{saveAll();showRoleSelection();});top.add(title,BorderLayout.WEST);top.add(sw,BorderLayout.EAST);root.add(top,BorderLayout.NORTH);
		JPanel side=new JPanel();side.setBackground(NAVY);side.setLayout(new BoxLayout(side,BoxLayout.Y_AXIS));side.setPreferredSize(new Dimension(230,0));side.setBorder(BorderFactory.createEmptyBorder(25,12,15,12));
		String[] pages={"Dashboard","Manage equipment","Review requests","Record return","Transaction history"};for(String p:pages){JButton b=new JButton(p);b.setMaximumSize(new Dimension(205,45));b.setAlignmentX(Component.CENTER_ALIGNMENT);b.setForeground(WHITE);b.setBackground(p.equals(selected)?new Color(83,111,145):NAVY);b.setBorderPainted(false);b.setFocusPainted(false);b.setHorizontalAlignment(SwingConstants.LEFT);b.addActionListener(e->showPersonnelDashboard(p));side.add(b);side.add(Box.createVerticalStrut(10));}
		JButton logout=new JButton("Logout");logout.setMaximumSize(new Dimension(205,42));logout.setAlignmentX(Component.CENTER_ALIGNMENT);logout.addActionListener(e->{saveAll();showRoleSelection();});side.add(Box.createVerticalGlue());side.add(logout);root.add(side,BorderLayout.WEST);
		JPanel main=new JPanel(new BorderLayout());main.setBackground(BG);main.setBorder(BorderFactory.createEmptyBorder(25,25,25,25));switch(selected){case "Manage equipment":main.add(buildManageEquipment(),BorderLayout.CENTER);break;case "Review requests":main.add(buildReviewRequests(),BorderLayout.CENTER);break;case "Record return":main.add(buildRecordReturn(),BorderLayout.CENTER);break;case "Transaction history":main.add(buildTransactionHistory(),BorderLayout.CENTER);break;default:main.add(buildOverview(),BorderLayout.CENTER);}
		root.add(main,BorderLayout.CENTER);frame.setContentPane(root);frame.revalidate();frame.repaint();
	}

	private static JPanel buildOverview(){JPanel p=new JPanel(new BorderLayout(15,20));p.setOpaque(false);p.add(heading("Dashboard overview"),BorderLayout.NORTH);JPanel cards=new JPanel(new GridLayout(1,3,18,0));cards.setOpaque(false);int total=equipmentManager.getAllEquipment().size(),pending=0,borrowed=0;for(BorrowRequest r:borrowingManager.getAllRequests())if("Pending".equalsIgnoreCase(r.getStatus()))pending++;for(Transaction t:transactionManager.getAllTransactions())if("Borrowed".equalsIgnoreCase(t.getStatus()))borrowed++;cards.add(statCard("Equipment records",String.valueOf(total)));cards.add(statCard("Pending requests",String.valueOf(pending)));cards.add(statCard("Active transactions",String.valueOf(borrowed)));p.add(cards,BorderLayout.NORTH);JPanel info=gradientCard();info.setLayout(new BorderLayout());info.add(new JLabel("<html><h2>Welcome to the Chemistry Laboratory Equipment Management System</h2><p>Use the sidebar to manage inventory, review borrowing requests,<br>record equipment returns, and view transaction history.</p></html>"),BorderLayout.CENTER);p.add(info,BorderLayout.CENTER);return p;}
	private static JPanel statCard(String label,String value){JPanel c=gradientCard();c.setLayout(new BoxLayout(c,BoxLayout.Y_AXIS));JLabel l=new JLabel(label);l.setFont(new Font("Arial",Font.BOLD,16));JLabel v=new JLabel(value);v.setFont(new Font("Arial",Font.BOLD,32));v.setForeground(NAVY);c.add(l);c.add(Box.createVerticalStrut(18));c.add(v);return c;}

	private static JPanel buildManageEquipment(){JPanel p=new JPanel(new BorderLayout(12,15));p.setOpaque(false);JPanel top=new JPanel(new BorderLayout(10,10));top.setOpaque(false);JPanel labels=new JPanel();labels.setOpaque(false);labels.setLayout(new BoxLayout(labels,BoxLayout.Y_AXIS));labels.add(heading("Manage equipment"));labels.add(new JLabel("Add, search, update, and delete records"));top.add(labels,BorderLayout.WEST);JButton add=darkButton("+ Add equipment");top.add(add,BorderLayout.EAST);p.add(top,BorderLayout.NORTH);
		String[] cols={"ID","Name","Category","Total","Available","Damaged","Actions"};DefaultTableModel m=new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};JTable t=new JTable(m);Runnable refresh=()->{m.setRowCount(0);ArrayList<Equipment> list=new ArrayList<>(equipmentManager.getAllEquipment());list.sort(Comparator.comparing(Equipment::getEquipmentID));for(Equipment e:list)m.addRow(new Object[]{e.getEquipmentID(),e.getName(),displayCategory(e.getCategory()),e.getTotalQuantity(),e.getAvailableQuantity(),e.getDamagedQuantity(),"Select row"});};refresh.run();JTextField search=roundedField(18);search.setToolTipText("Search by Equipment ID or name");JPanel searchPanel=new JPanel(new BorderLayout(8,0));searchPanel.setOpaque(false);searchPanel.add(fieldLabel("Search by Equipment ID or Name"),BorderLayout.WEST);searchPanel.add(search,BorderLayout.CENTER);JPanel center=new JPanel(new BorderLayout(8,8));center.setOpaque(false);center.add(searchPanel,BorderLayout.NORTH);center.add(tableScroll(t),BorderLayout.CENTER);p.add(center,BorderLayout.CENTER);
		search.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){public void insertUpdate(javax.swing.event.DocumentEvent e){filterEquipmentTable(m,search.getText());}public void removeUpdate(javax.swing.event.DocumentEvent e){filterEquipmentTable(m,search.getText());}public void changedUpdate(javax.swing.event.DocumentEvent e){filterEquipmentTable(m,search.getText());}});
		JPanel actions=new JPanel(new FlowLayout(FlowLayout.RIGHT));actions.setOpaque(false);JButton edit=actionButton("Edit selected"),del=actionButton("Delete selected");actions.add(edit);actions.add(del);p.add(actions,BorderLayout.SOUTH);add.addActionListener(e->equipmentDialog(null,refresh));edit.addActionListener(e->{Equipment x=selectedEquipment(t);if(x!=null)equipmentDialog(x,refresh);});del.addActionListener(e->{Equipment x=selectedEquipment(t);if(x==null)return;if(x.hasActiveBorrowing()){message("Cannot delete equipment with active borrowing records.");return;}if(JOptionPane.showConfirmDialog(frame,"Delete "+x.getName()+"?","Confirm",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION){if(equipmentManager.deleteEquipment(x.getEquipmentID())){saveAll();refresh.run();}else message("Unable to delete equipment.");}});return p;}
	private static void filterEquipmentTable(DefaultTableModel m,String query){String q=query.trim().toLowerCase();m.setRowCount(0);for(Equipment e:equipmentManager.getAllEquipment())if(q.isEmpty()||e.getEquipmentID().toLowerCase().contains(q)||e.getName().toLowerCase().contains(q))m.addRow(new Object[]{e.getEquipmentID(),e.getName(),displayCategory(e.getCategory()),e.getTotalQuantity(),e.getAvailableQuantity(),e.getDamagedQuantity(),"Select row"});}
	private static Equipment selectedEquipment(JTable t){int row=t.getSelectedRow();if(row<0){message("Select an equipment row first.");return null;}String id=t.getValueAt(row,0).toString();return equipmentManager.searchEquipment(id);}
	private static void equipmentDialog(Equipment existing,Runnable refresh){JTextField name=roundedField(20),category=roundedField(20),description=roundedField(20),qty=roundedField(20);if(existing!=null){name.setText(existing.getName());category.setText(existing.getCategory());description.setText(existing.getDescription());qty.setText(String.valueOf(existing.getTotalQuantity()));}Object[] fields={"Equipment name",name,"Category",category,"Description",description,"Total quantity",qty};int result=JOptionPane.showConfirmDialog(frame,fields,existing==null?"Add equipment":"Edit equipment",JOptionPane.OK_CANCEL_OPTION);if(result!=JOptionPane.OK_OPTION)return;try{int total=Integer.parseInt(qty.getText().trim());if(name.getText().trim().isEmpty()||category.getText().trim().isEmpty()||total<0)throw new Exception();if(existing==null){if(total<=0)throw new Exception();String id=equipmentManager.generateEquipmentID();if(!equipmentManager.addEquipment(new Equipment(id,name.getText().trim(),category.getText().trim(),description.getText().trim(),total))){message("Unable to add equipment.");return;}message("Equipment added. Generated ID: "+id);}else{existing.setName(name.getText().trim());existing.setCategory(category.getText().trim());existing.setDescription(description.getText().trim());if(!existing.setTotalQuantity(total)){message("Total cannot be below borrowed plus damaged quantity.");return;}message("Equipment updated successfully.");}saveAll();refresh.run();}catch(Exception ex){message("Enter valid equipment details and quantity.");}}

	private static JPanel buildReviewRequests(){JPanel p=new JPanel(new BorderLayout(12,15));p.setOpaque(false);p.add(heading("Review requests"),BorderLayout.NORTH);String[] cols={"Request","Student","Student ID","Date","Items","Status"};DefaultTableModel m=new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};JTable t=new JTable(m);Runnable refresh=()->{m.setRowCount(0);for(BorrowRequest r:borrowingManager.getAllRequests())m.addRow(new Object[]{r.getRequestID(),r.getStudentName(),r.getStudentID(),r.getRequestDate(),r.getItems().size(),r.getStatus()});};refresh.run();p.add(tableScroll(t),BorderLayout.CENTER);JPanel bottom=new JPanel(new FlowLayout(FlowLayout.RIGHT));bottom.setOpaque(false);JButton review=darkButton("Review selected request");bottom.add(review);p.add(bottom,BorderLayout.SOUTH);review.addActionListener(e->{int row=t.getSelectedRow();if(row<0){message("Select a request first.");return;}BorrowRequest r=borrowingManager.searchRequest(t.getValueAt(row,0).toString());if(r!=null)reviewRequestDialog(r,refresh);});return p;}
	private static void reviewRequestDialog(BorrowRequest r,Runnable refresh){for(BorrowRequestItem item:r.getItems()){if(!"Pending".equalsIgnoreCase(item.getApprovalStatus()))continue;String id=item.getEquipmentID();Equipment eq=item.isOther()?findEquipmentByExactName(item.getEquipmentName()):equipmentManager.searchEquipment(id);String detail="Student: "+r.getStudentName()+" ("+r.getStudentID()+")\nEquipment: "+getRequestEquipmentName(item)+"\nQuantity: "+item.getQuantity()+"\nAvailable: "+(eq==null?"Not registered":eq.getAvailableQuantity());Object[] opts={"Approve","Reject","Back"};int choice=JOptionPane.showOptionDialog(frame,detail,"Review request: "+r.getRequestID(),JOptionPane.DEFAULT_OPTION,JOptionPane.INFORMATION_MESSAGE,null,opts,opts[0]);if(choice==0){if(item.isOther()){if(eq==null){message("Verify the equipment and add it through Manage Equipment before approving this OTHER item.");continue;}if(!borrowingManager.linkOtherItem(r.getRequestID(),id,eq.getEquipmentID())){message("Unable to link equipment.");continue;}id=eq.getEquipmentID();}if(borrowingManager.approveItem(r.getRequestID(),id)){saveAll();}else message("Unable to approve. Check available quantity.");}else if(choice==1){String[] reasons={"Unverified Equipment","Equipment Unavailable","Invalid Request Information"};String reason=(String)JOptionPane.showInputDialog(frame,"Select rejection reason:","Reject request item",JOptionPane.QUESTION_MESSAGE,null,reasons,reasons[0]);if(reason!=null&&borrowingManager.rejectItem(r.getRequestID(),id)){item.setRejectionReason(reason);saveAll();}}else break;}refresh.run();}

	private static JPanel buildRecordReturn(){JPanel p=new JPanel(new BorderLayout(12,15));p.setOpaque(false);p.add(heading("Record return"),BorderLayout.NORTH);String[] cols={"Transaction ID","Borrower","Equipment","Qty","Borrowed","Status"};DefaultTableModel m=new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};JTable t=new JTable(m);Runnable refresh=()->{m.setRowCount(0);for(Transaction tx:transactionManager.getAllTransactions())if("Borrowed".equalsIgnoreCase(tx.getStatus())){BorrowRequest r=tx.getRequest();StringBuilder names=new StringBuilder();int q=0;for(BorrowRequestItem i:r.getItems())if("Approved".equalsIgnoreCase(i.getApprovalStatus())){if(names.length()>0)names.append(", ");names.append(getRequestEquipmentName(i));q+=i.getQuantity();}m.addRow(new Object[]{tx.getTransactionID(),r.getStudentName(),names.toString(),q,tx.getTransactionDate(),tx.getStatus()});}};refresh.run();p.add(tableScroll(t),BorderLayout.CENTER);JPanel bottom=new JPanel(new FlowLayout(FlowLayout.RIGHT));bottom.setOpaque(false);JButton record=darkButton("Record selected return");bottom.add(record);p.add(bottom,BorderLayout.SOUTH);record.addActionListener(e->{int row=t.getSelectedRow();if(row<0){message("Select a borrowed transaction first.");return;}Transaction tx=transactionManager.searchTransaction(t.getValueAt(row,0).toString());if(tx!=null)recordReturnDialog(tx,refresh);});return p;}
	private static void recordReturnDialog(Transaction tx,Runnable refresh){BorrowRequest r=tx.getRequest();for(BorrowRequestItem item:r.getItems()){if(!"Approved".equalsIgnoreCase(item.getApprovalStatus())||item.getReturnCondition()!=null)continue;String name=getRequestEquipmentName(item);JTextField good=roundedField(8),damaged=roundedField(8);good.setText(String.valueOf(item.getQuantity()));damaged.setText("0");Object[] fields={"Equipment: "+name,"Borrowed quantity: "+item.getQuantity(),"Returned in good condition",good,"Returned damaged",damaged};int result=JOptionPane.showConfirmDialog(frame,fields,"Record return · "+tx.getTransactionID(),JOptionPane.OK_CANCEL_OPTION);if(result!=JOptionPane.OK_OPTION)return;try{int g=Integer.parseInt(good.getText().trim()),d=Integer.parseInt(damaged.getText().trim());if(g<0||d<0||g+d!=item.getQuantity()){message("Good and damaged quantities must total "+item.getQuantity()+".");return;}if(!transactionManager.recordItemReturn(tx.getTransactionID(),item.getEquipmentID(),g,d,equipmentManager)){message("Unable to record this return.");return;}saveAll();}catch(Exception ex){message("Enter valid return quantities.");return;}}refresh.run();message("Return information saved. Transaction status: "+tx.getStatus());}

	private static JPanel buildTransactionHistory(){JPanel p=new JPanel(new BorderLayout(12,15));p.setOpaque(false);p.add(heading("Transaction history"),BorderLayout.NORTH);JTextField search=roundedField(20);JComboBox<String> status=new JComboBox<>(new String[]{"All","Borrowed","Returned"});JPanel filters=new JPanel(new BorderLayout(10,0));filters.setOpaque(false);filters.add(search,BorderLayout.CENTER);filters.add(status,BorderLayout.EAST);JPanel center=new JPanel(new BorderLayout(8,8));center.setOpaque(false);center.add(filters,BorderLayout.NORTH);String[] cols={"Transaction","Borrower","Equipment","Qty","Borrowed","Returned","Status"};DefaultTableModel m=new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};JTable t=new JTable(m);Runnable refresh=()->{m.setRowCount(0);String q=search.getText().trim().toLowerCase(),s=status.getSelectedItem().toString();for(Transaction tx:transactionManager.getAllTransactions()){BorrowRequest r=tx.getRequest();if(!s.equals("All")&&!tx.getStatus().equalsIgnoreCase(s))continue;if(!tx.getTransactionID().toLowerCase().contains(q)&&!r.getStudentName().toLowerCase().contains(q)&&!r.getStudentID().toLowerCase().contains(q))continue;StringBuilder names=new StringBuilder();int qty=0;for(BorrowRequestItem i:r.getItems())if("Approved".equalsIgnoreCase(i.getApprovalStatus())){if(names.length()>0)names.append(", ");names.append(getRequestEquipmentName(i));qty+=i.getQuantity();}m.addRow(new Object[]{tx.getTransactionID(),r.getStudentName(),names.toString(),qty,tx.getTransactionDate(),tx.getReturnDate()==null?"Not yet":tx.getReturnDate(),tx.getStatus()});}};refresh.run();search.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){public void insertUpdate(javax.swing.event.DocumentEvent e){refresh.run();}public void removeUpdate(javax.swing.event.DocumentEvent e){refresh.run();}public void changedUpdate(javax.swing.event.DocumentEvent e){refresh.run();}});status.addActionListener(e->refresh.run());center.add(tableScroll(t),BorderLayout.CENTER);p.add(center,BorderLayout.CENTER);JButton details=actionButton("View details");JPanel bottom=new JPanel(new FlowLayout(FlowLayout.RIGHT));bottom.setOpaque(false);bottom.add(details);p.add(bottom,BorderLayout.SOUTH);details.addActionListener(e->{int row=t.getSelectedRow();if(row<0){message("Select a transaction first.");return;}Transaction tx=transactionManager.searchTransaction(t.getValueAt(row,0).toString());if(tx!=null)transactionDetails(tx);});return p;}
	private static void transactionDetails(Transaction tx){BorrowRequest r=tx.getRequest();StringBuilder b=new StringBuilder("Transaction ID: "+tx.getTransactionID()+"\nRequest ID: "+r.getRequestID()+"\nBorrower: "+r.getStudentName()+"\nStudent ID: "+r.getStudentID()+"\nBorrowed: "+tx.getTransactionDate()+"\nReturned: "+tx.getReturnDate()+"\nStatus: "+tx.getStatus()+"\n\nEquipment\n");for(BorrowRequestItem i:r.getItems())if("Approved".equalsIgnoreCase(i.getApprovalStatus()))b.append(getRequestEquipmentName(i)).append(" | Borrowed: ").append(i.getQuantity()).append(" | ").append(i.getReturnCondition()==null?"Not yet returned":i.getReturnCondition()).append("\n");JTextArea a=new JTextArea(b.toString(),18,50);a.setEditable(false);JOptionPane.showMessageDialog(frame,new JScrollPane(a),"Transaction details",JOptionPane.INFORMATION_MESSAGE);}

	private static void message(String text){JOptionPane.showMessageDialog(frame,text,"Chemistry Laboratory Equipment System",JOptionPane.INFORMATION_MESSAGE);}

	private static class GradientPanel extends JPanel {
		@Override protected void paintComponent(Graphics g) {
			super.paintComponent(g); Graphics2D g2=(Graphics2D)g.create();
			g2.setRenderingHint(RenderingHints.KEY_RENDERING,RenderingHints.VALUE_RENDER_QUALITY);
			g2.setPaint(new GradientPaint(0,0,BLUE,0,getHeight(),PALE));
			g2.fillRoundRect(0,0,getWidth(),getHeight(),25,25);g2.dispose();
		}
	}

}
