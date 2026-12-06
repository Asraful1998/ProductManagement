
import java.sql.*;
import java.util.Scanner;
import java.math.BigDecimal;

public class Main {

    static final String URL = "jdbc:mysql://localhost:3306/my_project";
    static final String USER = "root";
    static final String PASSWORD = "1210971805";

    public static void main(String[] args) {

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            Connection connection = DriverManager.getConnection(
                    URL, USER, PASSWORD);

            Scanner input = new Scanner(System.in);

            System.out.println("Connected to MySQL database!");

            boolean running = true;

            while (running) {

                System.out.println("\n===== PRODUCT MANAGEMENT =====");
                System.out.println("1. Display all records");
                System.out.println("2. Add a new record");
                System.out.println("3. Update an existing record");
                System.out.println("4. Delete an existing record");
                System.out.println("5. Exit");

                System.out.print("Choose an option: ");

                String choice = input.nextLine();

                switch (choice) {

                    case "1":
                        displayProducts(connection);
                        break;

                    case "2":
                        addProduct(connection, input);
                        break;

                    case "3":
                        updateProduct(connection, input);
                        break;

                    case "4":
                        deleteProduct(connection, input);
                        break;

                    case "5":
                        running = false;
                        System.out.println("Program terminated.");
                        break;

                    default:
                        System.out.println("Invalid option. Try again.");
                }
            }

            input.close();
            connection.close();

        } catch (ClassNotFoundException e) {
            System.out.println("MySQL JDBC driver not found.");

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());

        } catch (NumberFormatException e) {
            System.out.println("Please enter valid numeric values.");
        }
    }

    // Display all products
    public static void displayProducts(Connection connection)
            throws SQLException {

        String sql = "SELECT * FROM products";

        try (Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(sql)) {

            System.out.println("\nID | Name | Price | Count");

            boolean found = false;

            while (result.next()) {

                found = true;

                System.out.println(
                        result.getInt("id") + " | " +
                                result.getString("name") + " | " +
                                result.getBigDecimal("price") + " | " +
                                result.getInt("count")
                );
            }

            if (!found) {
                System.out.println("No products found.");
            }
        }
    }

    // Add a new product
    public static void addProduct(Connection connection, Scanner input)
            throws SQLException {

        System.out.print("Enter product name: ");
        String name = input.nextLine();

        System.out.print("Enter product price: ");
        BigDecimal price = new BigDecimal(input.nextLine());

        System.out.print("Enter product count: ");
        int count = Integer.parseInt(input.nextLine());

        String sql = "INSERT INTO products (name, price, `count`) VALUES (?, ?, ?)";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, name);
            statement.setBigDecimal(2, price);
            statement.setInt(3, count);

            statement.executeUpdate();

            System.out.println("Product added successfully!");
        }
    }

    // Update an existing product
    public static void updateProduct(Connection connection, Scanner input)
            throws SQLException {

        System.out.print("Enter product ID to update: ");
        int id = Integer.parseInt(input.nextLine());

        System.out.print("Enter new product name: ");
        String name = input.nextLine();

        System.out.print("Enter new product price: ");
        BigDecimal price = new BigDecimal(input.nextLine());

        System.out.print("Enter new product count: ");
        int count = Integer.parseInt(input.nextLine());

        String sql = "UPDATE products SET name = ?, price = ?, `count` = ? WHERE id = ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, name);
            statement.setBigDecimal(2, price);
            statement.setInt(3, count);
            statement.setInt(4, id);

            int rows = statement.executeUpdate();

            if (rows > 0) {
                System.out.println("Product updated successfully!");
            } else {
                System.out.println("Product ID not found.");
            }
        }
    }

    // Delete an existing product
    public static void deleteProduct(Connection connection, Scanner input)
            throws SQLException {

        System.out.print("Enter product ID to delete: ");
        int id = Integer.parseInt(input.nextLine());

        String sql = "DELETE FROM products WHERE id = ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            int rows = statement.executeUpdate();

            if (rows > 0) {
                System.out.println("Product deleted successfully!");
            } else {
                System.out.println("Product ID not found.");
            }
        }
    }
}
