import java.sql.*;
import java.util.*;

public class Cashier {
    private String cashierID;
    private String cashierName;
    private String shiftTiming;
    private String cashierEmail;
    private String cashierPhoneNumber;

    private final Database db;
    private Scanner scanner = new Scanner(System.in);
    public Cashier(Database db) {
        this.db = db;
    }

    public void showMenu() {
        while (true) {
            System.out.println("\nCashier Menu:\n1. Bill Products\n2. Exit");
            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1:
                    scanProduct(db);
                    break;
                case 2:
                    return;
                default:
                    System.out.println("Invalid choice. Try again.");
                    break;
            }
            
        }
    }

    public void scanProduct(Database db) {
        BillSystem billSystem = new BillSystem();
        boolean moreProducts = true;
    
        while (moreProducts) {
            System.out.print("Enter Product ID: ");
            String productID = scanner.nextLine();
    
            try {
                PreparedStatement ps = db.getConnection().prepareStatement(
                    "SELECT product_name FROM system.products WHERE product_id = ?"
                );
                ps.setString(1, productID);
                ResultSet rs = ps.executeQuery();
    
                if (rs.next()) {
                    String productName = rs.getString("product_name");
                    System.out.println("Product Name: " + productName);
                } else {
                    System.out.println("Product not found. Try again.");
                    continue; // skip to next iteration
                }
    
            } catch (SQLException e) {
                System.out.println("Error retrieving product name.");
                e.printStackTrace();
                continue;
            }
    
            double amount = enterQuantity(db, productID);
            billSystem.addToTotal(amount);
    
            System.out.print("\nAdd more products? (yes/no): ");
            String choice = scanner.nextLine();
            if (!choice.equalsIgnoreCase("yes")) {
                moreProducts = false;
            }
        }
    
        System.out.println("Total Bill Amount: Rs." + billSystem.getTotal());
        billSystem.generateBill(db, billSystem.getTotal());
    }
    
    public double enterQuantity(Database db, String productID) {
        System.out.print("Enter Quantity: ");
        int qty = scanner.nextInt();
        scanner.nextLine(); 
    
        BillSystem billSystem = new BillSystem();
        double subtotal = billSystem.calculateSubTotal(db, productID, qty);
    
        System.out.println("Subtotal for Product ID " + productID + ": Rs." + subtotal);
    
        GSTCalculatorSystem gstSystem = new GSTCalculatorSystem();
        Map<String, Integer> sale = new HashMap<>();
        sale.put(productID, qty); // assuming updateSalesData supports productID instead of name
        gstSystem.updateSalesData(db, sale);
    
        return subtotal;
    }
    
}
