import java.util.Scanner;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Main {
	public static void main(String[] args) {
		ShopLogger.getLogger().info("Diesel Repair Shop Management System started successfully. ");
		Scanner input = new Scanner(System.in);
		int choice = 0;
		
		//main menu for the diesel repair shop system.
		//the menu repeats until the user chooses Exit
		while (choice !=6) {
			System.out.println("\n===============================");
			System.out.println("DIESEL REPAIR SHOP MANAGEMENT SYSTEM");
			System.out.println("===============================");
			System.out.println("1. View Customers");
			System.out.println("2. View Vehicles");
			System.out.println("3. View Repair Order");
			System.out.println("4. View Services");
			System.out.println("5. View Inventory");
			System.out.println("6. Exit");
			System.out.println("===============================");
			System.out.println("Please select an option (1-6): ");
			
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
				System.out.println("View Services - Coming Soon");
				break;
			case 5:
				System.out.println("View Inventory - Coming Soon");
				break;
			case 6:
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
}