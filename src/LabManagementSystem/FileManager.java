package LabManagementSystem;



import java.io.*;

import java.util.*;

import java.nio.charset.StandardCharsets;



public class FileManager {



	private static final String EQUIPMENT_FILE = "equipment.csv";

	private static final String REQUEST_FILE = "requests.csv";

	private static final String TRANSACTION_FILE = "transactions.csv";

	private static final String EQUIPMENT_VERSION_FILE = "equipment_v2.marker";



	public void saveEquipment(EquipmentManager manager) {



		try (PrintWriter writer = new PrintWriter(new FileWriter(EQUIPMENT_FILE))) {



			for (Equipment equipment : manager.getAllEquipment()) {



				writer.println(csvField(equipment.getEquipmentID()) + "," + csvField(equipment.getName()) + ","

						+ csvField(equipment.getCategory()) + "," + csvField(equipment.getDescription()) + ","

						+ equipment.getTotalQuantity() + "," + equipment.getAvailableQuantity() + ","

						+ equipment.getBorrowedQuantity() + "," + equipment.getDamagedQuantity());

			}



		} catch (IOException e) {

			System.out.println("Error saving equipment records.");

		}

	}



	public void loadEquipment(EquipmentManager manager) {



		File marker = new File(EQUIPMENT_VERSION_FILE);



		// ONE-TIME UPDATE TO THE NEW 30 EQUIPMENT

		if (!marker.exists()) {



			System.out.println("\nUpdating equipment inventory...");

			System.out.println("Loading the new 30 equipment records...");



			loadSampleEquipment(manager);

			saveEquipment(manager);



			File equipmentFile = new File(EQUIPMENT_FILE);



			if (equipmentFile.exists() && equipmentFile.length() > 0) {



				try (PrintWriter writer = new PrintWriter(marker)) {

					writer.println("Version 2 - 30 Equipment Records");



				} catch (IOException e) {

					System.out.println("Error creating equipment update marker.");

				}



				System.out.println("Equipment inventory updated successfully!");

			}



			return;

		}



		// LOAD EXISTING EQUIPMENT AFTER THE ONE-TIME UPDATE

		File file = new File(EQUIPMENT_FILE);



		if (file.exists()) {



			try (BufferedReader reader = new BufferedReader(new FileReader(file))) {



				String line;



				while ((line = reader.readLine()) != null) {



					String[] data = splitCSV(line);



					if (data.length < 8) {

						continue;

					}



					Equipment equipment = new Equipment(unquote(data[0]), unquote(data[1]), unquote(data[2]),

							unquote(data[3]), Integer.parseInt(data[4]));



					equipment.setAvailableQuantity(Integer.parseInt(data[5]));

					equipment.setBorrowedQuantity(Integer.parseInt(data[6]));

					equipment.setDamagedQuantity(Integer.parseInt(data[7]));



					manager.addEquipment(equipment);

				}



			} catch (IOException | NumberFormatException e) {

				System.out.println("Error loading equipment records.");

			}

		}



		// LOAD SAMPLE EQUIPMENT IF NO RECORDS EXIST

		if (manager.getAllEquipment().isEmpty()) {



			System.out.println("\nNo existing equipment records found.");

			System.out.println("Loading sample equipment records...");



			loadSampleEquipment(manager);

			saveEquipment(manager);



			System.out.println("Sample equipment records loaded successfully!");

		}

	}



