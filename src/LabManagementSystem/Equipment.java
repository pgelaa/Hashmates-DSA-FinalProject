package LabManagementSystem;

public class Equipment {

	private String equipmentID;
	private String name;
	private String category;
	private String description;

	private int totalQuantity;
	private int availableQuantity;
	private int borrowedQuantity;
	private int damagedQuantity;
	

	public Equipment(String equipmentID, String name, String category, String description, int totalQuantity) {

		this.equipmentID = equipmentID;
		this.name = name;
		this.category = category;
		this.description = description;

		this.totalQuantity = totalQuantity;
		this.availableQuantity = totalQuantity;
		this.borrowedQuantity = 0;
		this.damagedQuantity = 0;
	}

	public String getEquipmentID() {
		return equipmentID;
	}

	public String getName() {
		return name;
	}

	public String getCategory() {
		return category;
	}

	public String getDescription() {
		return description;
	}

	public int getTotalQuantity() {
		return totalQuantity;
	}

	public int getAvailableQuantity() {
		return availableQuantity;
	}

	public int getBorrowedQuantity() {
		return borrowedQuantity;
	}

	public int getDamagedQuantity() {
		return damagedQuantity;
	}

	public void setName(String name) {
		this.name = name;
	}

	public void setCategory(String category) {
		this.category = category;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public boolean setTotalQuantity(int newTotalQuantity) {

		if (newTotalQuantity < borrowedQuantity + damagedQuantity) {
			return false;
		}

		totalQuantity = newTotalQuantity;
		availableQuantity = newTotalQuantity - borrowedQuantity - damagedQuantity;

		return true;
	}

	public void setAvailableQuantity(int availableQuantity) {
		this.availableQuantity = availableQuantity;
	}

	public void setBorrowedQuantity(int borrowedQuantity) {
		this.borrowedQuantity = borrowedQuantity;
	}

	public void setDamagedQuantity(int damagedQuantity) {
		this.damagedQuantity = damagedQuantity;
	}

	public boolean hasActiveBorrowing() {
		return borrowedQuantity > 0;
	}
}
