import java.util.Scanner;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.PreparedStatement;

public class Main {
	public static void main(String[] args) {
		ShopLogger.getLogger().info("Diesel Repair Shop application started. ");
		Scanner input = new Scanner(System.in);
		int choice = 0;
		
		//main menu for the diesel repair shop system.
		//the menu repeats until the user chooses Exit
		while (choice !=13) {
			System.out.println("\n===============================");
			System.out.println("Diesel Repair Shop Management");
			System.out.println("===============================");
			System.out.println("1. View Customers");
			System.out.println("2. View Vehicles");
			System.out.println("3. View Repair Order");
			System.out.println("4. View Services");
			System.out.println("5. View Inventory");
			System.out.println("6. Add Inventory");
			System.out.println("7. Check Inventory Levels");
			System.out.println("8. Update Inventory");
			System.out.println("9. Add Repair Order");
			System.out.println("10. Print Repair Order");
			System.out.println("11. Print Inventory Report");
			System.out.println("12. Print Revenue Report");
			System.out.println("13. Exit");
			System.out.println("===============================");
			System.out.println("Enter Your Choice: ");
			
			//validate input before processing menu options.
			if (!input.hasNextInt()) {
				ShopLogger.getLogger().warning("Invalid menu input entered. ");
				System.out.println("Please enter a number.");
				input.nextLine();
				continue;
			}
			choice = input.nextInt();
			
			//execute the selected menu option.
			switch (choice) {
			case 1:
				viewCustomers();
				break;
			case 2:
				viewVehicles();
				break;
			case 3:
				//retrieve repair orders from MySQL.
				viewRepairOrders();
				break;
			case 4:
				viewServices();
				break;
			case 5:
				viewInventory();
				break;
			case 6:
				addInventory();
				break;
			case 7:
				checkLowInventory();
				break;
			case 8:
				updateInventory();
				break;
			case 9:
				addRepairOrder();
				break;
			case 10:
				repairOrderReport();
				break;
			case 11:
				inventoryReport();
				break;
			case 12:
				revenueReport();
				break;
			case 13:
				System.out.println("Exiting the System. Thank You! Come Again!");
				break;
			default:
				System.out.println("Invalid Choice, Try Again");
			}
		}
		input.close();
	}
	//retrieves repair orders from the MySQL database.
	public static void viewRepairOrders() {
		String url = "jdbc:mysql://localhost:3306/diesel_repair_shop_db";
		String username = "root";
		String password = System.getenv("MYSQL_PASSWORD");
		
		if (password == null) {
			System.out.println("My password is not configured yet");
			return;
		}
        // Retrieve all repair orders from the database.
        String sql = "SELECT * FROM repair_orders ORDER BY repair_id";

        try (Connection connection =
                 DriverManager.getConnection(url, username, password);
             Statement statement = connection.createStatement();
             ResultSet results = statement.executeQuery(sql)) {
        	ShopLogger.getLogger().info("Database connection and query successful. ");
            System.out.println("\n--- REPAIR ORDERS ---");

            int count = 0;

            while (results.next()) {
                System.out.println("Repair ID: " + results.getInt("repair_id"));
                System.out.println("Vehicle ID: " + results.getInt("vehicle_id"));
                System.out.println("Service ID: " + results.getInt("service_id"));
                System.out.println("Date: " + results.getDate("repair_date"));
                System.out.println("Cost: $" + results.getBigDecimal("repair_cost"));
                System.out.println("----------------------");
                count++;
            }
            ShopLogger.getLogger().info("Repair orders: " + count);
            if (count == 0) {
                System.out.println("No repair orders found.");
            }

        } catch (SQLException e) {
        	ShopLogger.getLogger().severe("Failed to retrieve repair orders. ");
            System.out.println("Database error: " + e.getMessage());
        }
	}
	//Retrieves customer form MySQL.
	public static void viewCustomers() {
		viewRecords("Customers",
				"Select customer_id, first_name, last_name, phone, email "
				+ "from customers Order by customer_id");
	}
	