	private void loadSampleEquipment(EquipmentManager manager) {



		manager.addEquipment(new Equipment("EQ001", "Beaker", "Glassware",

				"Used for holding, mixing, and heating liquids during laboratory experiments.", 30));



		manager.addEquipment(new Equipment("EQ002", "Test Tube", "Glassware",

				"Used for holding, mixing, and heating small amounts of substances during experiments.", 30));



		manager.addEquipment(new Equipment("EQ003", "Graduated Cylinder", "Glassware",

				"Used to measure liquid volumes accurately using its marked scale.", 20));



		manager.addEquipment(new Equipment("EQ004", "Erlenmeyer Flask", "Glassware",

				"Used for mixing and heating solutions. Its narrow neck helps prevent spills when swirling liquids.", 15));



		manager.addEquipment(new Equipment("EQ005", "Volumetric Flask", "Glassware",

				"Used to prepare solutions with an exact volume and concentration.", 15));



		manager.addEquipment(new Equipment("EQ006", "Florence Flask", "Glassware",

				"Used for heating and boiling liquids during laboratory experiments.", 15));



		manager.addEquipment(new Equipment("EQ007", "Watch Glass", "Glassware",

				"Used for holding small samples, covering beakers, or evaporating small amounts of liquid.", 15));



		manager.addEquipment(new Equipment("EQ008", "Glass Funnel", "Glassware",

				"Used for transferring liquids into narrow containers and filtering mixtures with filter paper.", 15));



		manager.addEquipment(new Equipment("EQ009", "Burette", "Glassware",

				"Used to dispense precise amounts of liquid, especially during titration experiments.", 5));



		manager.addEquipment(new Equipment("EQ010", "Volumetric Pipette", "Glassware",

				"Used to measure and transfer one exact volume of liquid.", 6));



		manager.addEquipment(new Equipment("EQ011", "Dropper (Pipette Dropper)", "Laboratory Tools",

				"Used to transfer small amounts of liquid one drop at a time.", 15));



		manager.addEquipment(new Equipment("EQ012", "Glass Stirring Rod", "Glassware",

				"Used for mixing solutions and guiding liquids when pouring.", 20));



		manager.addEquipment(new Equipment("EQ013", "Thermometer", "Measuring Equipment",

				"Used to measure the temperature of substances during heating and cooling experiments.", 20));



		manager.addEquipment(new Equipment("EQ014", "Analytical Balance", "Measuring Equipment",

				"Used to measure small amounts of substances with high precision.", 5));



		manager.addEquipment(new Equipment("EQ015", "Triple Beam Balance", "Measuring Equipment",

				"Used to measure the mass of solid objects and laboratory samples.", 5));



		manager.addEquipment(new Equipment("EQ016", "Bunsen Burner", "Heating Equipment",

				"Used to provide an open flame for heating substances and laboratory materials.", 10));



		manager.addEquipment(new Equipment("EQ017", "Hot Plate", "Heating Equipment",

				"Used to heat liquids and solutions without an open flame.", 5));



		manager.addEquipment(new Equipment("EQ018", "Crucible", "Ceramic Ware",

				"Used for heating small amounts of solid substances at very high temperatures.", 5));



		manager.addEquipment(new Equipment("EQ019", "Evaporating Dish", "Ceramic Ware",

				"Used to evaporate liquids from solutions and recover dissolved solids.", 6));



		manager.addEquipment(new Equipment("EQ020", "Wire Gauze", "Laboratory Hardware",

				"Used to support glassware and distribute heat evenly during heating.", 15));



		manager.addEquipment(new Equipment("EQ021", "Tripod Stand", "Laboratory Hardware",

				"Used to support containers above a Bunsen burner during heating.", 5));



		manager.addEquipment(new Equipment("EQ022", "Compound Microscope", "Laboratory Equipment",

				"Used to magnify and observe tiny specimens such as cells and microorganisms.", 5));



		manager.addEquipment(new Equipment("EQ023", "Safety Goggles", "PPE",

				"Used to protect the eyes from chemical splashes and flying particles.", 20));



		manager.addEquipment(new Equipment("EQ024", "Test Tube Holder", "Laboratory Tools",

				"Used to grip test tubes safely, especially when heating them.", 30));



		manager.addEquipment(new Equipment("EQ025", "Test Tube Rack", "Laboratory Hardware",

				"Used to keep multiple test tubes upright and organized during experiments.", 5));



		manager.addEquipment(new Equipment("EQ026", "Mortar and Pestle", "Ceramic Ware",

				"Used to crush and grind solid substances into smaller particles or powder.", 10));



		manager.addEquipment(new Equipment("EQ027", "Spatula", "Laboratory Tools",

				"Used to scoop and transfer small amounts of solid chemicals.", 20));



		manager.addEquipment(new Equipment("EQ028", "Tongs", "Laboratory Tools",

				"Used to grip and transfer hot laboratory equipment and containers.", 15));



		manager.addEquipment(new Equipment("EQ029", "Wash Bottle", "Laboratory Tools",

				"Used to dispense distilled water for rinsing glassware and washing laboratory samples.", 15));



		manager.addEquipment(new Equipment("EQ030", "Clay Triangle", "Laboratory Hardware",

				"Used to support a crucible over a flame during high-temperature heating.", 5));

	}



