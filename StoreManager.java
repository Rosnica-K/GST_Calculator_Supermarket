// StoreManager.java
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.*;

public class StoreManager {
    private final Database db;
    private final Scanner scanner = new Scanner(System.in);

    public StoreManager(Database db) {
        this.db = db;
    }

    public void showMenu() {
        while (true) {
            System.out.println("\nAdmin Menu:\n1. Enter Product Data\n2. Update Product\n3. View All Products\n4. Add a product\n5. Exit");
            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1:
                    uploadCSV();
                    break;
                case 2:
                    Product product = new Product();
                    StoreManager sm=new StoreManager(db);
                    product.updateProduct(db,sm);
                    break;
                case 3:
                    Product product1 = new Product();
                    product1.getProductDetails(db);
                    break;
                case 4:
                    addProduct();
                    break;
                case 5:
                    return;   
                default:
                    System.out.println("Invalid choice. Try again.");
                    break;
            }
            
        }
    }

    private void uploadCSV() {
        System.out.print("Enter file path: ");
        String path = scanner.nextLine();
        GSTCalculatorSystem gst=new GSTCalculatorSystem();
        gst.validateCSV(db,path);
    }

    public void addProduct() {
        System.out.print("Enter number of products to add: ");
        int n = scanner.nextInt();
        scanner.nextLine(); // consume newline
    
        for (int i = 0; i < n; i++) {
            System.out.print("Enter product name: ");
            String name = scanner.nextLine();
    
            System.out.print("Enter description: ");
            String description = scanner.nextLine();
            scanner.nextLine();
    
            if (db.productNameExists(name, description)) {
                System.out.println("Product '" + name + "' of brand '"+ description+ "'already exists.");
                continue;
            }
    
            System.out.print("Enter unit price: ");
            float price = scanner.nextFloat();
    
            System.out.print("Enter GST rate: ");
            float gst = scanner.nextFloat();

            System.out.print("Enter Quantity: ");
            float quantity = scanner.nextFloat();
            scanner.nextLine();

            try {
                PreparedStatement ps = db.getConnection().prepareStatement(
                    "INSERT INTO system.products (product_name, unit_price, gst_rate, description, quantity) VALUES (?, ?, ?, ?, ?)");
                ps.setString(1, name);
                ps.setFloat(2, price);
                ps.setFloat(3, gst);
                ps.setString(4, description);
                ps.setFloat(5,quantity);
                ps.executeUpdate();
                System.out.println("Product added successfully.");
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
public void scanProduct(String productID) {

    try {
        // Check if product exists
        PreparedStatement checkStmt = db.getConnection().prepareStatement(
            "SELECT product_name, quantity FROM system.products WHERE product_id = ?"
        );
        checkStmt.setString(1, productID);
        ResultSet rs = checkStmt.executeQuery();

        if (rs.next()) {
            String productName = rs.getString("product_name");
            int currentQty = rs.getInt("quantity");

            System.out.println("Product Found: " + productName);
            System.out.println("Current Quantity: " + currentQty);
            System.out.print("Enter quantity to add: ");
            int addQty = scanner.nextInt();
            scanner.nextLine(); // consume newline

            int updatedQty = currentQty + addQty;

            PreparedStatement updateStmt = db.getConnection().prepareStatement(
                "UPDATE system.products SET quantity = ? WHERE product_id = ?"
            );
            updateStmt.setInt(1, updatedQty);
            updateStmt.setString(2, productID);
            updateStmt.executeUpdate();

            System.out.println("Quantity updated successfully. New quantity: " + updatedQty);
        } else {
            System.out.println("Product with ID '" + productID + "' not found.");
        }

    } catch (Exception e) {
        System.out.println("An error occurred while updating quantity.");
        e.printStackTrace();
    }
}
private boolean isValidPassword(String password) {
    System.out.println(password.length());
    System.out.println(password.matches(".*[a-z].*"));
    System.out.println(password.matches(".*[A-Z].*"));
    System.out.println(password.matches(".*[0-9].*"));
    return password.length() >= 6 &&
           password.matches(".*[a-z].*") &&
           password.matches(".*[A-Z].*") &&
           password.matches(".*[0-9].*");
}

public void createCashier() {
    System.out.print("Enter Cashier Name: ");
    String name = scanner.nextLine();

    System.out.print("Enter Cashier UserName: ");
    String username = scanner.nextLine();

    String passwd;
    while (true) {
        System.out.print("Enter Cashier Password (must contain a-z, A-Z, 0-9, and be at least 6 characters): ");
        passwd = scanner.nextLine();
        if (isValidPassword(passwd)) break;
        System.out.println("Invalid password. Try again.");
    }

    System.out.print("Enter Cashier Email: ");
    String email = scanner.nextLine();

    System.out.print("Enter Cashier Shift: ");
    String shift = scanner.nextLine();

    System.out.print("Enter Cashier Phone Number: ");
    String phone = scanner.nextLine();

    try {
        PreparedStatement ps = db.getConnection().prepareStatement(
            "INSERT INTO system.cashiers (cashier_name, cashier_email, shift_timing, username, password, cashier_phone_number) VALUES (?, ?, ?, ?, ?, ?)");
        ps.setString(1,name);
        ps.setString(2,email);
        ps.setString(3,shift);
        ps.setString(4,username);
        ps.setString(5,passwd);
        ps.setString(6,phone);
        ps.executeUpdate();
        System.out.println("Cashier created successfully.");
    } catch (Exception e) {
        System.out.println("An error occurred while creating cashier.");
        e.printStackTrace();
    }
}

public void createAdmin() {
    System.out.print("Enter Admin Username: ");
    String username = scanner.nextLine();

    String password;
    while (true) {
        System.out.print("Enter Admin Password (must contain a-z, A-Z, 0-9, and be at least 6 characters): ");
        password = scanner.nextLine();
        if (isValidPassword(password)) break;
        System.out.println("Invalid password. Try again.");
    }

    System.out.print("Enter Manager Name: ");
    String managerName = scanner.nextLine();

    System.out.print("Enter Admin Email: ");
    String email = scanner.nextLine();

    System.out.print("Enter Phone Number: ");
    String phoneNumber = scanner.nextLine();

    System.out.print("Enter Hire Date (YYYY-MM-DD): ");
    String hireDateInput = scanner.nextLine();

    java.sql.Date hireDate = java.sql.Date.valueOf(hireDateInput);

    try {
        PreparedStatement ps = db.getConnection().prepareStatement(
            "INSERT INTO system.admins (ADMIN_ID, USERNAME, PASSWORD, MANAGERNAME, EMAIL, HIREDATE, PHONENUMBER) VALUES (system.admin_id_seq.NEXTVAL, ?, ?, ?, ?, ?, ?)");
        ps.setString(1, username);
        ps.setString(2, password);
        ps.setString(3, managerName);
        ps.setString(4, email);
        ps.setDate(5, hireDate);
        ps.setString(6, phoneNumber);
        ps.executeUpdate();
        System.out.println("Admin created successfully.");
    } catch (Exception e) {
        System.out.println("An error occurred while creating admin.");
        e.printStackTrace();
    }
}

    
}