	//Retrieves vehicles from MySQL.
	public static void viewVehicles() {
		viewRecords("Vehicles",
				"Select vehicle_id, customer_id, make, model, vehicle_year "
				+ "From vehicles Order by vehicle_id");
	}
	
	// Retrieves services from MySQL.
	public static void viewServices() {
		viewRecords ("Services",
				"Select service_id, service_name, service_price " 
				+ "From services ORDER by service_id");
	}
	
	//Retrieve inventory from MySQL.
	public static void viewInventory() {
		viewRecords("Inventory",
				"Select * From inventory Order by inventory_id");
	}
	//Displays database records and logs activity.
	public static void viewRecords(String title, String sql) {
		String url = "jdbc:mysql://localhost:3306/diesel_repair_shop_db";
		String username = "root";
		String password = System.getenv("MYSQL_PASSWORD");
		
		if (password == null) {
			ShopLogger.getLogger().warning("Password not condigured. ");
			return;
		}
		try (Connection connection =
				DriverManager.getConnection(url, username, password);
				Statement statement = connection.createStatement();
				ResultSet results = statement.executeQuery(sql)) {
			System.out.println("\n--- " + title + " ---");
			
			int count = 0;
			int columns = results.getMetaData().getColumnCount();
			while (results.next()) {
				for (int i = 1; i <= columns; i++) {
					System.out.println(
							results.getMetaData().getColumnLabel(i)
							+ ": " + results.getString(i));
				}
				System.out.println("-------------");
				count++;
			}
			ShopLogger.getLogger().info(title + " retrieved: " + count);
		}catch (SQLException e) {
			ShopLogger.getLogger().severe("Failed to retrieve " + title);
			System.out.println("Database error: " + e.getMessage());
		}
	}
	// Adds a new inventory part to MySQL.
	public static void addInventory() {
	    Scanner input = new Scanner(System.in);

	    System.out.println("\n--- Add Inventory Part ---");

	    System.out.print("Enter Part Name: ");
	    String partName = input.nextLine();

	    System.out.print("Enter Category: ");
	    String category = input.nextLine();

	    System.out.print("Enter Quantity: ");
	    int quantity = input.nextInt();

	    System.out.print("Enter Unit Cost: ");
	    double unitCost = input.nextDouble();

	    System.out.print("Enter Reorder Level: ");
	    int reorderLevel = input.nextInt();

	    System.out.print("Enter Supplier Name: ");
	    input.nextLine();
	    String supplier = input.nextLine();

	    String url = "jdbc:mysql://localhost:3306/diesel_repair_shop_db";
	    String username = "root";
	    String password = System.getenv("MYSQL_PASSWORD");

	    if (password == null) {
	        System.out.println("MySQL password is not configured.");
	        return;
	    }

	    String sql = "INSERT INTO inventory "
	            + "(part_name, category, quantity_in_stock, "
	            + "unit_cost, reorder_level, supplier_name) "
	            + "VALUES (?, ?, ?, ?, ?, ?)";

	    try (Connection connection =
	            DriverManager.getConnection(url, username, password);
	         PreparedStatement statement =
	            connection.prepareStatement(sql)) {

	        statement.setString(1, partName);
	        statement.setString(2, category);
	        statement.setInt(3, quantity);
	        statement.setDouble(4, unitCost);
	        statement.setInt(5, reorderLevel);
	        statement.setString(6, supplier);

	        statement.executeUpdate();

	        ShopLogger.getLogger().info(
	            "New inventory part added: " + partName);

	        System.out.println("Inventory part added successfully!");

	    } catch (SQLException e) {
	        ShopLogger.getLogger().severe(
	            "Failed to add inventory: " + e.getMessage());

	        System.out.println("Database error: " + e.getMessage());
	    }
	}
	// Checks inventory for parts that need restocking.
	public static void checkLowInventory() {

	    String url = "jdbc:mysql://localhost:3306/diesel_repair_shop_db";
	    String username = "root";
	    String password = System.getenv("MYSQL_PASSWORD");

	    if (password == null) {
	        System.out.println("MySQL password is not configured.");
	        return;
	    }

	    String sql = "SELECT * FROM inventory "
	               + "WHERE quantity_in_stock <= reorder_level "
	               + "ORDER BY quantity_in_stock";

	    try (Connection connection =
	            DriverManager.getConnection(url, username, password);

	         Statement statement = connection.createStatement();

	         ResultSet results = statement.executeQuery(sql)) {

	        System.out.println("\n--- LOW INVENTORY ALERTS ---");

	        int count = 0;

	        while (results.next()) {
	            count++;

	            System.out.println("Part: " + results.getString("part_name"));
	            System.out.println("Quantity: " + results.getInt("quantity_in_stock"));
	            System.out.println("Reorder Level: " + results.getInt("reorder_level"));
	            System.out.println("Supplier: " + results.getString("supplier_name"));
	            System.out.println("-------------------------");
	        }

	        if (count == 0) {
	            System.out.println("All inventory levels are sufficient!");
	        }

	    } catch (SQLException e) {
	        System.out.println("Database error: " + e.getMessage());
	    }
	}
	// Updates the quantity of an inventory part.
	public static void updateInventory() {

	    Scanner input = new Scanner(System.in);

	    String url = "jdbc:mysql://localhost:3306/diesel_repair_shop_db";
	    String username = "root";
	    String password = System.getenv("MYSQL_PASSWORD");

	    if (password == null) {
	        System.out.println("MySQL password is not configured.");
	        return;
	    }

	    System.out.println("\n--- UPDATE INVENTORY ---");

	    System.out.print("Enter Inventory ID: ");
	    int inventoryId = input.nextInt();

	    System.out.print("Enter New Quantity: ");
	    int newQuantity = input.nextInt();

	    if (newQuantity < 0) {
	        System.out.println("Quantity cannot be negative.");
	        return;
	    }

	    String sql = "UPDATE inventory SET quantity_in_stock = ? "
	               + "WHERE inventory_id = ?";

	    try (Connection connection =
	            DriverManager.getConnection(url, username, password);

	         PreparedStatement statement =
	            connection.prepareStatement(sql)) {

	        statement.setInt(1, newQuantity);
	        statement.setInt(2, inventoryId);

	        int rowsUpdated = statement.executeUpdate();

	        if (rowsUpdated > 0) {
	            System.out.println("Inventory updated successfully!");

	            ShopLogger.getLogger().info(
	                "Inventory ID " + inventoryId
	                + " updated to quantity " + newQuantity);
	        } else {
	            System.out.println("Inventory ID not found.");
	        }

	    } catch (SQLException e) {
	        System.out.println("Database error: " + e.getMessage());
	    }
	}
	// Adds a new repair order to the database.
	public static void addRepairOrder() {

	    Scanner input = new Scanner(System.in);

	    System.out.println("\n--- Add Repair Order / Invoice ---");

	    System.out.print("Enter Vehicle ID: ");
	    int vehicleId = input.nextInt();
	    input.nextLine();

	    System.out.print("Enter Service ID: ");
	    int serviceId = input.nextInt();

	    System.out.print("Enter Repair Cost: ");
	    double repairCost = input.nextDouble();

	    String url = "jdbc:mysql://localhost:3306/diesel_repair_shop_db";
	    String username = "root";
	    String password = System.getenv("MYSQL_PASSWORD");

	    if (password == null) {
	        System.out.println("MySQL password is not configured.");
	        return;
	    }

	    String sql = "INSERT INTO repair_orders "
	            + "(vehicle_id, service_id, repair_date, repair_cost) "
	            + "VALUES (?, ?, CURDATE(), ?)";

	    try (Connection connection =
	            DriverManager.getConnection(url, username, password);
	         PreparedStatement statement =
	            connection.prepareStatement(sql)) {

	        statement.setInt(1, vehicleId);
	        statement.setInt(2, serviceId);
	        statement.setDouble(3, repairCost);

	        statement.executeUpdate();

	        System.out.println("Repair order added successfully!");

	    } catch (SQLException e) {
	        System.out.println("Database error: " + e.getMessage());
	    }
	}
	// Generates a report of all repair orders.
	public static void repairOrderReport() {

	    String url = "jdbc:mysql://localhost:3306/diesel_repair_shop_db";
	    String username = "root";
	    String password = System.getenv("MYSQL_PASSWORD");

	    if (password == null) {
	        System.out.println("MySQL password is not configured.");
	        return;
	    }

	    String sql = "SELECT * FROM repair_orders";

	    System.out.println("\n--- Repair Order Report ---");

	    try (Connection connection =
	            DriverManager.getConnection(url, username, password);
	         PreparedStatement statement =
	            connection.prepareStatement(sql);
	         ResultSet result = statement.executeQuery()) {

	        while (result.next()) {
	            System.out.println("---------------------------");
	            System.out.println("Repair ID: " + result.getInt("repair_id"));
	            System.out.println("Vehicle ID: " + result.getInt("vehicle_id"));
	            System.out.println("Service ID: " + result.getInt("service_id"));
	            System.out.println("Repair Date: " + result.getDate("repair_date"));
	            System.out.println("Repair Cost: $" + result.getDouble("repair_cost"));
	        }

	    } catch (SQLException e) {
	        System.out.println("Database error: " + e.getMessage());
	    }
	}
	 // Generates a report of all shop inventory.
	public static void inventoryReport() {

	    String url = "jdbc:mysql://localhost:3306/diesel_repair_shop_db";
	    String username = "root";
	    String password = System.getenv("MYSQL_PASSWORD");

	    if (password == null) {
	        System.out.println("MySQL password is not configured.");
	        return;
	    }

	    String sql = "SELECT * FROM inventory";

	    System.out.println("\n--- Inventory Report ---");

	    try (Connection connection =
	            DriverManager.getConnection(url, username, password);
	         PreparedStatement statement =
	            connection.prepareStatement(sql);
	         ResultSet result = statement.executeQuery()) {

	        while (result.next()) {
	            System.out.println("---------------------------");
	            System.out.println("Inventory ID: " + result.getInt("inventory_id"));
	            System.out.println("Part Name: " + result.getString("part_name"));
	            System.out.println("Category: " + result.getString("category"));
	            System.out.println("Quantity: " + result.getInt("quantity_in_stock"));
	            System.out.println("Unit Cost: $" + result.getDouble("unit_cost"));
	            System.out.println("Reorder Level: " + result.getInt("reorder_level"));
	            System.out.println("Supplier: " + result.getString("supplier_name"));
	        }

	    } catch (SQLException e) {
	        System.out.println("Database error: " + e.getMessage());
	    }
	}
	 // Generates a revenue report for the repair shop.
	public static void revenueReport() {

	    String url = "jdbc:mysql://localhost:3306/diesel_repair_shop_db";
	    String username = "root";
	    String password = System.getenv("MYSQL_PASSWORD");

	    if (password == null) {
	        System.out.println("MySQL password is not configured.");
	        return;
	    }

	    String sql = "SELECT COUNT(*) AS total_repairs, " +
	                 "COALESCE(SUM(repair_cost), 0) AS total_revenue, " +
	                 "COALESCE(AVG(repair_cost), 0) AS average_cost " +
	                 "FROM repair_orders";

	    System.out.println("\n--- Revenue Report ---");

	    try (Connection connection =
	            DriverManager.getConnection(url, username, password);
	         PreparedStatement statement =
	            connection.prepareStatement(sql);
	         ResultSet result = statement.executeQuery()) {

	        if (result.next()) {
	            System.out.println("---------------------------");
	            System.out.println("Total Repair Orders: "
	                    + result.getInt("total_repairs"));

	            System.out.printf("Total Revenue: $%.2f%n",
	                    result.getDouble("total_revenue"));

	            System.out.printf("Average Repair Cost: $%.2f%n",
	                    result.getDouble("average_cost"));
	        }

	    } catch (SQLException e) {
	        System.out.println("Database error: " + e.getMessage());
	    }
	}

}