	public void saveRequests(BorrowingManager manager) {



		try (PrintWriter writer = new PrintWriter(new FileWriter(REQUEST_FILE))) {



			for (BorrowRequest request : manager.getAllRequests()) {



				StringBuilder itemsData = new StringBuilder();



				for (BorrowRequestItem item : request.getItems()) {



					if (itemsData.length() > 0) {

						itemsData.append(";");

					}



					itemsData.append(serializeItem(item));

				}



				writer.println(csvField(request.getRequestID()) + "," + csvField(request.getStudentID()) + ","

						+ csvField(request.getStudentName()) + "," + csvField(request.getRequestDate()) + ","

						+ csvField(request.getStatus()) + "," + csvField(itemsData.toString()));

			}



		} catch (IOException e) {

			System.out.println("Error saving borrowing requests.");

		}

	}



	public void loadRequests(BorrowingManager manager) {



		File file = new File(REQUEST_FILE);



		if (!file.exists()) {

			return;

		}



		try (BufferedReader reader = new BufferedReader(new FileReader(file))) {



			String line;



			while ((line = reader.readLine()) != null) {



				String[] data = splitCSV(line);



				if (data.length < 6) {

					continue;

				}



				BorrowRequest request = new BorrowRequest(unquote(data[0]), unquote(data[1]), unquote(data[2]),

						unquote(data[3]));



				request.setStatus(unquote(data[4]));



				String itemsData = unquote(data[5]);



				if (!itemsData.isEmpty()) {



					String[] items = itemsData.split(";");



					for (String itemData : items) {



						BorrowRequestItem item = deserializeItem(itemData);



						if (item != null) {

							request.addItem(item);

						}

					}

				}



				manager.restoreRequest(request);

			}



		} catch (IOException | NumberFormatException e) {

			System.out.println("Error loading borrowing requests.");

		}

	}



	public void saveTransactions(TransactionManager manager) {



		try (PrintWriter writer = new PrintWriter(new FileWriter(TRANSACTION_FILE))) {



			for (Transaction transaction : manager.getAllTransactions()) {



				StringBuilder itemsData = new StringBuilder();



				for (BorrowRequestItem item : transaction.getRequest().getItems()) {



					if (itemsData.length() > 0) {

						itemsData.append(";");

					}



					itemsData.append(serializeItem(item));

				}



				writer.println(csvField(transaction.getTransactionID()) + ","

						+ csvField(transaction.getRequest().getRequestID()) + ","

						+ csvField(transaction.getRequest().getStudentID()) + ","

						+ csvField(transaction.getRequest().getStudentName()) + ","

						+ csvField(transaction.getRequest().getRequestDate()) + ","

						+ csvField(transaction.getTransactionDate()) + "," + csvField(transaction.getReturnDate()) + ","

						+ csvField(transaction.getStatus()) + "," + csvField(itemsData.toString()));

			}



		} catch (IOException e) {

			System.out.println("Error saving transaction records.");

		}

	}



