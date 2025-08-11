import java.sql.*;
import java.util.*;
public class Product {
    // Attributes
    private String id;
    private String name;
    private float unitPrice;
    private float gstRate;
    private String description;
    private final Scanner scanner = new Scanner(System.in);
    // Constructor
    public Product()
    {

    }
    public Product(String id, String name, float unitPrice, float gstRate, String description) {
        this.id = id;
        this.name = name;
        this.unitPrice = unitPrice;
        this.gstRate = gstRate;
        this.description = description;
    }
    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public float getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(float unitPrice) {
        this.unitPrice = unitPrice;
    }

    public float getGstRate() {
        return gstRate;
    }

    public void setGstRate(float gstRate) {
        this.gstRate = gstRate;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
    public void updateProduct(Database db, StoreManager sm) {
        System.out.print("Enter Product ID to update: ");
        String id = scanner.nextLine();
        if (!db.productExists(id)) {
            System.out.println("Product not found.");
            return;
        }
        System.out.println("\n1. Update unit price\n2. Update GST Rate\n3. Update both\n4. Update quantity\n5. Exit");
        int ch=scanner.nextInt();
        if(ch==1)
        {
            System.out.print("Enter new Unit Price: ");
            float price = scanner.nextFloat();
            scanner.nextLine();
            updateProductDetails(id, price , 0.0f,ch,db);

        }
        else if(ch==2)
        {
            System.out.print("Enter new GST Rate: ");
            float gst = scanner.nextFloat();
            scanner.nextLine();
            updateProductDetails(id, 0.0f , gst,ch,db);
        }
        else if(ch==3)
        {
            System.out.print("Enter new Unit Price: ");
            float price = scanner.nextFloat();
            System.out.println("\nEnter new GST Rate: ");
            float gst = scanner.nextFloat();
            scanner.nextLine();
            updateProductDetails(id, price, gst,ch,db);
        }
        else{
            sm.scanProduct(id);
        }
    }

    
    public void updateProductDetails(String id, float price, float gst, int ch,Database db) {
        try {
            PreparedStatement ps;
            if(ch==3)
            {
                ps = db.getConnection().prepareStatement("UPDATE system.products SET unit_price = ?, gst_rate = ? WHERE product_id = ?");
                ps.setFloat(1, price);
                ps.setFloat(2, gst);
                ps.setString(3, id);
            }
            else if(ch==2)
            {
                ps = db.getConnection().prepareStatement("UPDATE system.products SET  gst_rate = ? WHERE product_id = ?");
                ps.setFloat(1, gst);
                ps.setString(2, id);
            }
            else
            {
                ps = db.getConnection().prepareStatement("UPDATE system.products SET unit_price = ? WHERE product_id = ?");
                ps.setFloat(1, price);
                ps.setString(2, id);
            }
            int rows = ps.executeUpdate();
            if (rows > 0) System.out.println("Product updated successfully.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void getProductDetails(Database db) {
        try {
            Statement stmt = db.getConnection().createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM system.products");
            
            // Print table header
            System.out.printf("%-10s %-20s %-10s %-10s %-30s %-10s%n", 
                              "ID", "Name", "Price", "GST", "Description", "Quantity");
            System.out.println("-----------------------------------------------------------------------------------------------");
    
            // Print table rows
            while (rs.next()) {
                System.out.printf("%-10s %-20s %-10.2f %-10.2f %-30s %-10.2f%n", 
                                  rs.getString("product_id"),
                                  rs.getString("product_name"),
                                  rs.getFloat("unit_price"),
                                  rs.getFloat("gst_rate"),
                                  rs.getString("description"),
                                  rs.getFloat("quantity"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
}