package LabManagementSystem;

import java.util.ArrayList;

public class BorrowRequest {

	private String requestID;
	private String studentID;
	private String studentName;
	private String requestDate;
	private String status;
	private ArrayList<BorrowRequestItem> items;

	public BorrowRequest(String requestID, String studentID, String studentName, String requestDate) {

		this.requestID = requestID;
		this.studentID = studentID;
		this.studentName = studentName;
		this.requestDate = requestDate;
		this.status = "Pending";
		this.items = new ArrayList<>();
	}

	public String getRequestID() {
		return requestID;
	}

	public String getStudentID() {
		return studentID;
	}

	public String getStudentName() {
		return studentName;
	}

	public String getRequestDate() {
		return requestDate;
	}

	public String getStatus() {
		return status;
	}

	public ArrayList<BorrowRequestItem> getItems() {
		return items;
	}

	public void setRequestID(String requestID) {
		this.requestID = requestID;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public void addItem(BorrowRequestItem item) {
		if (item != null) {
			items.add(item);
		}
	}
}