	public void loadTransactions(BorrowingManager manager) {



		File file = new File(TRANSACTION_FILE);



		if (!file.exists()) {

			return;

		}



		try (BufferedReader reader = new BufferedReader(new FileReader(file))) {



			String line;



			while ((line = reader.readLine()) != null) {



				String[] data = splitCSV(line);



				if (data.length < 9) {

					continue;

				}



				if (unquote(data[0]).trim().equalsIgnoreCase("TransactionID")

						|| unquote(data[0]).trim().equalsIgnoreCase("TRANSACTION ID")) {

					continue;

				}



				BorrowRequest transactionRequest = new BorrowRequest(unquote(data[1]), unquote(data[2]),

						unquote(data[3]), unquote(data[4]));



				String itemsData = unquote(data[8]);



				if (!itemsData.isEmpty()) {



					String[] items = itemsData.split(";");



					for (String itemData : items) {



						BorrowRequestItem item = deserializeItem(itemData);



						if (item != null) {

							transactionRequest.addItem(item);

						}

					}

				}



				Transaction transaction = new Transaction(unquote(data[0]), transactionRequest, unquote(data[5]));



				transaction.setReturnDate(unquote(data[6]));

				transaction.setStatus(unquote(data[7]));



				manager.getTransactionManager().addTransaction(transaction);

			}



		} catch (IOException | NumberFormatException e) {

			System.out.println("Error loading transaction records.");

		}

	}



	// SAVE EQUIPMENT NAME ALONG WITH THE EXISTING ITEM INFORMATION

	private String serializeItem(BorrowRequestItem item) {



		String equipmentName = item.getEquipmentName() == null ? ""

				: Base64.getEncoder().encodeToString(item.getEquipmentName().getBytes(StandardCharsets.UTF_8));



		return item.getEquipmentID() + ":" + item.getQuantity() + ":" + item.getApprovalStatus() + ":"

				+ (item.getReturnCondition() == null ? "" : item.getReturnCondition()) + "|"

				+ (item.getRejectionReason() == null ? "" : item.getRejectionReason()) + "|" + equipmentName;

	}



	// LOAD BOTH OLD AND NEW ITEM RECORD FORMATS

	private BorrowRequestItem deserializeItem(String itemData) {



		String[] parts = itemData.split(":", 4);



		if (parts.length < 3) {

			return null;

		}



		BorrowRequestItem item = new BorrowRequestItem(parts[0], Integer.parseInt(parts[1]));



		item.setApprovalStatus(parts[2]);



		if (parts.length == 4) {



			String[] metadata = parts[3].split("\\|", -1);



			if (metadata.length > 0 && !metadata[0].isEmpty()) {

				item.setReturnCondition(metadata[0]);

			}



			if (metadata.length > 1 && !metadata[1].isEmpty()) {

				item.setRejectionReason(metadata[1]);

			}



			if (metadata.length > 2 && !metadata[2].isEmpty()) {



				String equipmentName = new String(Base64.getDecoder().decode(metadata[2]), StandardCharsets.UTF_8);



				item.setEquipmentName(equipmentName);

			}

		}



		return item;

	}



	private String csvField(String value) {



		if (value == null) {

			value = "";

		}



		return "\"" + value.replace("\"", "\"\"") + "\"";

	}



	private String[] splitCSV(String line) {



		List<String> fields = new ArrayList<>();

		StringBuilder current = new StringBuilder();

		boolean insideQuotes = false;



		for (int i = 0; i < line.length(); i++) {



			char character = line.charAt(i);



			if (character == '"') {



				if (insideQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {

					current.append('"');

					i++;



				} else {

					insideQuotes = !insideQuotes;

				}



			} else if (character == ',' && !insideQuotes) {



				fields.add(current.toString());

				current.setLength(0);



			} else {

				current.append(character);

			}

		}



		fields.add(current.toString());



		return fields.toArray(new String[0]);

	}



	private String unquote(String value) {

		return value == null ? "" : value;

	}

}

			
