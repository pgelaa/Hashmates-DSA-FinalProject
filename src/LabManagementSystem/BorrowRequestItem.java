package LabManagementSystem;

public class BorrowRequestItem {
	private String equipmentID;
	private String equipmentName;
	private int quantity;
	private String approvalStatus;
	private String returnCondition;
	private String rejectionReason;

	public BorrowRequestItem(String equipmentID, int quantity) {
		this(equipmentID, null, quantity);
	}

	public BorrowRequestItem(String equipmentID, String equipmentName, int quantity) {
		this.equipmentID = equipmentID;
		this.equipmentName = equipmentName;
		this.quantity = quantity;
		this.approvalStatus = "Pending";
		this.returnCondition = null;
		this.rejectionReason = null;
	}

	public String getEquipmentID() {
		return equipmentID;
	}

	public String getEquipmentName() {
		return equipmentName;
	}

	public int getQuantity() {
		return quantity;
	}

	public String getApprovalStatus() {
		return approvalStatus;
	}

	public String getReturnCondition() {
		return returnCondition;
	}

	public String getRejectionReason() {
		return rejectionReason;
	}

	public void setEquipmentID(String equipmentID) {
		this.equipmentID = equipmentID;
	}

	public void setEquipmentName(String equipmentName) {
		this.equipmentName = equipmentName;
	}

	public void setQuantity(int quantity) {
		this.quantity = quantity;
	}

	public void setApprovalStatus(String approvalStatus) {
		this.approvalStatus = approvalStatus;
	}

	public void setReturnCondition(String returnCondition) {
		this.returnCondition = returnCondition;
	}

	public void setRejectionReason(String rejectionReason) {
		this.rejectionReason = rejectionReason;
	}

	public boolean isOther() {
		return equipmentID != null && equipmentID.startsWith("OTHER-");
	}
}
