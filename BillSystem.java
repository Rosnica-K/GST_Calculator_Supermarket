import java.sql.*;
import java.time.LocalDateTime;
import java.util.UUID;

public class BillSystem {
    private double totalAmount = 0.0;

    public void addToTotal(double amount) {
        totalAmount += amount;
    }

    public double getTotal() {
        return totalAmount;
    }

    public double calculateSubTotal(Database db, String productID, int quantity) {
        double price = 0.0;
        double gstrate = 0.0;

        try {
            String query = "SELECT unit_price, gst_rate FROM system.products WHERE product_id = ?";
            PreparedStatement ps = db.getConnection().prepareStatement(query);
            ps.setString(1, productID);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                price = rs.getDouble("unit_price");
                gstrate = rs.getDouble("gst_rate");
            } else {
                System.out.println("Product not found!");
                return 0;
            }

            double subtotal = (quantity * price) + (price * (gstrate / 100));
            return subtotal;

        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }
    public String generateBill(Database db, double totalAmount) {
        LocalDateTime now = LocalDateTime.now();
        String billId = null;
    
        try {
            String insertQuery = "INSERT INTO system.bills (bill_id, total_amount, created_at) VALUES (system.bill_seq.NEXTVAL, ?, ?)";
            PreparedStatement ps = db.getConnection().prepareStatement(
                insertQuery, 
                new String[] { "bill_id" }  // tells JDBC to return this column
            );
    
            ps.setDouble(1, totalAmount);
            ps.setTimestamp(2, Timestamp.valueOf(now));
    
            int rows = ps.executeUpdate();
    
            if (rows > 0) {
                ResultSet rs = ps.getGeneratedKeys();
                if (rs.next()) {
                    billId = rs.getString(1);
                    System.out.println("\nBill generated successfully with ID: " + billId);
                    showBillSummary(db, billId);
                }
            } else {
                System.out.println("Failed to generate bill.");
            }
    
        } catch (SQLException e) {
            e.printStackTrace();
        }
    
        return billId;
    }
    
    public void showBillSummary(Database db, String billId) {
        try {
            String query = "SELECT bill_id, total_amount, created_at FROM system.bills WHERE bill_id = ?";
            PreparedStatement ps = db.getConnection().prepareStatement(query);
            ps.setString(1, billId);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                System.out.println("\n------- Bill Summary -------");
                System.out.println("Bill ID      : " + rs.getString("bill_id"));
                System.out.println("Total Amount : Rs." + rs.getDouble("total_amount"));
                System.out.println("Created At   : " + rs.getTimestamp("created_at"));
                System.out.println("----------------------------");
            } else {
                System.out.println("No bill found with ID: " + billId);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
