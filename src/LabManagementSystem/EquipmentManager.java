
package LabManagementSystem;

import java.util.Collection;
import java.util.ArrayList;
import java.util.Comparator;

public class EquipmentManager {

    private HashTable<String, Equipment> equipmentMap;
    private int equipmentCounter;

    public EquipmentManager() {
        equipmentMap = new HashTable<>();
        equipmentCounter = 1;
    }

    public String generateEquipmentID() {

        String id;

        do {
            id = String.format("EQ%03d", equipmentCounter++);
        } while (equipmentMap.containsKey(id));

        return id;
    }

    public boolean addEquipment(Equipment equipment) {

        if (equipment == null || equipmentMap.containsKey(equipment.getEquipmentID())) {
            return false;
        }

        equipmentMap.put(equipment.getEquipmentID(), equipment);
        updateEquipmentCounter(equipment.getEquipmentID());

        return true;
    }

    public void clearEquipment() {

        equipmentMap.clear();
        equipmentCounter = 1;
    }

    public Equipment searchEquipment(String equipmentID) {
        return equipmentMap.get(equipmentID);
    }

    public Equipment searchEquipmentByName(String name) {

        for (Equipment equipment : equipmentMap.values()) {

            if (equipment.getName().equalsIgnoreCase(name)) {
                return equipment;
            }
        }

        return null;
    }

    public boolean updateEquipment(String equipmentID, Equipment updatedEquipment) {

        Equipment existing = equipmentMap.get(equipmentID);

        if (existing == null || updatedEquipment == null) {
            return false;
        }

        if (!existing.setTotalQuantity(updatedEquipment.getTotalQuantity())) {
            return false;
        }

        existing.setName(updatedEquipment.getName());
        existing.setCategory(updatedEquipment.getCategory());
        existing.setDescription(updatedEquipment.getDescription());

        return true;
    }

    public boolean deleteEquipment(String equipmentID) {

        Equipment equipment = equipmentMap.get(equipmentID);

        if (equipment == null || equipment.hasActiveBorrowing()) {
            return false;
        }

        equipmentMap.remove(equipmentID);

        return true;
    }

    public void displayAllEquipment() {

        ArrayList<Equipment> list = new ArrayList<>(equipmentMap.values());

SortingAlgorithms.insertionSort(
        list,
        Comparator.comparing(Equipment::getEquipmentID)
);

        System.out.println();

        System.out.printf("%-10s %-30s %-32s %10s %12s %10s %10s%n", "ID", "EQUIPMENT NAME", "CATEGORY", "TOTAL",
                "AVAILABLE", "BORROWED", "DAMAGED");

        System.out.println(
                "----------------------------------------------------------------------------------------------------------------");

        for (Equipment equipment : list) {

            System.out.printf("%-10s %-30s %-32s %10d %12d %10d %10d%n", equipment.getEquipmentID(),
                    fitText(equipment.getName(), 30), fitText(equipment.getCategory(), 32),
                    equipment.getTotalQuantity(), equipment.getAvailableQuantity(), equipment.getBorrowedQuantity(),
                    equipment.getDamagedQuantity());
        }

        System.out.println(
                "----------------------------------------------------------------------------------------------------------------");
    }

    private String fitText(String text, int width) {

        if (text == null) {
            return "";
        }

        if (text.length() > width) {
            return text.substring(0, width - 3) + "...";
        }

        return text;
    }

    public Collection<Equipment> getAllEquipment() {
        return equipmentMap.values();
    }

    public void updateEquipmentCounter(String equipmentID) {

        try {

            if (equipmentID.startsWith("EQ")) {

                int number = Integer.parseInt(equipmentID.substring(2));

                if (number >= equipmentCounter) {
                    equipmentCounter = number + 1;
                }
            }

        } catch (NumberFormatException e) {
            System.out.println("Invalid equipment ID.");
        }
    }
}
