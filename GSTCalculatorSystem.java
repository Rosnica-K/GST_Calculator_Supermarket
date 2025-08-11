import java.io.*;
import java.sql.*;
import java.util.*;
public class GSTCalculatorSystem{
    GSTCalculatorSystem()
    {

    }
    public void validateCSV(Database db,String filePath) {
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");
                if (data.length < 5) {
                    System.out.println("Invalid CSV format: " + line);
                    continue;
                }
    
                String name = data[0].trim();
                String description = data[3].trim();
                float quantity=Float.parseFloat(data[4].trim());
                if (db.productNameExists(name, description)) {
                    System.out.println("Product '" + name + "' already exists. Skipping entry.");
                    continue;
                }
    
                float price = 0, gst = 0;
                try {
                    price = Float.parseFloat(data[1].trim());
                } catch (NumberFormatException e) {
                    System.out.println("Invalid price format for product '" + name + "': " + data[1]);
                }
                try {
                    gst = Float.parseFloat(data[2].trim());
                } catch (NumberFormatException e) {
                    System.out.println("Invalid GST format for product '" + name + "': " + data[2]);
                }
    
                PreparedStatement ps = db.getConnection().prepareStatement("INSERT INTO system.products (product_name, unit_price, gst_rate, description, quantity) VALUES (?, ?, ?, ?, ?)");
                ps.setString(1, name);
                ps.setFloat(2, price);
                ps.setFloat(3, gst);
                ps.setString(4, description);
                ps.setFloat(5,quantity);
                ps.executeUpdate();
            }
            System.out.println("File processing completed.");
        } catch (Exception e) {
            System.out.println("File does not exist.");
        }
    }
    public void updateSalesData(Database db, Map<String, Integer> sales) {
        try {
            Connection conn = db.getConnection();
            for (Map.Entry<String, Integer> entry : sales.entrySet()) {
                String productID = entry.getKey();
                int quantitySold = entry.getValue();
    
                PreparedStatement selectStmt = conn.prepareStatement("SELECT quantity FROM system.products WHERE product_id = ?");
                selectStmt.setString(1, productID);
                ResultSet rs = selectStmt.executeQuery();
    
                if (rs.next()) {
                    int currentQuantity = rs.getInt("quantity");
                    if (currentQuantity >= quantitySold) {
                        int updatedQuantity = currentQuantity - quantitySold;
                        PreparedStatement updateStmt = conn.prepareStatement("UPDATE system.products SET quantity = ? WHERE product_id = ?");
                        updateStmt.setInt(1, updatedQuantity);
                        updateStmt.setString(2, productID);
                        updateStmt.executeUpdate();
                        //System.out.println("Updated quantity for Product ID '" + productID + "': " + updatedQuantity);
                    } else {
                        System.out.println("Insufficient stock for Product ID '" + productID + "'. Available: " + currentQuantity + ", Requested: " + quantitySold);
                    }
                } else {
                    System.out.println("Product ID '" + productID + "' not found.");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
}